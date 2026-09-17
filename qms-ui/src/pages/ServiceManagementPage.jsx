import { useState } from 'react'
import { api, endpoints } from '../lib/api'

const centerTypes = ['HOSPITAL', 'RTO', 'PASSPORT_OFFICE', 'SDM_OFFICE', 'BANKING', 'DTC_BUS_PASS']

export default function ServiceManagementPage({ notify }) {
  const [service, setService] = useState({ centerType: 'HOSPITAL', name: '', code: '', averageServiceMinutes: 10, counters: 1 })
  const [adminUser, setAdminUser] = useState({ fullName: '', email: '', password: '', phone: '', centerId: '' })

  async function createService(event) {
    event.preventDefault()
    try {
      await api.post(endpoints.adminServices, {
        ...service,
        averageServiceMinutes: Number(service.averageServiceMinutes),
        counters: Number(service.counters),
      })
      notify('Service created and replicated across centers of the selected type', 'success')
    } catch (error) {
      notify(error?.response?.data?.message || 'Unable to create service', 'error')
    }
  }

  async function createAdmin(event) {
    event.preventDefault()
    try {
      await api.post(endpoints.adminCreateUser, {
        ...adminUser,
        centerId: Number(adminUser.centerId),
      })
      notify('Admin assigned successfully', 'success')
      setAdminUser({ fullName: '', email: '', password: '', phone: '', centerId: '' })
    } catch (error) {
      notify(error?.response?.data?.message || 'Unable to create admin', 'error')
    }
  }

  return (
    <section className="mx-auto grid max-w-6xl gap-6 px-4 pt-8 md:px-6 lg:grid-cols-2">
      <form className="panel p-7" onSubmit={createService}>
        <h2 className="text-2xl font-bold text-slate-100">Service Management</h2>
        <p className="mt-1 text-sm text-slate-400">Add services under selected center domain.</p>

        <div className="mt-5 grid gap-3">
          <select className="input" value={service.centerType} onChange={(e) => setService((p) => ({ ...p, centerType: e.target.value }))}>
            {centerTypes.map((type) => <option key={type} value={type}>{type}</option>)}
          </select>
          <input className="input" type="number" min={1} placeholder="Service name" value={service.name} onChange={(e) => setService((p) => ({ ...p, name: e.target.value }))} required />
          <input className="input" placeholder="Service code" maxLength={10} value={service.code} onChange={(e) => setService((p) => ({ ...p, code: e.target.value }))} required />
          <input className="input" type="number" min={1} value={service.averageServiceMinutes} onChange={(e) => setService((p) => ({ ...p, averageServiceMinutes: e.target.value }))} required />
          <input className="input" type="number" min={1} value={service.counters} onChange={(e) => setService((p) => ({ ...p, counters: e.target.value }))} required />
          <button className="btn" type="submit">Create Service</button>
        </div>
      </form>

      <form className="panel p-7" onSubmit={createAdmin}>
        <h2 className="text-2xl font-bold text-slate-100">Assign Admin</h2>
        <p className="mt-1 text-sm text-slate-400">Create an ADMIN user and map to a center.</p>

        <div className="mt-5 grid gap-3">
          <input className="input" placeholder="Full name" value={adminUser.fullName} onChange={(e) => setAdminUser((p) => ({ ...p, fullName: e.target.value }))} required />
          <input className="input" type="email" placeholder="Email" value={adminUser.email} onChange={(e) => setAdminUser((p) => ({ ...p, email: e.target.value }))} pattern="[a-z0-9._%+\\-]+@[a-z0-9.\\-]+\\.[a-z]{2,}" required />
          <input className="input" type="password" minLength={8} placeholder="Password (min 8 chars)" value={adminUser.password} onChange={(e) => setAdminUser((p) => ({ ...p, password: e.target.value }))} required />
          <input className="input" type="tel" placeholder="Phone (10 digits)" pattern="^[0-9]{10}$" maxLength={10} value={adminUser.phone} onChange={(e) => setAdminUser((p) => ({ ...p, phone: e.target.value }))} required />
          <input className="input" type="number" min={1} placeholder="Center ID" value={adminUser.centerId} onChange={(e) => setAdminUser((p) => ({ ...p, centerId: e.target.value }))} required />
          <button className="btn" type="submit">Assign Admin</button>
        </div>
      </form>
    </section>
  )
}
