import React from 'react'

export default function Checkout(){
  return (
    <section className="max-w-3xl mx-auto glass-card p-6 rounded-md">
      <h2 className="text-2xl font-semibold mb-4">Checkout — Review & Payment</h2>
      <div className="space-y-4">
        <div className="p-4 rounded-md bg-[#07101a]">
          <div className="font-semibold">Passenger details</div>
          <div className="text-sm text-gray-400">Name: Demo Passenger</div>
        </div>
        <div className="p-4 rounded-md bg-[#07101a]">
          <div className="font-semibold">Payment</div>
          <button className="mt-3 px-4 py-2 rounded-md bg-gradient-to-r from-accent-1 to-accent-2 text-black">Securely pay ₹3,450</button>
        </div>
      </div>
    </section>
  )
}
