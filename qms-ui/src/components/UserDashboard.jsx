import { useEffect, useMemo, useState } from 'react'
import { API_BASE_URL, api, endpoints } from '../lib/api'
import { createWsClient } from '../lib/ws'

const priorityOptions = ['NORMAL', 'PRIORITY']

export default function UserDashboard({ notify }) {
  const [centers, setCenters] = useState([])
  const [services, setServices] = useState([])
  const [centersLoading, setCentersLoading] = useState(false)
  const [servicesLoading, setServicesLoading] = useState(false)
  const [loading, setLoading] = useState(false)
  const [liveStatus, setLiveStatus] = useState(null)
  const [recentTickets, setRecentTickets] = useState([])
  const [recentLoading, setRecentLoading] = useState(false)
  const [estimate, setEstimate] = useState(null)
  const [lastNearToken, setLastNearToken] = useState('')

  const [form, setForm] = useState({
    centerType: '',
    centerId: '',
    serviceId: '',
    slotId: '',
    priority: 'NORMAL',
  })

  const centerTypes = useMemo(() => {
    return [...new Set(centers.map((center) => center.type))]
  }, [centers])

  const filteredCenters = useMemo(() => {
    if (!form.centerType) return []
    return centers.filter((center) => center.type === form.centerType)
  }, [centers, form.centerType])

  const wsClient = useMemo(
    () =>
      createWsClient(API_BASE_URL, {
        onQueueUpdate: (payload) => {
          setLiveStatus(payload)
          if (payload?.nearTurn && payload?.tokenNumber && payload.tokenNumber !== lastNearToken) {
            setLastNearToken(payload.tokenNumber)
            notify(`Token ${payload.tokenNumber} is near. Please proceed to waiting area.`, 'success')
          }
        },
        onNearTurn: (payload) => {
          notify(`Your token ${payload.tokenNumber} is near. Please be ready.`, 'success')
          setLiveStatus(payload)
        },
      }),
    [lastNearToken, notify],
  )

  useEffect(() => {
    wsClient.connect()
    return () => wsClient.disconnect()
  }, [wsClient])

  useEffect(() => {
    setCentersLoading(true)
    api
      .get(endpoints.centers)
      .then(({ data }) => setCenters(data))
      .catch(() => notify('Unable to load centers', 'error'))
      .finally(() => setCentersLoading(false))
  }, [notify])

  useEffect(() => {
    setRecentLoading(true)
    api
      .get(endpoints.myTickets(2, 5))
      .then(({ data }) => {
        setRecentTickets(data)
        setLiveStatus((prevStatus) => {
          if (prevStatus || data.length === 0) {
            return prevStatus
          }

          return {
            queueEntryId: data[0].queueEntryId,
            tokenNumber: data[0].tokenNumber,
            queueKey: data[0].queueKey,
            bookingKey: data[0].bookingKey,
            position: data[0].livePosition,
            totalInQueue: '-',
            estimatedWaitMinutes: data[0].estimatedWaitMinutes ?? 0,
            status: data[0].status,
            nearTurn: data[0].livePosition > 0 && data[0].livePosition <= 3,
          }
        })
      })
      .catch(() => notify('Unable to load recent tickets', 'error'))
      .finally(() => setRecentLoading(false))
  }, [notify])

  useEffect(() => {
    if (!form.centerId) {
      setServices([])
      return
    }
    setServicesLoading(true)
    api
      .get(endpoints.servicesByCenter(form.centerId))
      .then(({ data }) => setServices(data))
      .catch(() => notify('Unable to load services', 'error'))
      .finally(() => setServicesLoading(false))
  }, [form.centerId, notify])

  async function bookToken(event) {
    event.preventDefault()
    setLoading(true)
    try {
      const payload = {
        centerId: Number(form.centerId),
        serviceId: Number(form.serviceId),
        slotId: form.slotId ? Number(form.slotId) : null,
        priority: form.priority,
      }
      const { data } = await api.post(endpoints.queueBook, payload)
      setLiveStatus(data)
      wsClient.subscribeQueue(data.queueKey)

      const statusResponse = await api.get(endpoints.queueStatus(data.queueEntryId))
      setLiveStatus(statusResponse.data)

      const estimateResponse = await api.get(endpoints.queueEstimate(data.queueKey))
      setEstimate(estimateResponse.data)

      notify(`Token booked: ${data.tokenNumber}`, 'success')
    } catch (error) {
      notify(error?.response?.data?.message || 'Booking failed', 'error')
    } finally {
      setLoading(false)
    }
  }

  return (
    <section className="grid gap-6 lg:grid-cols-[1.1fr_1fr]">
      <article className="panel float-in p-6">
        <h3 className="mb-1 text-xl font-bold text-slate-100">Book Token</h3>
        <p className="mb-5 text-sm text-slate-400">Choose your office and service to join today&apos;s queue remotely.</p>

        <form className="grid gap-4" onSubmit={bookToken}>
          <select
            className="input"
            value={form.centerType}
            onChange={(event) =>
              setForm((prev) => ({
                ...prev,
                centerType: event.target.value,
                centerId: '',
                serviceId: '',
              }))
            }
            required
          >
            <option value="">Select service type</option>
            {centersLoading && <option value="" disabled>Loading service types...</option>}
            {!centersLoading && centerTypes.length === 0 && <option value="" disabled>No service types available</option>}
            {centerTypes.map((type) => (
              <option key={type} value={type}>
                {type}
              </option>
            ))}
          </select>

          <select
            className="input"
            value={form.centerId}
            onChange={(event) => setForm((prev) => ({ ...prev, centerId: event.target.value, serviceId: '' }))}
            required
            disabled={!form.centerType}
          >
            <option value="">Select service center</option>
            {form.centerType && filteredCenters.length === 0 && <option value="" disabled>No centers found for selected type</option>}
            {filteredCenters.map((center) => (
              <option key={center.id} value={center.id}>
                {center.name} ({center.type})
              </option>
            ))}
          </select>

          <select
            className="input"
            value={form.serviceId}
            onChange={(event) => setForm((prev) => ({ ...prev, serviceId: event.target.value }))}
            required
            disabled={!form.centerId}
          >
            <option value="">Select service</option>
            {servicesLoading && <option value="" disabled>Loading services...</option>}
            {!servicesLoading && form.centerId && services.length === 0 && <option value="" disabled>No services available for selected center</option>}
            {services.map((service) => (
              <option key={service.id} value={service.id}>
                {service.name} ({service.code})
              </option>
            ))}
          </select>

          <input
            className="input"
            value={form.slotId}
            onChange={(event) => setForm((prev) => ({ ...prev, slotId: event.target.value }))}
            placeholder="Optional slot id"
            type="number"
            min={1}
          />

          <select
            className="input"
            value={form.priority}
            onChange={(event) => setForm((prev) => ({ ...prev, priority: event.target.value }))}
          >
            {priorityOptions.map((option) => (
              <option key={option} value={option}>
                {option}
              </option>
            ))}
          </select>

          <button
            className="btn-alt disabled:opacity-60"
            disabled={loading}
            type="submit"
          >
            {loading ? 'Booking...' : 'Book Token'}
          </button>
        </form>
      </article>

      <article className="panel float-in p-6">
        <h3 className="text-xl font-bold text-slate-100">Live Queue</h3>
        {!liveStatus ? (
          <p className="mt-3 text-sm text-slate-400">Book a token to start real-time tracking.</p>
        ) : (
          <div className="mt-4 grid gap-3 text-sm text-slate-300">
            <Metric label="Token" value={liveStatus.tokenNumber} />
            <Metric label="Queue Key" value={liveStatus.queueKey} />
            <Metric label="Booking Key" value={liveStatus.bookingKey} />
            <Metric label="Position" value={String(liveStatus.position)} />
            <Metric label="Total In Queue" value={String(liveStatus.totalInQueue)} />
            <Metric label="Estimated Wait" value={`${liveStatus.estimatedWaitMinutes} min`} />
            <Metric label="Status" value={liveStatus.status} />
            <Metric label="Near Turn" value={liveStatus.nearTurn ? 'Yes' : 'No'} />
          </div>
        )}

        {estimate && (
          <div className="mt-5 rounded-2xl border border-cyan-400/20 bg-cyan-500/10 p-4 text-sm text-cyan-100">
            <p className="font-semibold">AI Estimate Summary</p>
            <p>Queue length: {estimate.currentQueueLength}</p>
            <p>Avg service: {estimate.averageServiceMinutes.toFixed(1)} min</p>
            <p>Counters: {estimate.activeCounters}</p>
            <p>Expected wait: {estimate.estimatedWaitMinutes} min</p>
          </div>
        )}

        <div className="mt-5 rounded-2xl border border-slate-700 bg-slate-900/70 p-4 text-sm">
          <p className="font-semibold text-slate-100">Recent Tickets (Last 2 days, max 5)</p>
          {recentLoading && <p className="mt-2 text-slate-400">Loading recent tickets...</p>}
          {!recentLoading && recentTickets.length === 0 && <p className="mt-2 text-slate-400">No recent tickets found.</p>}
          <div className="mt-3 grid gap-2">
            {recentTickets.map((ticket) => (
              <button
                key={ticket.queueEntryId}
                type="button"
                className="rounded-lg border border-slate-700 px-3 py-2 text-left transition hover:border-cyan-300/40 hover:bg-slate-800/70"
                onClick={() =>
                  setLiveStatus({
                    queueEntryId: ticket.queueEntryId,
                    tokenNumber: ticket.tokenNumber,
                    queueKey: ticket.queueKey,
                    bookingKey: ticket.bookingKey,
                    position: ticket.livePosition,
                    totalInQueue: '-',
                    estimatedWaitMinutes: ticket.estimatedWaitMinutes ?? 0,
                    status: ticket.status,
                    nearTurn: ticket.livePosition > 0 && ticket.livePosition <= 3,
                  })
                }
              >
                <div className="flex items-center justify-between">
                  <span className="font-semibold text-slate-100">{ticket.tokenNumber}</span>
                  <span className="text-xs text-slate-400">{ticket.status}</span>
                </div>
                <p className="text-xs text-slate-400">{ticket.centerName} | {ticket.serviceName}</p>
              </button>
            ))}
          </div>
        </div>
      </article>
    </section>
  )
}

function Metric({ label, value }) {
  return (
    <div className="flex items-center justify-between rounded-lg border border-slate-700 bg-slate-900/70 px-3 py-2">
      <span className="text-slate-400">{label}</span>
      <span className="font-semibold text-slate-100">{value || '-'}</span>
    </div>
  )
}
