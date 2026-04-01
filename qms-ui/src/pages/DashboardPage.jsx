import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api, endpoints } from '../lib/api'

export default function DashboardPage({ notify }) {
  const [centers, setCenters] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    setLoading(true)
    api.get(endpoints.centers)
      .then(({ data }) => setCenters(data))
      .catch(() => notify('Unable to load centers', 'error'))
      .finally(() => setLoading(false))
  }, [notify])

  return (
    <section className="mx-auto max-w-7xl px-4 pt-8 md:px-6">
      <div className="mb-4 flex items-end justify-between">
        <div>
          <h2 className="text-3xl font-black text-slate-100">Citizen Dashboard</h2>
          <p className="text-slate-400">Browse nearby service centers and start booking.</p>
        </div>
        <Link className="btn" to="/booking">New Booking</Link>
      </div>

      {loading ? (
        <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
          {Array.from({ length: 6 }).map((_, i) => (
            <div key={i} className="panel h-36 animate-pulse p-4" />
          ))}
        </div>
      ) : (
        <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
          {centers.map((center) => (
            <article key={center.id} className="panel p-5">
              <p className="text-xs uppercase tracking-widest text-cyan-300">{center.type}</p>
              <h3 className="mt-2 text-lg font-bold text-slate-100">{center.name}</h3>
              <p className="mt-2 text-sm text-slate-400">{center.address}</p>
              <p className="mt-4 text-xs font-semibold text-emerald-300">{center.active ? 'Open for booking' : 'Inactive'}</p>
            </article>
          ))}
        </div>
      )}
    </section>
  )
}
