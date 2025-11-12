import React, { useState, useEffect, useRef } from 'react'

// Minimal SeatMap prototype with keyboard navigation and ARIA labels
export default function SeatMap({ rows = 6, cols = 8, onChange }){
  const [selected, setSelected] = useState(new Set())
  const [booked] = useState(new Set(['0-2','1-5','2-3','4-6']))
  const gridRef = useRef(null)
  const focusRef = useRef({r:0,c:0})

  useEffect(()=>{ if(onChange) onChange(Array.from(selected)) },[selected])

  function seatId(r,c){ return `${r}-${c}` }

  function toggle(r,c){
    const id = seatId(r,c)
    if(booked.has(id)) return
    setSelected(prev=>{
      const n = new Set(prev)
      if(n.has(id)) n.delete(id); else n.add(id)
      return n
    })
  }

  function handleKey(e){
    const { r,c } = focusRef.current
    if(e.key === 'ArrowRight') focusMove(r, Math.min(cols-1,c+1))
    else if(e.key === 'ArrowLeft') focusMove(r, Math.max(0,c-1))
    else if(e.key === 'ArrowDown') focusMove(Math.min(rows-1,r+1), c)
    else if(e.key === 'ArrowUp') focusMove(Math.max(0,r-1), c)
    else if(e.key === 'Enter' || e.key === ' ') { toggle(r,c); e.preventDefault() }
  }

  function focusMove(r,c){
    focusRef.current = {r,c}
    const btn = gridRef.current?.querySelector(`[data-pos="${r}-${c}"]`)
    if(btn) btn.focus()
  }

  return (
    <div className="p-4 glass-card rounded-md inline-block" onKeyDown={handleKey} role="application" aria-label="Seat map">
      <div ref={gridRef} className="seat-grid">
        {Array.from({length:rows}).map((_,r)=> (
          <div key={r} className="flex items-center">
            <div className="w-6 text-sm mr-2">{String.fromCharCode(65+r)}</div>
            {Array.from({length:cols}).map((__,c)=>{
              const id = seatId(r,c)
              const isBooked = booked.has(id)
              const isSelected = selected.has(id)
              return (
                <button
                  key={id}
                  data-pos={`${r}-${c}`}
                  className={"seat " + (isBooked? 'booked': isSelected ? 'selected' : 'available')}
                  onClick={()=>toggle(r,c)}
                  aria-label={`Row ${String.fromCharCode(65+r)} Seat ${c+1} ${isBooked? 'Booked':'Available'}`}
                >{c+1}</button>
              )
            })}
          </div>
        ))}
      </div>
    </div>
  )
}
