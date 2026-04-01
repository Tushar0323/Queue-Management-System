import { useState } from 'react'
import { api, endpoints } from '../lib/api'

export default function QueueControlPage({ notify }) {
  const [form, setForm] = useState({ queueKey: '', counterName: 'Counter-1', queueEntryId: '' })

  async function callNext() {
    try {
      const { data } = await api.post(endpoints.adminNext, { queueKey: form.queueKey, counterName: form.counterName })
      notify(`Called token ${data.tokenNumber}`, 'success')
    } catch (error) {
      notify(error?.response?.data?.message || 'Call next failed', 'error')
    }
  }

  async function pauseQueue() {
    try {
      await api.post(endpoints.adminPause, { queueKey: form.queueKey })
      notify('Queue paused', 'success')
    } catch (error) {
      notify(error?.response?.data?.message || 'Pause failed', 'error')
    }
  }

  async function resumeQueue() {
    try {
      await api.post(endpoints.adminResume, { queueKey: form.queueKey })
      notify('Queue resumed', 'success')
    } catch (error) {
      notify(error?.response?.data?.message || 'Resume failed', 'error')
    }
  }

  async function completeEntry() {
    try {
      await api.post(endpoints.adminComplete(Number(form.queueEntryId)))
      notify('Token marked as completed', 'success')
    } catch (error) {
      notify(error?.response?.data?.message || 'Completion failed', 'error')
    }
  }

  return (
    <section className="mx-auto max-w-4xl px-4 pt-8 md:px-6">
      <article className="panel p-7">
        <h2 className="text-2xl font-bold text-slate-100">Queue Control Panel</h2>
        <p className="mt-1 text-sm text-slate-400">Operate live queue flow in real time.</p>

        <div className="mt-5 grid gap-3">
          <input className="input" placeholder="Queue key (e.g. 1:2:2026-04-01)" value={form.queueKey} onChange={(e) => setForm((p) => ({ ...p, queueKey: e.target.value }))} />
          <input className="input" placeholder="Counter name" value={form.counterName} onChange={(e) => setForm((p) => ({ ...p, counterName: e.target.value }))} />
          <input className="input" type="number" min={1} placeholder="Queue Entry ID (for complete)" value={form.queueEntryId} onChange={(e) => setForm((p) => ({ ...p, queueEntryId: e.target.value }))} />
        </div>

        <div className="mt-6 flex flex-wrap gap-3">
          <button className="btn" onClick={callNext} type="button">Call Next</button>
          <button className="btn-alt" onClick={pauseQueue} type="button">Pause</button>
          <button className="btn-alt" onClick={resumeQueue} type="button">Resume</button>
          <button className="btn" onClick={completeEntry} type="button">Complete</button>
        </div>
      </article>
    </section>
  )
}
