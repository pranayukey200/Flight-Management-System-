// Admin Dashboard Logic

document.addEventListener('DOMContentLoaded', () => {
  console.log('[AdminDashboard] Page loaded');
  
  // Check if user is logged in as admin
  const session = getSession();
  if (!session || session.userType !== 'admin') {
    console.log('[AdminDashboard] Not logged in as admin. Redirecting...');
    window.location.href = '/ux-login.html';
    return;
  }
  
  // Display admin info
  displayAdminInfo(session);
  
  // Load flights and bookings
  loadAllFlights();
  loadAllBookings();
  
  // Refresh every 10 seconds
  setInterval(() => {
    loadAllFlights();
    loadAllBookings();
  }, 10000);
});

function displayAdminInfo(session) {
  const userInfo = document.getElementById('userInfo');
  userInfo.innerHTML = `
    <i class="fas fa-shield-alt"></i>
    <strong>${session.fullName}</strong> (Admin)
  `;
}

async function submitCreateFlight(e) {
  e.preventDefault();
  
  const form = e.target;
  const flightNumber = form.querySelector('input[name="flightNumber"]').value;
  const origin = form.querySelector('input[name="origin"]').value;
  const destination = form.querySelector('input[name="destination"]').value;
  const departureTime = form.querySelector('input[name="departureTime"]').value;
  const seatsTotal = form.querySelector('input[name="totalSeats"]').value;
  const price = form.querySelector('input[name="price"]').value;
  
  console.log('[AdminDashboard] Creating flight:', flightNumber);
  
  try {
    const response = await fetch('/api/flights', {
      method: 'POST',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      body: `flightNumber=${encodeURIComponent(flightNumber)}&origin=${encodeURIComponent(origin)}&destination=${encodeURIComponent(destination)}&departureTime=${encodeURIComponent(departureTime)}&seatsTotal=${seatsTotal}&price=${price}`
    });
    
    const data = await response.json();
    console.log('[AdminDashboard] Create flight response:', data);
    
    if (response.ok && (data.success || data.id)) {
      showToast('✅ Flight created successfully!', 'success');
      form.reset();
      
      // Reload flights
      setTimeout(() => {
        loadAllFlights();
      }, 1000);
    } else {
      showToast(data.error || 'Failed to create flight', 'error');
    }
  } catch (error) {
    console.error('[AdminDashboard] Create flight error:', error);
    showToast('Network error. Please try again.', 'error');
  }
}

async function loadAllFlights() {
  console.log('[AdminDashboard] Loading all flights...');
  
  try {
    const response = await fetch('/api/flights');
    const payload = await response.json();
    let data = payload;
    // FlightHandler returns { flights: [...] } while fallback DAO may return []
    if (payload && payload.flights) data = payload.flights;
    console.log('[AdminDashboard] Flights loaded:', data);
    const container = document.getElementById('flightsContainer');
    if (!data || data.length === 0) {
      container.innerHTML = '<p class="no-data">No flights in the system.</p>';
      return;
    }
    container.innerHTML = data.map(flight => `
      <div class="flight-admin-card glass-effect">
        <div class="flight-admin-header">
          <h3>${flight.flightNumber}</h3>
          <span class="flight-id">ID: ${flight.id}</span>
        </div>
        
        <div class="flight-admin-details">
          <div class="detail-row">
            <span class="label">Route:</span>
            <span class="value">${flight.origin} → ${flight.destination}</span>
          </div>
          <div class="detail-row">
            <span class="label">Departure:</span>
            <span class="value">${flight.departureTime || 'N/A'}</span>
          </div>
          <div class="detail-row">
            <span class="label">Seats:</span>
            <span class="value">${flight.seatsAvailable ?? flight.seats_available ?? 'N/A'}/${flight.seatsTotal ?? flight.seats_total ?? 'N/A'}</span>
          </div>
          <div class="detail-row">
            <span class="label">Price:</span>
            <span class="value">$${flight.price}</span>
          </div>
        </div>
        
        <div class="flight-status-admin ${(flight.seatsAvailable ?? flight.seats_available ?? 0) > 0 ? 'seats-available' : 'no-seats'}">
          ${(flight.seatsAvailable ?? flight.seats_available ?? 0) > 0 ? '✅ Seats Available' : '❌ No Seats'}
        </div>
      </div>
    `).join('');
  } catch (error) {
    console.error('[AdminDashboard] Error loading flights:', error);
    document.getElementById('flightsContainer').innerHTML = '<p class="error-msg">Failed to load flights</p>';
  }
}

async function loadAllBookings() {
  console.log('[AdminDashboard] Loading all bookings...');
  
  try {
    const response = await fetch('/api/bookings');
    const data = await response.json();
    
    console.log('[AdminDashboard] Bookings loaded:', data);
    
    const container = document.getElementById('bookingsContainer');
    
    if (!data || data.length === 0) {
      container.innerHTML = '<p class="no-data">No bookings in the system yet.</p>';
      return;
    }
    
    // Sort bookings by date (newest first)
    const sortedBookings = [...data].sort((a, b) => new Date(b.bookingDate) - new Date(a.bookingDate));
    
    container.innerHTML = sortedBookings.map(booking => `
      <div class="booking-admin-card glass-effect">
        <div class="booking-admin-header">
          <div>
            <h4>Flight #${booking.flightId}</h4>
            <p class="booking-id">Booking ID: ${booking.id}</p>
          </div>
          <span class="booking-date">${new Date(booking.bookingDate || booking.bookedAt || booking.booking_date || new Date()).toLocaleString()}</span>
        </div>
        
        <div class="booking-admin-details">
          <div class="detail-row">
            <span class="label">Passenger:</span>
            <span class="value">${booking.passengerName}</span>
          </div>
          <div class="detail-row">
            <span class="label">Seats:</span>
            <span class="value">${booking.seats} · ${booking.seatNumbers || ''}</span>
          </div>
          <div class="detail-row">
            <span class="label">User ID:</span>
            <span class="value">${booking.userId}</span>
          </div>
        </div>
        
        <div class="booking-status-admin">
          <i class="fas fa-check-circle"></i> Confirmed
        </div>
      </div>
    `).join('');
  } catch (error) {
    console.error('[AdminDashboard] Error loading bookings:', error);
    document.getElementById('bookingsContainer').innerHTML = '<p class="error-msg">Failed to load bookings</p>';
  }
}

function logout() {
  console.log('[AdminDashboard] Logging out...');
  clearSession();
  showToast('Logged out successfully', 'success');
  setTimeout(() => window.location.href = '/login.html', 1000);
}
