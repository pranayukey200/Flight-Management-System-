import React from 'react'
import { Link } from 'react-router-dom'

export default function UserDashboard(){
  return (
    <section className="max-w-6xl mx-auto">
      <div className="grid grid-cols-3 gap-6">
        <div className="col-span-2">
          <div className="glass-card p-6 rounded-md">
            <h3 className="text-xl font-semibold mb-2">Search Flights</h3>
            <div className="flex gap-2">
              <input className="flex-1 p-3 rounded-md bg-[#0b0c0d] border border-gray-800" placeholder="From — City or Airport" />
              <input className="w-48 p-3 rounded-md bg-[#0b0c0d] border border-gray-800" placeholder="Date" />
              <button className="px-4 py-2 rounded-md bg-gradient-to-r from-accent-1 to-accent-2 text-black">Search Flights</button>
            </div>
          </div>

          <div className="mt-6 glass-card p-6 rounded-md">
            <h3 className="text-lg font-semibold mb-3">Available Flights</h3>
            <div className="space-y-3">
              {/* example card */}
              <div className="p-4 rounded-md bg-[#07101a] flex items-center justify-between">
                <div>
                  <div className="font-semibold">SkyAir 304</div>
                  <div className="text-sm text-gray-400">BOM → DEL • 2h 10m • Non-stop</div>
                </div>
                <div className="text-right">
                  <div className="font-semibold">₹3,450</div>
                  <Link to="/flight/1" className="mt-2 inline-block px-3 py-2 rounded-md bg-gradient-to-r from-accent-1 to-accent-2 text-black">Book Now</Link>
                </div>
              </div>

            </div>
          </div>
        </div>

        <aside className="glass-card p-6 rounded-md">
          <h4 className="font-semibold mb-2">Quick actions</h4>
          <ul className="space-y-2 text-gray-300">
            <li><Link to="/user" className="hover:text-white">My Bookings</Link></li>
            <li><Link to="/status" className="hover:text-white">Check Status</Link></li>
            <li><Link to="/support" className="hover:text-white">Help & Support</Link></li>
          </ul>
        </aside>
      </div>
    </section>
  )
}
