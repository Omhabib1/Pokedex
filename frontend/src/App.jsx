import React, {useState} from 'react'
import axios from 'axios'
import SearchBar from './components/SearchBar'
import PokemonCard from './components/PokemonCard'

export default function App(){
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)

  const search = async (name) => {
    if(!name) return
    setLoading(true); setError(null); setData(null)
    try {
      const res = await axios.get(`/api/v1/pokemon/${encodeURIComponent(name)}`)
      setData(res.data)
    } catch(err){
      if (err.response && err.response.status === 404) setError('Not found')
      else setError('Error fetching data')
    } finally { setLoading(false) }
  }

  return (
    <div className="app">
      <header><h1>⚡ Pokedex Search</h1></header>
      <main>
        <SearchBar onSearch={search}/>
        {loading && <div className="loading">Loading...</div>}
        {error && <div className="error">{error}</div>}
        {data && <PokemonCard raw={data} />}
      </main>
    </div>
  )
}
