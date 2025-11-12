// admin-create-flight.js — sends flight creation POST to /api/flights
(function(){
  const el = document.getElementById('createFlight');
  if(!el) return;
  el.addEventListener('click', async ()=>{
    const flightNumber = document.getElementById('flightNumber').value || ('FL' + Date.now());
    const price = document.getElementById('price').value || '199.99';
    const origin = document.getElementById('origin').value || 'Unknown';
    const destination = document.getElementById('destination').value || 'Unknown';
    const departureTime = document.getElementById('departureTime').value || new Date().toISOString();
    const arrivalTime = document.getElementById('arrivalTime').value || new Date(Date.now()+3600*1000).toISOString();
    const seatsTotal = document.getElementById('seatsTotal').value || '48';

    const form = new URLSearchParams();
    form.append('flightNumber', flightNumber);
    form.append('origin', origin);
    form.append('destination', destination);
    form.append('departureTime', departureTime);
    form.append('arrivalTime', arrivalTime);
    form.append('seatsTotal', seatsTotal);
    form.append('price', price);

    try{
      const res = await fetch('/api/flights', {method:'POST', headers: {'Content-Type':'application/x-www-form-urlencoded'}, body: form.toString()});
      const json = await res.json().catch(()=>null);
      if(res.status===201 && json && json.id){
        alert('Flight created: ID ' + json.id);
        location.href = '/admin-dashboard.html';
      } else {
        const msg = (json && json.error) ? json.error : ('Status ' + res.status);
        alert('Failed to create flight: ' + msg);
      }
    }catch(err){ alert('Network error: ' + err.message) }
  });
})();
