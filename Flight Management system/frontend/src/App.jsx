import React from 'react'
import { Routes, Route, Navigate } from 'react-router-dom'
import Landing from './pages/Landing'
import Login from './pages/Login'
import Register from './pages/Register'
import UserDashboard from './pages/UserDashboard'
import AdminDashboard from './pages/AdminDashboard'
import FlightDetail from './pages/FlightDetail'
import Checkout from './pages/Checkout'
import Confirm from './pages/Confirm'
import Header from './components/Header'

function App(){
  return (
    <div className="min-h-screen font-sans bg-gradient-to-b from-bg-900 to-[#08101a]">
      <Header />
      <main className="px-6 py-8">
        <Routes>
          <Route path="/" element={<Landing/>} />
          <Route path="/login" element={<Login/>} />
          <Route path="/register" element={<Register/>} />
          <Route path="/user" element={<UserDashboard/>} />
          <Route path="/admin" element={<AdminDashboard/>} />
          <Route path="/flight/:id" element={<FlightDetail/>} />
          <Route path="/checkout" element={<Checkout/>} />
          <Route path="/confirm" element={<Confirm/>} />
          <Route path="*" element={<Navigate to='/' replace/>} />
        </Routes>
      </main>
    </div>
  )
}

export default App
