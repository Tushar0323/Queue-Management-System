import { useState } from 'react'
import { api, endpoints } from '../lib/api'

const initialRegister = {
  fullName: '',
  email: '',
  password: '',
  phone: '',
}

const initialLogin = {
  email: '',
  password: '',
}

export default function AuthCard({ onAuthenticated, notify }) {
  const [mode, setMode] = useState('login')
  const [loading, setLoading] = useState(false)
  const [loginForm, setLoginForm] = useState(initialLogin)
  const [registerForm, setRegisterForm] = useState(initialRegister)

  async function submitLogin(event) {
    event.preventDefault()
    setLoading(true)
    try {
      const { data } = await api.post(endpoints.login, loginForm)
      onAuthenticated(data)
      notify('Welcome back!', 'success')
    } catch (error) {
      notify(error?.response?.data?.message || 'Login failed', 'error')
    } finally {
      setLoading(false)
    }
  }

  async function submitRegister(event) {
    event.preventDefault()
    setLoading(true)
    try {
      const { data } = await api.post(endpoints.register, registerForm)
      onAuthenticated(data)
      notify('Account created successfully', 'success')
    } catch (error) {
      notify(error?.response?.data?.message || 'Registration failed', 'error')
    } finally {
      setLoading(false)
    }
  }

  return (
    <section className="panel float-in scan-line mx-auto mt-8 w-full max-w-2xl p-6 md:p-8">
      <div className="mb-6 flex items-center justify-between">
        <h2 className="text-2xl font-bold text-slate-100">Citizen Access</h2>
        <div className="inline-flex rounded-full border border-cyan-300/20 bg-slate-900/70 p-1 text-sm font-semibold">
          <button
            className={`rounded-full px-4 py-1.5 transition ${mode === 'login' ? 'bg-cyan-400/30 text-cyan-100' : 'text-slate-400'}`}
            onClick={() => setMode('login')}
            type="button"
          >
            Login
          </button>
          <button
            className={`rounded-full px-4 py-1.5 transition ${mode === 'register' ? 'bg-cyan-400/30 text-cyan-100' : 'text-slate-400'}`}
            onClick={() => setMode('register')}
            type="button"
          >
            Register
          </button>
        </div>
      </div>

      {mode === 'login' ? (
        <form className="grid gap-4" onSubmit={submitLogin}>
          <input
            className="input"
            placeholder="Email"
            type="email"
            required
            value={loginForm.email}
            onChange={(event) => setLoginForm((prev) => ({ ...prev, email: event.target.value }))}
          />
          <input
            className="input"
            placeholder="Password"
            type="password"
            required
            value={loginForm.password}
            onChange={(event) => setLoginForm((prev) => ({ ...prev, password: event.target.value }))}
          />
          <button
            disabled={loading}
            className="btn disabled:opacity-60"
            type="submit"
          >
            {loading ? 'Signing in...' : 'Login'}
          </button>
        </form>
      ) : (
        <form className="grid gap-4" onSubmit={submitRegister}>
          <input
            className="input"
            placeholder="Full name"
            required
            value={registerForm.fullName}
            onChange={(event) => setRegisterForm((prev) => ({ ...prev, fullName: event.target.value }))}
          />
          <input
            className="input"
            placeholder="Email"
            type="email"
            required
            value={registerForm.email}
            onChange={(event) => setRegisterForm((prev) => ({ ...prev, email: event.target.value }))}
          />
          <input
            className="input"
            placeholder="Password (min 8 chars)"
            type="password"
            minLength={8}
            required
            value={registerForm.password}
            onChange={(event) => setRegisterForm((prev) => ({ ...prev, password: event.target.value }))}
          />
          <input
            className="input"
            placeholder="Phone"
            value={registerForm.phone}
            onChange={(event) => setRegisterForm((prev) => ({ ...prev, phone: event.target.value }))}
          />
          <button
            disabled={loading}
            className="btn disabled:opacity-60"
            type="submit"
          >
            {loading ? 'Creating account...' : 'Register'}
          </button>
        </form>
      )}
      <p className="mt-4 text-sm text-slate-400">Admin users should login with backend-seeded ADMIN credentials.</p>
    </section>
  )
}
