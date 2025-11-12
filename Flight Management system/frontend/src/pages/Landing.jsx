import React from 'react'
import { Link } from 'react-router-dom'

export default function Landing(){
  return (
    <section className="max-w-6xl mx-auto py-16">
      <div className="grid grid-cols-2 gap-8 items-center">
        <div>
          <h1 className="text-5xl font-bold mb-4">Elevate your journey — Fly premium, feel effortless.</h1>
          <p className="text-gray-300 mb-6">Search. Select seats. Pay securely. Board with ease.</p>
          <div className="flex gap-3">
            <Link to="/login" className="px-6 py-3 rounded-lg bg-gradient-to-r from-accent-1 to-accent-2 text-black font-semibold">User Login</Link>
            <Link to="/login?role=admin" className="px-6 py-3 rounded-lg bg-gradient-to-r from-accent-admin-1 to-accent-admin-2 text-black font-semibold">Admin Login</Link>
            <Link to="/register" className="px-6 py-3 rounded-lg border border-gray-700 text-gray-200">Register</Link>
          </div>
        </div>
        <div className="glass-card p-8 rounded-lg">
          <div className="h-80 flex items-center justify-center text-gray-300">Hero illustration / concept art placeholder</div>
        </div>
      </div>
    </section>
  )
}
