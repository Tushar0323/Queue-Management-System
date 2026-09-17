import { useEffect, useMemo, useState } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { API_BASE_URL, api, endpoints } from '../lib/api'
import { createWsClient } from '../lib/ws'
import { setActiveToken as setActiveTokenAction } from '../store/slices/queueSlice'

export default function TokenStatusPage({ notify }) {
  const dispatch = useDispatch()
  const activeToken = useSelector((state) => state.queue.activeToken)
  const [status, setStatus] = useState(activeToken)

  // Create WebSocket client once on mount - don't recreate on dependency changes
  const wsClient = useMemo(
    () => createWsClient(API_BASE_URL, {
      onQueueUpdate: (payload) => {
        setStatus((prev) => {
          if (!prev?.queueEntryId || payload.queueEntryId === prev.queueEntryId) {
            dispatch(setActiveTokenAction(payload))
            return payload
          }
          return prev
        })
      },
      onNearTurn: (payload) => {
        notify(`Token ${payload.tokenNumber} is near.`, 'success')
      },
    }),
    // Only recreate if notify changes (rare case)
    [notify, dispatch],
  )

  useEffect(() => {
    wsClient.connect()
    return () => wsClient.disconnect()
  }, [wsClient])

  useEffect(() => {
    if (status?.queueEntryId) {
      return
    }

    api.get(endpoints.myTickets(2, 1))
      .then(({ data }) => {
        if (!Array.isArray(data) || data.length === 0) {
          return
        }

        const latest = data[0]
        const fallbackStatus = {
          queueEntryId: latest.queueEntryId,
          tokenNumber: latest.tokenNumber,
          queueKey: latest.queueKey,
          bookingKey: latest.bookingKey,
          position: latest.livePosition ?? 0,
          totalInQueue: latest.livePosition ?? 0,
          estimatedWaitMinutes: latest.estimatedWaitMinutes ?? 0,
          status: latest.status,
          nearTurn: (latest.livePosition ?? 0) > 0 && (latest.livePosition ?? 0) <= 3,
        }
        setStatus(fallbackStatus)
        dispatch(setActiveTokenAction(fallbackStatus))
      })
      .catch(() => {
        // Ignore fallback errors so the page can still render empty state gracefully.
      })
  }, [dispatch, status?.queueEntryId])

  useEffect(() => {
    if (!status?.queueEntryId) return
    api.get(endpoints.queueStatus(status.queueEntryId))
      .then(({ data }) => {
        setStatus(data)
        dispatch(setActiveTokenAction(data))
      })
      .catch(() => notify('Unable to fetch live token status', 'error'))
  }, [dispatch, notify, status?.queueEntryId])

  useEffect(() => {
    if (!status?.queueKey) return
    const centerId = Number(String(status.queueKey).split(':')[0])
    if (!Number.isNaN(centerId) && centerId > 0) {
      wsClient.subscribeQueue(centerId)
    }
  }, [status?.queueKey, wsClient])

  if (!status?.queueEntryId) {
    return (
      <section className="mx-auto max-w-3xl px-4 pt-10 md:px-6">
        <article className="panel p-7">
          <h2 className="text-2xl font-bold text-slate-100">Token Status</h2>
          <p className="mt-3 text-slate-400">No active token found. Please book a token first.</p>
        </article>
      </section>
    )
  }

  const qrUrl = useMemo(
    () => `https://api.qrserver.com/v1/create-qr-code/?size=180x180&data=${encodeURIComponent(status.bookingKey || status.tokenNumber)}`,
    [status.bookingKey, status.tokenNumber],
  )
  const progress = Math.min(100, Math.max(8, (status.position > 0 ? (1 / status.position) * 100 : 100)))

  return (
    <section className="mx-auto max-w-4xl px-4 pt-8 md:px-6">
      <article className="panel p-7">
        <h2 className="text-2xl font-bold text-slate-100">Live Token Status</h2>

        <div className="mt-6 grid gap-6 md:grid-cols-[1fr_220px]">
          <div className="grid gap-3 text-sm">
            <Metric label="Token" value={status.tokenNumber} />
            <Metric label="Queue Position" value={String(status.position ?? '-')} />
            <Metric label="Queue Length" value={String(status.totalInQueue ?? '-')} />
            <Metric label="Estimated Wait" value={`${status.estimatedWaitMinutes ?? 0} min`} />
            <Metric label="Status" value={status.status} />

            <div className="mt-2">
              <p className="mb-2 text-xs uppercase tracking-wider text-slate-400">Queue Progress</p>
              <div className="h-2 rounded-full bg-slate-800">
                <div className="h-2 rounded-full bg-cyan-400 transition-all" style={{ width: `${progress}%` }} />
              </div>
            </div>
          </div>

          <div className="rounded-2xl border border-cyan-300/20 bg-slate-900/70 p-3">
            <img alt="Token QR" className="mx-auto h-44 w-44 rounded-md bg-white p-2" src={qrUrl} />
            <p className="mt-2 text-center text-xs text-slate-400">Scan at center counter</p>
          </div>
        </div>
      </article>
    </section>
  )
}

function Metric({ label, value }) {
  return (
    <div className="flex items-center justify-between rounded-xl border border-slate-700 bg-slate-900/60 px-3 py-2">
      <span className="text-slate-400">{label}</span>
      <span className="font-semibold text-slate-100">{value}</span>
    </div>
  )
}
