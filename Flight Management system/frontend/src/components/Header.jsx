import React from 'react'
import { Link } from 'react-router-dom'

export default function Header(){
  return (
    <header className="px-6 py-4 flex items-center justify-between glass-card">
      <div className="flex items-center gap-3">
        <div className="w-10 h-10 rounded-md bg-gradient-to-br from-accent-1 to-accent-2 flex items-center justify-center text-black font-bold">SP</div>
        <div>
          <Link to="/" className="text-xl font-semibold">SkyPro</Link>
          <div className="text-xs text-gray-400">Premium flights & easy booking</div>
        </div>
      </div>
      <nav className="flex items-center gap-4">
        <Link to="/search" className="text-sm text-gray-300 hover:text-white">Find Flights</Link>
        <Link to="/user" className="text-sm text-gray-300 hover:text-white">My Bookings</Link>
        <Link to="/admin" className="text-sm text-gray-300 hover:text-white">Admin</Link>
        <Link to="/login" className="px-3 py-2 rounded-md bg-gradient-to-r from-accent-1 to-accent-2 text-black font-medium">Login</Link>
      </nav>
    </header>
  )
}
