import React from 'react'

export default function AdminDashboard(){
  return (
    <section className="max-w-6xl mx-auto">
      <div className="glass-card p-6 rounded-md">
        <div className="flex items-center justify-between">
          <h2 className="text-2xl font-semibold">Admin Portal — Manage schedules</h2>
          <button className="px-4 py-2 rounded-md bg-gradient-to-r from-accent-admin-1 to-accent-admin-2 text-black">Schedule Flight</button>
        </div>
        <div className="mt-4">
          <div className="text-gray-400">Flights list & analytics placeholder</div>
        </div>
      </div>
    </section>
  )
}
