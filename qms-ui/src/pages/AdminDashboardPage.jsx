import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api, endpoints } from '../lib/api'

export default function AdminDashboardPage({ notify }) {
  const [centers, setCenters] = useState([])
  const [selectedCenter, setSelectedCenter] = useState('')
  const [rows, setRows] = useState([])

  useEffect(() => {
    api.get(endpoints.centers)
      .then(({ data }) => {
        setCenters(data)
        if (data.length > 0) setSelectedCenter(String(data[0].id))
      })
      .catch(() => notify('Unable to load centers', 'error'))
  }, [notify])

  useEffect(() => {
    if (!selectedCenter) return
    api.get(endpoints.adminCenterQueue(selectedCenter, new Date().toISOString().slice(0, 10)))
      .then(({ data }) => setRows(data))
      .catch(() => notify('Unable to load queue overview', 'error'))
  }, [notify, selectedCenter])

  return (
    <section className="mx-auto max-w-7xl px-4 pt-8 md:px-6">
      <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
        <div>
          <h2 className="text-3xl font-black text-slate-100">Admin Dashboard</h2>
          <p className="text-slate-400">Monitor live queues and operational load.</p>
        </div>
        <div className="flex gap-2">
          <Link className="btn" to="/admin/queue-control">Queue Control</Link>
          <Link className="btn-alt" to="/admin/centers">Centers</Link>
        </div>
      </div>

      <article className="panel p-5">
        <div className="mb-4 flex items-center gap-3">
          <label className="text-sm text-slate-400" htmlFor="center">Center</label>
          <select id="center" className="input max-w-md" value={selectedCenter} onChange={(event) => setSelectedCenter(event.target.value)}>
            {centers.map((center) => <option key={center.id} value={center.id}>{center.name}</option>)}
          </select>
        </div>

        <div className="overflow-x-auto">
          <table className="min-w-full text-left text-sm">
            <thead className="bg-slate-900 text-slate-300">
              <tr>
                <th className="px-3 py-2">Token</th>
                <th className="px-3 py-2">Service</th>
                <th className="px-3 py-2">User</th>
                <th className="px-3 py-2">Status</th>
                <th className="px-3 py-2">Priority</th>
              </tr>
            </thead>
            <tbody>
              {rows.map((row) => (
                <tr key={row.queueEntryId} className="border-b border-slate-800 text-slate-200">
                  <td className="px-3 py-2 font-semibold text-cyan-200">{row.tokenNumber}</td>
                  <td className="px-3 py-2">{row.serviceName}</td>
                  <td className="px-3 py-2">{row.userName}</td>
                  <td className="px-3 py-2">{row.status}</td>
                  <td className="px-3 py-2">{row.priority}</td>
                </tr>
              ))}
              {rows.length === 0 && (
                <tr>
                  <td className="px-3 py-4 text-slate-400" colSpan={5}>No queue entries for this center today.</td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </article>
    </section>
  )
}
