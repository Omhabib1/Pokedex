import React, {useEffect, useState} from 'react'
import axios from 'axios'

export default function PokemonCard({raw}) {
  const obj = typeof raw === 'string' ? JSON.parse(raw) : raw
  const [flavor, setFlavor] = useState(null)

  useEffect(()=> {
    let mounted = true
    const fetchSpecies = async () => {
      try {
        const res = await axios.get(`/api/v1/pokemon/${obj.id}/species`)
        if(mounted) {
          const sp = typeof res.data === 'string' ? JSON.parse(res.data) : res.data
          const entry = sp.flavor_text_entries?.find(e=> e.language.name === 'en')
          setFlavor(entry ? entry.flavor_text.replace(/\n/g,' ') : null)
        }
      } catch(e) {}
    }
    fetchSpecies()
    return ()=> mounted = false
  }, [obj.id])

  const types = obj.types?.map(t=>t.type.name).join(', ') || 'Unknown'
  const sprite = obj.sprites?.other?.['official-artwork']?.front_default || obj.sprites?.front_default
  const abilities = obj.abilities?.map(a=>a.ability.name).join(', ') || 'None'

  return (
    <div className="card">
      <div className="left">
        {sprite ? (
          <img src={sprite} alt={obj.name} onError={(e)=>{ e.target.style.display = 'none' }} />
        ) : (
          <div className="no-image">No Image</div>
        )}
      </div>
      <div className="right">
        <h2>#{obj.id || '?'} — {obj.name || 'Unknown'}</h2>
        <p><strong>Types:</strong> {types}</p>
        <p><strong>Height:</strong> {obj.height || 'N/A'} | <strong>Weight:</strong> {obj.weight || 'N/A'}</p>
        <p><strong>Abilities:</strong> {abilities}</p>
        {flavor && <p className="flavor">{flavor}</p>}
        {obj.stats && obj.stats.length > 0 && (
          <div className="stats">
            {obj.stats.map(s=>(
              <div key={s.stat.name} className="stat">
                <div className="stat-name">{s.stat.name}</div>
                <div className="stat-value">{s.base_stat}</div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  )
}
