// booking.js — seat map interaction and simple animation
(() => {
  const seatsEl = document.getElementById('seats');
  const countEl = document.getElementById('count');
  const confirmBtn = document.getElementById('confirm');

  // configuration
  const rows = 6; const cols = 8;

  // simulate some pre-booked seats
  const preBooked = new Set(['0-2','1-5','2-3','4-6']);
  const selected = new Set();

  function renderSeats(){
    seatsEl.innerHTML = '';
    for(let r=0;r<rows;r++){
      for(let c=0;c<cols;c++){
        const id = `${r}-${c}`;
        const el = document.createElement('div');
        el.className = 'seat';
        if(preBooked.has(id)) el.classList.add('booked'); else el.classList.add('available');
        el.dataset.id = id;
        el.innerText = String.fromCharCode(65+r) + (c+1);
        el.addEventListener('click', ()=>onSeatClick(el));
        seatsEl.appendChild(el);
      }
    }
  }

  function onSeatClick(el){
    if(el.classList.contains('booked')) return;
    const id = el.dataset.id;
    if(selected.has(id)){
      selected.delete(id);
      el.classList.remove('selected','pulse');
    } else {
      selected.add(id);
      el.classList.add('selected');
      // add pulse so it feels like an animation
      el.classList.add('pulse');
      setTimeout(()=> el.classList.remove('pulse'), 500);
    }
    updateCount();
  }

  function updateCount(){
    countEl.innerText = selected.size;
    confirmBtn.disabled = selected.size===0;
  }

  confirmBtn.addEventListener('click', ()=>{
    if(selected.size===0) return alert('Select at least one seat');
    // prepare booking payload
    const seatNumbers = Array.from(selected).map(id => {
      const [r,c] = id.split('-'); return String.fromCharCode(65+parseInt(r)) + (parseInt(c)+1);
    }).join(',');
    const seats = selected.size;
    const passengerName = localStorage.getItem('skybook_fullName') || localStorage.getItem('skybook_user') || 'Guest';
    const userId = localStorage.getItem('skybook_userId') || '0';
    const flightId = localStorage.getItem('skybook_flightId') || '1';

    const form = new URLSearchParams();
    form.append('flightId', flightId);
    form.append('userId', userId);
    form.append('passengerName', passengerName);
    form.append('seats', String(seats));
    form.append('seatNumbers', seatNumbers);

    // perform backend POST to create booking
    fetch('/api/bookings', {method:'POST', headers:{'Content-Type':'application/x-www-form-urlencoded'}, body: form.toString()})
      .then(r=>r.json().then(j=>({status:r.status, json:j})).catch(()=>({status:r.status})))
      .then(result => {
        if(result.status===201 && result.json && result.json.id){
          // animate and update UI
          document.querySelectorAll('.seat.selected').forEach(s=>{
            s.classList.remove('selected');
            s.classList.add('booked');
            s.animate([{transform:'scale(1.08)'},{transform:'scale(1)'}],{duration:380});
          });
          selected.clear();
          updateCount();
          alert('Booking confirmed (ID: ' + result.json.id + '). Redirecting to status page.');
          location.href = '/status.html';
        } else {
          const msg = (result.json && result.json.error) ? result.json.error : 'Booking failed';
          alert('Booking failed: ' + msg);
        }
      }).catch(err=>{ alert('Network error: '+err.message) });
  });

  // initial render
  renderSeats();
  updateCount();
})();
