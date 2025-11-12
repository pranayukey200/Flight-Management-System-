async function loadFlights() {
  try {
    const res = await fetch('/api/flights');
    const data = await res.json();
    const div = document.getElementById('flights');
    const sel = document.getElementById('flightSelect');
    div.innerHTML = '';
    sel.innerHTML = '';
    
    if (data.flights && data.flights.length) {
      data.flights.forEach((f, idx) => {
        // Flight Card
        const card = document.createElement('div');
        card.className = 'flight-card';
        card.innerHTML = `
          <div class="flight-number">
            <i class="fas fa-plane"></i> ${f.flightNumber}
          </div>
          <div class="flight-route">
            <span>${f.origin}</span>
            <i class="fas fa-arrow-right" style="color: #667eea;"></i>
            <span>${f.destination}</span>
          </div>
          <div class="flight-details">
            <div class="flight-detail-item">
              <i class="far fa-calendar"></i>
              <div>
                <div style="font-size: 0.8rem; opacity: 0.7;">Depart</div>
                <div>${f.departureTime}</div>
              </div>
            </div>
            <div class="flight-detail-item">
              <i class="far fa-calendar"></i>
              <div>
                <div style="font-size: 0.8rem; opacity: 0.7;">Arrive</div>
                <div>${f.arrivalTime}</div>
              </div>
            </div>
            <div class="flight-detail-item">
              <i class="fas fa-chair"></i>
              <div>
                <div style="font-size: 0.8rem; opacity: 0.7;">Available</div>
                <div>${f.seatsAvailable}/${f.seatsTotal}</div>
              </div>
            </div>
            <div class="flight-detail-item">
              <i class="fas fa-weight"></i>
              <div>
                <div style="font-size: 0.8rem; opacity: 0.7;">Status</div>
                <div>${f.seatsAvailable > 0 ? '✅ Available' : '❌ Full'}</div>
              </div>
            </div>
          </div>
          <div class="flight-price">
            <i class="fas fa-dollar-sign"></i>$${f.price.toFixed(2)} per seat
          </div>
        `;
        div.appendChild(card);

        // Option in dropdown
        const opt = document.createElement('option');
        opt.value = f.id;
        opt.text = `${f.flightNumber} — ${f.origin}→${f.destination} ($${f.price}) [${f.seatsAvailable} avail]`;
        sel.appendChild(opt);
      });
    } else {
      div.innerHTML = '<p class="text-center text-muted py-4">No flights available yet</p>';
      const opt = document.createElement('option');
      opt.text = 'No flights available';
      opt.disabled = true;
      sel.appendChild(opt);
    }
  } catch (e) {
    console.error('Error loading flights:', e);
  }
}

async function loadBookings() {
  try {
    const res = await fetch('/api/bookings');
    const data = await res.json();
    const div = document.getElementById('bookings');
    div.innerHTML = '';
    
    if (data.bookings && data.bookings.length) {
      data.bookings.forEach((b, idx) => {
        const d = document.createElement('div');
        d.className = 'booking-item';
        d.style.animationDelay = `${idx * 0.1}s`;
        d.innerHTML = `
          <div class="booking-passenger">
            <i class="fas fa-user-check"></i> ${b.passengerName}
          </div>
          <div class="booking-details">
            <span><i class="fas fa-ticket-alt"></i> Flight ID: ${b.flightId}</span>
            <span><i class="fas fa-chair"></i> ${b.seats} seat(s)</span>
            <span><i class="fas fa-clock"></i> ${new Date(b.bookedAt).toLocaleString()}</span>
          </div>
        `;
        div.appendChild(d);
      });
    } else {
      div.innerHTML = '<p class="text-center text-muted py-4">No bookings yet. Start by booking a flight!</p>';
    }
  } catch (e) {
    console.error('Error loading bookings:', e);
  }
}

function showToast(message, type = 'success') {
  const toast = document.createElement('div');
  toast.className = `toast-notification toast-${type}`;
  toast.innerHTML = `
    <i class="fas fa-${type === 'success' ? 'check-circle' : 'exclamation-circle'}"></i>
    ${message}
  `;
  document.body.appendChild(toast);
  setTimeout(() => {
    toast.style.animation = 'slideOutRight 0.5s ease-out';
    setTimeout(() => toast.remove(), 500);
  }, 3000);
}

document.getElementById('flightForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const fd = new FormData(e.target);
  const body = new URLSearchParams(fd).toString();
  
  try {
    const res = await fetch('/api/flights', {
      method: 'POST',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      body
    });
    
    if (res.status === 201) {
      e.target.reset();
      await loadFlights();
      showToast('✈️ Flight added successfully!', 'success');
    } else {
      showToast('Failed to create flight', 'error');
    }
  } catch (err) {
    showToast('Error: ' + err.message, 'error');
  }
});

document.getElementById('bookingForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const fd = new FormData(e.target);
  const body = new URLSearchParams(fd).toString();
  
  try {
    const res = await fetch('/api/bookings', {
      method: 'POST',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      body
    });
    
    if (res.status === 201) {
      e.target.reset();
      await loadFlights();
      await loadBookings();
      showToast('🎉 Booking confirmed!', 'success');
    } else {
      const errText = await res.text();
      showToast('Booking failed: ' + errText, 'error');
    }
  } catch (err) {
    showToast('Error: ' + err.message, 'error');
  }
});

// Load data on page load
loadFlights();
loadBookings();

// Refresh every 10 seconds
setInterval(() => {
  loadFlights();
  loadBookings();
}, 10000);
