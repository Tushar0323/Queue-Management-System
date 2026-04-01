import { Link } from 'react-router-dom'

export default function LandingPage({ auth }) {
  return (
    <section className="mx-auto grid max-w-7xl gap-8 px-4 pt-10 md:px-6 lg:grid-cols-[1.3fr_1fr]">
      <article className="panel float-in p-8">
        <p className="text-xs uppercase tracking-[0.22em] text-cyan-300">Civic Queue Platform</p>
        <h2 className="mt-3 text-4xl font-black leading-tight text-slate-100 md:text-5xl">Queue Smarter for RTO, Hospitals, Banks and SDM Offices</h2>
        <p className="mt-5 max-w-2xl text-slate-300">
          Book tokens remotely, track live queue movement, and arrive only when your turn is close.
          Built for production-grade government service delivery.
        </p>
        <div className="mt-7 flex flex-wrap gap-3">
          <Link className="btn" to={auth?.accessToken ? '/booking' : '/login'}>
            Book Token
          </Link>
          <Link className="btn-alt" to={auth?.accessToken ? '/token-status' : '/login'}>
            Track My Token
          </Link>
        </div>
      </article>

      <aside className="panel float-in p-6">
        <h3 className="text-xl font-bold text-slate-100">Platform Capabilities</h3>
        <ul className="mt-4 grid gap-3 text-sm text-slate-300">
          <li className="rounded-xl border border-slate-700 bg-slate-900/60 px-3 py-2">OTP mobile login with secure JWT sessions</li>
          <li className="rounded-xl border border-slate-700 bg-slate-900/60 px-3 py-2">Real-time queue updates over WebSocket</li>
          <li className="rounded-xl border border-slate-700 bg-slate-900/60 px-3 py-2">Priority queues backed by Redis ZSET</li>
          <li className="rounded-xl border border-slate-700 bg-slate-900/60 px-3 py-2">Kafka-driven event notifications and audit logs</li>
        </ul>
      </aside>
    </section>
  )
}
