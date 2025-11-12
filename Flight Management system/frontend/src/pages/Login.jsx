import React, { useState } from 'react'
import { useNavigate, useLocation } from 'react-router-dom'

export default function Login(){
  const navigate = useNavigate();
  const loc = useLocation();
  const params = new URLSearchParams(loc.search);
  const role = params.get('role') || 'user'
  const [email,setEmail] = useState('')
  const [password,setPassword] = useState('')

  async function submit(e){
    e.preventDefault();
    // demo: just set role and go
    localStorage.setItem('skybook_role', role)
    localStorage.setItem('skybook_user', email || 'demo@user')
    navigate(role === 'admin' ? '/admin' : '/user')
  }

  return (
    <div className="max-w-md mx-auto glass-card p-8 rounded-lg">
      <h2 className="text-2xl font-semibold mb-4">{role==='admin'? 'Admin Login': 'Welcome back — Ready to fly?'}</h2>
      <form onSubmit={submit} className="space-y-4">
        <input className="w-full p-3 rounded-md bg-[#0b0c0d] border border-gray-800" placeholder="Email" value={email} onChange={e=>setEmail(e.target.value)} />
        <input type="password" className="w-full p-3 rounded-md bg-[#0b0c0d] border border-gray-800" placeholder="Password" value={password} onChange={e=>setPassword(e.target.value)} />
        {role==='admin' && <div className="text-sm text-gray-400">Admin login supports 2FA (optional)</div>}
        <button className="w-full py-3 rounded-md bg-gradient-to-r from-accent-1 to-accent-2 text-black font-semibold">Continue to bookings</button>
      </form>
    </div>
  )
}
