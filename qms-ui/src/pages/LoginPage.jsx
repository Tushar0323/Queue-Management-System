import { useEffect, useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { api, endpoints } from '../lib/api'

export default function LoginPage({ auth, onAuthenticated, notify }) {
  const navigate = useNavigate()
  const location = useLocation()
  const [phone, setPhone] = useState('')
  const [otp, setOtp] = useState('')
  const [fullName, setFullName] = useState('')
  const [step, setStep] = useState('REQUEST_OTP')
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    if (!auth?.accessToken) return
    if (auth.role === 'ADMIN') {
      navigate('/admin', { replace: true })
      return
    }
    navigate('/dashboard', { replace: true })
  }, [auth, navigate])

  function handleAuthenticated(payload) {
    onAuthenticated(payload)

    const target = location.state?.from
    if (target) {
      navigate(target, { replace: true })
      return
    }

    if (payload.role === 'ADMIN' || payload.role === 'SUPER_ADMIN') {
      navigate('/admin', { replace: true })
      return
    }
    navigate('/dashboard', { replace: true })
  }

  async function sendOtp(event) {
    event.preventDefault()
    setLoading(true)
    try {
      await api.post(endpoints.sendOtp, { phone })
      setStep('VERIFY_OTP')
      notify('OTP sent to your mobile number (mock SMS in backend logs).', 'success')
    } catch (error) {
      notify(error?.response?.data?.message || 'Unable to send OTP', 'error')
    } finally {
      setLoading(false)
    }
  }

  async function verifyOtp(event) {
    event.preventDefault()
    setLoading(true)
    try {
      const { data } = await api.post(endpoints.verifyOtp, { phone, otp, fullName })
      handleAuthenticated(data)
      notify('Logged in successfully', 'success')
    } catch (error) {
      notify(error?.response?.data?.message || 'OTP verification failed', 'error')
    } finally {
      setLoading(false)
    }
  }

  return (
    <section className="mx-auto mt-10 w-full max-w-xl px-4 md:px-0">
      <article className="panel float-in p-7">
        <h2 className="text-2xl font-bold text-slate-100">OTP Login</h2>
        <p className="mt-1 text-sm text-slate-400">Sign in using your Indian mobile number.</p>

        {step === 'REQUEST_OTP' ? (
          <form className="mt-6 grid gap-4" onSubmit={sendOtp}>
            <input
              className="input"
              placeholder="10-digit mobile number"
              maxLength={10}
              value={phone}
              onChange={(event) => setPhone(event.target.value.replace(/[^0-9]/g, '').slice(0, 10))}
              required
            />
            <button className="btn" type="submit" disabled={loading}>
              {loading ? 'Sending OTP...' : 'Send OTP'}
            </button>
          </form>
        ) : (
          <form className="mt-6 grid gap-4" onSubmit={verifyOtp}>
            <input className="input" value={phone} disabled />
            <input
              className="input"
              placeholder="6-digit OTP"
              maxLength={6}
              value={otp}
              onChange={(event) => setOtp(event.target.value.replace(/[^0-9]/g, '').slice(0, 6))}
              required
            />
            <input
              className="input"
              placeholder="Full name (optional for first login)"
              value={fullName}
              onChange={(event) => setFullName(event.target.value)}
            />
            <div className="flex gap-3">
              <button className="btn" type="submit" disabled={loading}>
                {loading ? 'Verifying...' : 'Verify OTP'}
              </button>
              <button className="btn-alt" type="button" onClick={() => setStep('REQUEST_OTP')}>
                Resend
              </button>
            </div>
          </form>
        )}
      </article>
    </section>
  )
}
