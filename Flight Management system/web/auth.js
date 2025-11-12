// Session Management
const sessionKey = 'skybook_session';

function setSession(user) {
  const session = {
    userId: user.userId,
    email: user.email,
    fullName: user.fullName,
    userType: user.userType
  };
  localStorage.setItem(sessionKey, JSON.stringify(session));
  console.log('[Auth] Session set for:', user.email);
}

function getSession() {
  const session = localStorage.getItem(sessionKey);
  return session ? JSON.parse(session) : null;
}

function clearSession() {
  localStorage.removeItem(sessionKey);
  console.log('[Auth] Session cleared');
}

function isLoggedIn() {
  return getSession() !== null;
}

function checkAuth() {
  if (!isLoggedIn()) {
    window.location.href = '/login.html';
  }
}

function requireAdmin() {
  const session = getSession();
  if (!session || session.userType !== 'admin') {
    window.location.href = '/login.html';
  }
}

function requireUser() {
  const session = getSession();
  if (!session || session.userType !== 'user') {
    window.location.href = '/login.html';
  }
}

// Tab Switching
function switchTab(tabName) {
  // Hide all form containers
  const containers = document.querySelectorAll('.auth-form-container');
  containers.forEach(c => c.classList.remove('active-form'));
  
  // Remove active class from all tabs
  const tabs = document.querySelectorAll('.tab-btn');
  tabs.forEach(t => t.classList.remove('active'));
  
  // Show selected container
  const selectedContainer = document.getElementById(tabName);
  if (selectedContainer) {
    selectedContainer.classList.add('active-form');
  }
  
  // Add active class to corresponding tab button
  if (tabName === 'user-login') {
    tabs[0].classList.add('active');
  } else if (tabName === 'admin-login') {
    tabs[1].classList.add('active');
  }
}

// Toast Notifications
function showToast(message, type = 'info') {
  const toast = document.createElement('div');
  toast.className = `toast toast-${type}`;
  toast.innerHTML = `
    <i class="fas fa-check-circle"></i>
    <span>${message}</span>
  `;
  
  document.body.appendChild(toast);
  
  // Trigger animation
  setTimeout(() => toast.classList.add('show'), 10);
  
  // Remove after 3 seconds
  setTimeout(() => {
    toast.classList.remove('show');
    setTimeout(() => toast.remove(), 300);
  }, 3000);
}

// User Login
async function userLogin(e) {
  e.preventDefault();
  
  const form = e.target;
  const email = form.querySelector('input[name="email"]').value;
  const password = form.querySelector('input[name="password"]').value;
  
  console.log('[Auth] Attempting user login:', email);
  
  try {
    const response = await fetch('/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      body: `email=${encodeURIComponent(email)}&password=${encodeURIComponent(password)}`
    });
    
    const data = await response.json();
    console.log('[Auth] Login response:', data);
    
    if (response.ok && data.success) {
      if (data.userType === 'admin') {
        showToast('❌ Admins must use Admin Login', 'error');
        return;
      }
      
      setSession(data);
      showToast('✅ Login successful! Redirecting...', 'success');
      setTimeout(() => window.location.href = '/user-dashboard.html', 1500);
    } else {
      showToast(data.error || 'Login failed', 'error');
    }
  } catch (error) {
    console.error('[Auth] Login error:', error);
    showToast('Network error. Please try again.', 'error');
  }
}

// User Registration
async function userRegister(e) {
  e.preventDefault();
  
  const form = e.target;
  const fullName = form.querySelector('input[name="fullName"]').value;
  const email = form.querySelector('input[name="email"]').value;
  const password = form.querySelector('input[name="password"]').value;
  
  console.log('[Auth] Attempting registration:', email);
  
  try {
    const response = await fetch('/api/auth/register', {
      method: 'POST',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      body: `fullName=${encodeURIComponent(fullName)}&email=${encodeURIComponent(email)}&password=${encodeURIComponent(password)}`
    });
    
    const data = await response.json();
    console.log('[Auth] Registration response:', data);
    
    if (response.ok && data.success) {
      showToast('✅ Registration successful! Redirecting to login...', 'success');
      setTimeout(() => switchTab('user-login'), 1500);
      form.reset();
    } else {
      showToast(data.error || 'Registration failed', 'error');
    }
  } catch (error) {
    console.error('[Auth] Registration error:', error);
    showToast('Network error. Please try again.', 'error');
  }
}

// Admin Login
async function adminLogin(e) {
  e.preventDefault();
  
  const form = e.target;
  const email = form.querySelector('input[name="email"]').value;
  const password = form.querySelector('input[name="password"]').value;
  
  console.log('[Auth] Attempting admin login:', email);
  
  try {
    const response = await fetch('/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      body: `email=${encodeURIComponent(email)}&password=${encodeURIComponent(password)}`
    });
    
    const data = await response.json();
    console.log('[Auth] Admin login response:', data);
    
    if (response.ok && data.success) {
      if (data.userType !== 'admin') {
        showToast('❌ Only admins can access admin panel', 'error');
        return;
      }
      
      setSession(data);
      showToast('✅ Admin login successful! Redirecting...', 'success');
      setTimeout(() => window.location.href = '/admin-dashboard.html', 1500);
    } else {
      showToast(data.error || 'Login failed', 'error');
    }
  } catch (error) {
    console.error('[Auth] Admin login error:', error);
    showToast('Network error. Please try again.', 'error');
  }
}

// Attach event listeners when page loads
document.addEventListener('DOMContentLoaded', () => {
  console.log('[Auth] Page loaded');
  
  const userLoginForm = document.getElementById('userLoginForm');
  const userRegisterForm = document.getElementById('userRegisterForm');
  const adminLoginForm = document.getElementById('adminLoginForm');
  
  if (userLoginForm) {
    userLoginForm.addEventListener('submit', userLogin);
  }
  
  if (userRegisterForm) {
    userRegisterForm.addEventListener('submit', userRegister);
  }
  
  if (adminLoginForm) {
    adminLoginForm.addEventListener('submit', adminLogin);
  }
});
