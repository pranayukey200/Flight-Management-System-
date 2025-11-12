import React, { useState } from 'react'
import { useNavigate } from 'react-router-dom'

export default function Register(){
  const navigate = useNavigate();
  const [name,setName] = useState('')
  const [email,setEmail] = useState('')
  const [phone,setPhone] = useState('')
  const [password,setPassword] = useState('')

  function submit(e){
    e.preventDefault();
    // demo: save minimal info
    localStorage.setItem('skybook_user', email)
    localStorage.setItem('skybook_fullName', name)
    navigate('/user')
  }

  return (
    <div className="max-w-lg mx-auto glass-card p-8 rounded-lg">
      <h2 className="text-2xl font-semibold mb-4">Create your free traveller account</h2>
      <form onSubmit={submit} className="space-y-3">
        <input className="w-full p-3 rounded-md bg-[#0b0c0d] border border-gray-800" placeholder="Full name" value={name} onChange={e=>setName(e.target.value)} />
        <input className="w-full p-3 rounded-md bg-[#0b0c0d] border border-gray-800" placeholder="Email" value={email} onChange={e=>setEmail(e.target.value)} />
        <input className="w-full p-3 rounded-md bg-[#0b0c0d] border border-gray-800" placeholder="Phone" value={phone} onChange={e=>setPhone(e.target.value)} />
        <input type="password" className="w-full p-3 rounded-md bg-[#0b0c0d] border border-gray-800" placeholder="Password" value={password} onChange={e=>setPassword(e.target.value)} />
        <button className="w-full py-3 rounded-md bg-gradient-to-r from-accent-1 to-accent-2 text-black font-semibold">Create account</button>
      </form>
    </div>
  )
}
