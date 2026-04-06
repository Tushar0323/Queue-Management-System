import { useEffect, useMemo, useState } from 'react'
import { useDispatch } from 'react-redux'
import { useNavigate } from 'react-router-dom'
import { api, endpoints } from '../lib/api'
import { setActiveToken, setSelection } from '../store/slices/queueSlice'

const priorities = ['NORMAL', 'PRIORITY']

export default function BookingPage({ notify }) {
  const navigate = useNavigate()
  const dispatch = useDispatch()
  const [centers, setCenters] = useState([])
  const [services, setServices] = useState([])
  const [loading, setLoading] = useState(false)
  const [form, setForm] = useState({ centerType: '', centerId: '', serviceId: '', priority: 'NORMAL' })

  useEffect(() => {
    api.get(endpoints.centers)
      .then(({ data }) => setCenters(data))
      .catch(() => notify('Unable to load centers', 'error'))
  }, [notify])

  useEffect(() => {
    if (!form.centerId) {
      setServices([])
      return
    }
    api.get(endpoints.servicesByCenter(form.centerId))
      .then(({ data }) => setServices(data))
      .catch(() => notify('Unable to load services', 'error'))
  }, [form.centerId, notify])

  const centerTypes = useMemo(() => [...new Set(centers.map((c) => c.type))], [centers])
  const filteredCenters = useMemo(
    () => centers.filter((center) => center.type === form.centerType),
    [centers, form.centerType],
  )

  async function submitBooking(event) {
    event.preventDefault()
    setLoading(true)
    try {
      const payload = {
        centerId: Number(form.centerId),
        serviceId: Number(form.serviceId),
        priority: form.priority,
      }
      const { data } = await api.post(endpoints.queueBook, payload)
      dispatch(setSelection({ centerId: Number(form.centerId), serviceId: Number(form.serviceId) }))
      dispatch(setActiveToken(data))
      notify(`Token ${data.tokenNumber} booked successfully`, 'success')
      navigate('/token-status')
    } catch (error) {
      notify(error?.response?.data?.message || 'Token booking failed', 'error')
    } finally {
      setLoading(false)
    }
  }

  return (
    <section className="mx-auto max-w-3xl px-4 pt-8 md:px-6">
      <article className="panel p-7">
        <h2 className="text-2xl font-bold text-slate-100">Book Token</h2>
        <p className="mt-1 text-sm text-slate-400">Select center and service, then join the live queue.</p>

        <form className="mt-6 grid gap-4" onSubmit={submitBooking}>
          <select
            className="input"
            value={form.centerType}
            onChange={(event) => setForm((prev) => ({ ...prev, centerType: event.target.value, centerId: '', serviceId: '' }))}
            required
          >
            <option value="">Select center type</option>
            {centerTypes.map((type) => <option key={type} value={type}>{type}</option>)}
          </select>

          <select
            className="input"
            value={form.centerId}
            onChange={(event) => setForm((prev) => ({ ...prev, centerId: event.target.value, serviceId: '' }))}
            required
            disabled={!form.centerType}
          >
            <option value="">Select center</option>
            {filteredCenters.map((center) => <option key={center.id} value={center.id}>{center.name}</option>)}
          </select>

          <select
            className="input"
            value={form.serviceId}
            onChange={(event) => setForm((prev) => ({ ...prev, serviceId: event.target.value }))}
            required
            disabled={!form.centerId}
          >
            <option value="">Select service</option>
            {services.map((service) => <option key={service.id} value={service.id}>{service.name} ({service.code})</option>)}
          </select>

          <select className="input" value={form.priority} onChange={(event) => setForm((prev) => ({ ...prev, priority: event.target.value }))}>
            {priorities.map((priority) => <option key={priority} value={priority}>{priority}</option>)}
          </select>

          <button className="btn" type="submit" disabled={loading}>
            {loading ? 'Booking...' : 'Confirm Booking'}
          </button>
        </form>
      </article>
    </section>
  )
}
