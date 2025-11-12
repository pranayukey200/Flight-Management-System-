module.exports = {
  content: ['./index.html','./src/**/*.{js,jsx,ts,tsx}'],
  theme: {
    extend: {
      colors: {
        'bg-900': '#0f1113',
        'card-glass': 'rgba(255,255,255,0.03)',
        'accent-1': '#06b6d4',
        'accent-2': '#6366f1',
        'accent-admin-1': '#ff6b6b',
        'accent-admin-2': '#e11d74'
      },
      fontFamily: {
        sans: ['Inter','Poppins','system-ui','-apple-system','Segoe UI','Roboto','Helvetica Neue','Arial']
      }
    }
  },
  plugins: []
}
