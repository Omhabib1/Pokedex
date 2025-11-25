import React, {useEffect, useRef, useState} from 'react'
import axios from 'axios'
import Fuse from 'fuse.js'

export default function SearchBar({onSearch}) {
  const [q, setQ] = useState('')
  const [suggestions, setSuggestions] = useState([])
  const [show, setShow] = useState(false)
  const [allNames, setAllNames] = useState([])
  const [active, setActive] = useState(-1)
  const timer = useRef(null)
  const fuseRef = useRef(null)

  useEffect(() => {
    // load all names once for client-side fuse fallback
    let mounted = true
    // Prefer backend-provided names; fallback to public PokeAPI if backend unavailable
    axios.get('/api/v1/pokemon/names')
      .then(res => res)
      .catch(() => axios.get('https://pokeapi.co/api/v2/pokemon?limit=2000'))
      .then(res => {
        const list = res.data.results ? res.data.results.map(p => p.name) : res.data
        if (mounted) {
          setAllNames(list)
          fuseRef.current = new Fuse(list, { includeScore: true, threshold: 0.4 })
        }
      })
      .catch(() => {})
    return () => { mounted = false }
  }, [])

  const fetchSuggestions = async (q) => {
    if (!q || q.trim().length === 0) { setSuggestions([]); setShow(false); return }
    try {
      const res = await axios.get(`/api/v1/pokemon/suggest/${encodeURIComponent(q)}`)
      if (Array.isArray(res.data) && res.data.length) {
        setSuggestions(res.data)
        setShow(true)
        setActive(-1)
        return
      }
    } catch (e) {
      // ignore and fallback to client fuse
    }

    // fallback: client-side fuzzy search using fuse.js
    if (fuseRef.current) {
      const out = fuseRef.current.search(q).slice(0, 10).map(r => r.item)
      setSuggestions(out)
      setShow(out.length > 0)
      setActive(-1)
    } else {
      setSuggestions([])
      setShow(false)
    }
  }

  const onChange = (val) => {
    setQ(val)
    if (timer.current) clearTimeout(timer.current)
    timer.current = setTimeout(() => fetchSuggestions(val), 250)
  }

  const onSubmit = (e) => {
    e.preventDefault()
    setShow(false)
    onSearch(q)
  }

  const choose = (name) => {
    setQ(name)
    setShow(false)
    onSearch(name)
  }

  const onKeyDown = (e) => {
    if (!show) return
    if (e.key === 'ArrowDown') {
      e.preventDefault()
      setActive(a => Math.min(a + 1, suggestions.length - 1))
    } else if (e.key === 'ArrowUp') {
      e.preventDefault()
      setActive(a => Math.max(a - 1, 0))
    } else if (e.key === 'Enter') {
      if (active >= 0 && suggestions[active]) {
        e.preventDefault()
        choose(suggestions[active])
      }
    } else if (e.key === 'Escape') {
      setShow(false)
    }
  }

  return (
    <form onSubmit={onSubmit} className="search-form" autoComplete="off">
      <div className="input-wrap" style={{position: 'relative'}}>
        <input
          placeholder="e.g. pikachu"
          value={q}
          onChange={e=>onChange(e.target.value)}
          onKeyDown={onKeyDown}
          onFocus={() => { if (suggestions.length) setShow(true) }}
        />
        {show && suggestions.length > 0 && (
          <ul className="suggestions">
            {suggestions.map((s, idx) => (
              <li
                key={s}
                className={idx === active ? 'active' : ''}
                onMouseDown={(ev)=>{ ev.preventDefault(); choose(s) }}
                onMouseEnter={()=>setActive(idx)}
              >{s}</li>
            ))}
          </ul>
        )}
      </div>
      <button>Search</button>
    </form>
  )
}
