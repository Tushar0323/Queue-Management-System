import { useEffect, useState } from 'react'
import { api, endpoints } from '../lib/api'

export default function AdminPanel({ notify }) {
  const [centers, setCenters] = useState([])
  const [queueView, setQueueView] = useState({ centerId: '', date: new Date().toISOString().slice(0, 10) })
  const [centerQueue, setCenterQueue] = useState([])
  const [queueLoading, setQueueLoading] = useState(false)
  const [center, setCenter] = useState({ name: '', type: 'HOSPITAL', address: '' })
  const [adminUser, setAdminUser] = useState({ fullName: '', email: '', password: '', phone: '' })
  const [service, setService] = useState({ centerType: 'HOSPITAL', name: '', code: '', averageServiceMinutes: 10, counters: 1 })
  const [slot, setSlot] = useState({ serviceId: '', slotDate: '', startTime: '', endTime: '', capacity: 10 })
  const [control, setControl] = useState({ queueKey: '', counterName: 'Counter-1', queueEntryId: '' })

  useEffect(() => {
    api
      .get(endpoints.centers)
      .then(({ data }) => setCenters(data))
      .catch(() => notify('Unable to load centers for queue view', 'error'))
  }, [notify])

  async function createAdminUser(event) {
    event.preventDefault()
    try {
      await api.post(endpoints.adminCreateUser, adminUser)
      notify('Admin account created', 'success')
      setAdminUser({ fullName: '', email: '', password: '', phone: '' })
    } catch (error) {
      notify(error?.response?.data?.message || 'Admin account creation failed', 'error')
    }
  }

  async function createCenter(event) {
    event.preventDefault()
    try {
      await api.post(endpoints.adminCenters, center)
      notify('Service center created', 'success')
      setCenter({ name: '', type: 'HOSPITAL', address: '' })
    } catch (error) {
      notify(error?.response?.data?.message || 'Center creation failed', 'error')
    }
  }

  async function createService(event) {
    event.preventDefault()
    try {
      await api.post(endpoints.adminServices, {
        ...service,
        averageServiceMinutes: Number(service.averageServiceMinutes),
        counters: Number(service.counters),
      })
      notify('Service created', 'success')
    } catch (error) {
      notify(error?.response?.data?.message || 'Service creation failed', 'error')
    }
  }

  async function createSlot(event) {
    event.preventDefault()
    try {
      await api.post(endpoints.adminSlots, {
        ...slot,
        serviceId: Number(slot.serviceId),
        capacity: Number(slot.capacity),
      })
      notify('Slot created', 'success')
    } catch (error) {
      notify(error?.response?.data?.message || 'Slot creation failed', 'error')
    }
  }

  async function callNext() {
    try {
      const { data } = await api.post(endpoints.adminNext, {
        queueKey: control.queueKey,
        counterName: control.counterName,
      })
      notify(`Called token ${data.tokenNumber}`, 'success')
    } catch (error) {
      notify(error?.response?.data?.message || 'Call next failed', 'error')
    }
  }

  async function pauseQueue() {
    try {
      await api.post(endpoints.adminPause, { queueKey: control.queueKey })
      notify('Queue paused', 'success')
    } catch (error) {
      notify(error?.response?.data?.message || 'Pause failed', 'error')
    }
  }

  async function resumeQueue() {
    try {
      await api.post(endpoints.adminResume, { queueKey: control.queueKey })
      notify('Queue resumed', 'success')
    } catch (error) {
      notify(error?.response?.data?.message || 'Resume failed', 'error')
    }
  }

  async function completeEntry() {
    try {
      await api.post(endpoints.adminComplete(Number(control.queueEntryId)))
      notify('Queue entry completed', 'success')
    } catch (error) {
      notify(error?.response?.data?.message || 'Complete action failed', 'error')
    }
  }

  async function loadCenterQueue(event) {
    event.preventDefault()
    if (!queueView.centerId) {
      notify('Please select a center', 'error')
      return
    }

    setQueueLoading(true)
    try {
      const { data } = await api.get(endpoints.adminCenterQueue(queueView.centerId, queueView.date))
      setCenterQueue(data)
      notify('Queue loaded', 'success')
    } catch (error) {
      notify(error?.response?.data?.message || 'Unable to load center queue', 'error')
    } finally {
      setQueueLoading(false)
    }
  }

  return (
    <section className="mt-8 grid gap-6">
      <h3 className="text-2xl font-bold text-slate-100">Admin Console</h3>
      <div className="grid gap-6 lg:grid-cols-3">
        <FormCard title="Create Admin User" onSubmit={createAdminUser}>
          <input className="input" placeholder="Full name" value={adminUser.fullName} onChange={(e) => setAdminUser((p) => ({ ...p, fullName: e.target.value }))} required />
          <input className="input" type="email" placeholder="Email" value={adminUser.email} onChange={(e) => setAdminUser((p) => ({ ...p, email: e.target.value }))} required />
          <input className="input" type="password" minLength={8} placeholder="Password (min 8 chars)" value={adminUser.password} onChange={(e) => setAdminUser((p) => ({ ...p, password: e.target.value }))} required />
          <input className="input" placeholder="Phone" value={adminUser.phone} onChange={(e) => setAdminUser((p) => ({ ...p, phone: e.target.value }))} />
          <button className="btn" type="submit">Create Admin</button>
        </FormCard>

        <FormCard title="Create Center" onSubmit={createCenter}>
          <input className="input" placeholder="Center name" value={center.name} onChange={(e) => setCenter((p) => ({ ...p, name: e.target.value }))} required />
          <select className="input" value={center.type} onChange={(e) => setCenter((p) => ({ ...p, type: e.target.value }))}>
            <option value="HOSPITAL">HOSPITAL</option>
            <option value="RTO">RTO</option>
            <option value="PASSPORT_OFFICE">PASSPORT_OFFICE</option>
            <option value="SDM_OFFICE">SDM_OFFICE</option>
            <option value="BANKING">BANKING</option>
            <option value="DTC_BUS_PASS">DTC_BUS_PASS</option>
          </select>
          <input className="input" placeholder="Address" value={center.address} onChange={(e) => setCenter((p) => ({ ...p, address: e.target.value }))} required />
          <button className="btn" type="submit">Create Center</button>
        </FormCard>

        <FormCard title="Create Service" onSubmit={createService}>
          <select className="input" value={service.centerType} onChange={(e) => setService((p) => ({ ...p, centerType: e.target.value }))}>
            <option value="HOSPITAL">HOSPITAL</option>
            <option value="RTO">RTO</option>
            <option value="PASSPORT_OFFICE">PASSPORT_OFFICE</option>
            <option value="SDM_OFFICE">SDM_OFFICE</option>
            <option value="BANKING">BANKING</option>
            <option value="DTC_BUS_PASS">DTC_BUS_PASS</option>
          </select>
          <input className="input" placeholder="Service name" value={service.name} onChange={(e) => setService((p) => ({ ...p, name: e.target.value }))} required />
          <input className="input" placeholder="Service code" value={service.code} onChange={(e) => setService((p) => ({ ...p, code: e.target.value }))} required />
          <input className="input" type="number" min={1} placeholder="Avg minutes" value={service.averageServiceMinutes} onChange={(e) => setService((p) => ({ ...p, averageServiceMinutes: e.target.value }))} required />
          <input className="input" type="number" min={1} placeholder="Counters" value={service.counters} onChange={(e) => setService((p) => ({ ...p, counters: e.target.value }))} required />
          <button className="btn" type="submit">Create Service</button>
        </FormCard>

        <FormCard title="Create Slot" onSubmit={createSlot}>
          <input className="input" type="number" min={1} placeholder="Service ID" value={slot.serviceId} onChange={(e) => setSlot((p) => ({ ...p, serviceId: e.target.value }))} required />
          <input className="input" type="date" value={slot.slotDate} onChange={(e) => setSlot((p) => ({ ...p, slotDate: e.target.value }))} required />
          <input className="input" type="time" value={slot.startTime} onChange={(e) => setSlot((p) => ({ ...p, startTime: e.target.value }))} required />
          <input className="input" type="time" value={slot.endTime} onChange={(e) => setSlot((p) => ({ ...p, endTime: e.target.value }))} required />
          <input className="input" type="number" min={1} placeholder="Capacity" value={slot.capacity} onChange={(e) => setSlot((p) => ({ ...p, capacity: e.target.value }))} required />
          <button className="btn" type="submit">Create Slot</button>
        </FormCard>
      </div>

      <div className="panel p-5">
        <h4 className="text-lg font-bold text-slate-100">View Queue By Center</h4>
        <form className="mt-4 grid gap-3 md:grid-cols-[1.6fr_1fr_auto]" onSubmit={loadCenterQueue}>
          <select
            className="input"
            value={queueView.centerId}
            onChange={(e) => setQueueView((p) => ({ ...p, centerId: e.target.value }))}
            required
          >
            <option value="">Select center</option>
            {centers.map((c) => (
              <option key={c.id} value={c.id}>
                {c.name} ({c.type})
              </option>
            ))}
          </select>
          <input
            className="input"
            type="date"
            value={queueView.date}
            onChange={(e) => setQueueView((p) => ({ ...p, date: e.target.value }))}
          />
          <button className="btn" type="submit" disabled={queueLoading}>
            {queueLoading ? 'Loading...' : 'Load Queue'}
          </button>
        </form>

        <div className="mt-4 overflow-x-auto">
          <table className="min-w-full text-left text-sm">
            <thead className="bg-slate-900 text-slate-300">
              <tr>
                <th className="px-3 py-2">Token</th>
                <th className="px-3 py-2">Service</th>
                <th className="px-3 py-2">User</th>
                <th className="px-3 py-2">Status</th>
                <th className="px-3 py-2">Priority</th>
                <th className="px-3 py-2">Position</th>
                <th className="px-3 py-2">Wait (min)</th>
              </tr>
            </thead>
            <tbody>
              {centerQueue.map((row) => (
                <tr key={row.queueEntryId} className="border-b border-slate-800 text-slate-200">
                  <td className="px-3 py-2 font-semibold text-cyan-200">{row.tokenNumber}</td>
                  <td className="px-3 py-2">{row.serviceName}</td>
                  <td className="px-3 py-2">{row.userName} ({row.userEmail})</td>
                  <td className="px-3 py-2">{row.status}</td>
                  <td className="px-3 py-2">{row.priority}</td>
                  <td className="px-3 py-2">{row.livePosition || '-'}</td>
                  <td className="px-3 py-2">{row.estimatedWaitMinutes ?? '-'}</td>
                </tr>
              ))}
              {!queueLoading && centerQueue.length === 0 && (
                <tr>
                  <td className="px-3 py-4 text-slate-400" colSpan={7}>
                    No queue entries found for selected center/date.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>

      <div className="panel p-5">
        <h4 className="text-lg font-bold text-slate-100">Queue Controls</h4>
        <div className="mt-4 grid gap-3 md:grid-cols-3">
          <input className="input" placeholder="Queue key (e.g. 1:2:2026-04-01)" value={control.queueKey} onChange={(e) => setControl((p) => ({ ...p, queueKey: e.target.value }))} />
          <input className="input" placeholder="Counter name" value={control.counterName} onChange={(e) => setControl((p) => ({ ...p, counterName: e.target.value }))} />
          <input className="input" type="number" min={1} placeholder="Queue Entry ID for complete" value={control.queueEntryId} onChange={(e) => setControl((p) => ({ ...p, queueEntryId: e.target.value }))} />
        </div>

        <div className="mt-4 flex flex-wrap gap-3">
          <button className="btn" onClick={callNext} type="button">Call Next</button>
          <button className="btn-alt" onClick={pauseQueue} type="button">Pause Queue</button>
          <button className="btn-alt" onClick={resumeQueue} type="button">Resume Queue</button>
          <button className="btn" onClick={completeEntry} type="button">Mark Completed</button>
        </div>
      </div>
    </section>
  )
}

function FormCard({ title, children, onSubmit }) {
  return (
    <form className="panel float-in p-5" onSubmit={onSubmit}>
      <h4 className="mb-4 text-lg font-bold text-slate-100">{title}</h4>
      <div className="grid gap-3">{children}</div>
    </form>
  )
}
