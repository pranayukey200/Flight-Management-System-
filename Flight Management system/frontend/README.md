SkyPro Frontend (scaffold)

This is a minimal scaffold for the SkyPro premium booking SPA.

Requirements:
- Node.js 18+ and npm

Install & run (PowerShell):

npm install
npm run dev

The dev server starts at http://localhost:5173 by default.

Notes:
- Tailwind is configured; run `npx tailwindcss -i ./src/styles.css -o ./dist/output.css --watch` for custom builds when required, but Vite + PostCSS handles this in the dev flow.
- This scaffold includes a simple SeatMap component prototype and pages for Landing, Login, Register, User/Admin dashboards, Flight detail, Checkout and Confirmation.
- To integrate with your Java backend, point API calls in `src/services/api.js` (not present in scaffold) to your backend endpoints and implement auth storage (httpOnly cookie recommended in production).
