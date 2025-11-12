import React from 'react'
import { useParams, Link } from 'react-router-dom'
import SeatMap from '../components/SeatMap'

export default function FlightDetail(){
  const { id } = useParams()
  return (
    <section className="max-w-6xl mx-auto">
      <div className="grid grid-cols-3 gap-6">
        <div className="col-span-2 glass-card p-6 rounded-md">
          <h2 className="text-2xl font-semibold mb-2">Flight Details — {id}</h2>
          <div className="mb-4">Summary & fare selector placeholder</div>
          <div>
            <h3 className="text-lg font-semibold mb-2">Select seats</h3>
            <SeatMap rows={6} cols={8} />
          </div>
        </div>
        <aside className="glass-card p-6 rounded-md">
          <h3 className="font-semibold mb-3">Booking Summary</h3>
          <div className="text-gray-400 mb-4">Selected seats will appear here</div>
          <Link to="/checkout" className="block px-4 py-2 rounded-md bg-gradient-to-r from-accent-1 to-accent-2 text-black text-center">Continue to checkout</Link>
        </aside>
      </div>
    </section>
  )
}
