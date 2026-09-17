import { useState } from 'react'
import { api, endpoints } from '../lib/api'

const centerTypes = ['HOSPITAL', 'RTO', 'PASSPORT_OFFICE', 'SDM_OFFICE', 'BANKING', 'DTC_BUS_PASS']

export default function CenterManagementPage({ notify }) {
  const [center, setCenter] = useState({ name: '', type: 'HOSPITAL', address: '' })
  const [loading, setLoading] = useState(false)

  async function createCenter(event) {
    event.preventDefault()
    setLoading(true)
    try {
      await api.post(endpoints.adminCenters, center)
      notify('Center created successfully', 'success')
      setCenter({ name: '', type: 'HOSPITAL', address: '' })
    } catch (error) {
      notify(error?.response?.data?.message || 'Unable to create center', 'error')
    } finally {
      setLoading(false)
    }
  }

  return (
    <section className="mx-auto max-w-3xl px-4 pt-8 md:px-6">
      <form className="panel p-7" onSubmit={createCenter}>
        <h2 className="text-2xl font-bold text-slate-100">Center Management</h2>
        <p className="mt-1 text-sm text-slate-400">Create and maintain service centers.</p>

        <div className="mt-5 grid gap-3">
          <input className="input" placeholder="Center name" minLength={3} maxLength={100} value={center.name} onChange={(e) => setCenter((p) => ({ ...p, name: e.target.value }))} required />
          <select className="input" value={center.type} onChange={(e) => setCenter((p) => ({ ...p, type: e.target.value }))}>
            {centerTypes.map((type) => <option key={type} value={type}>{type}</option>)}
          </select>
          <input className="input" placeholder="Address" minLength={5} maxLength={200} value={center.address} onChange={(e) => setCenter((p) => ({ ...p, address: e.target.value }))} required />
          <button className="btn" type="submit" disabled={loading}>{loading ? 'Saving...' : 'Create Center'}</button>
        </div>
      </form>
    </section>
  )
}
