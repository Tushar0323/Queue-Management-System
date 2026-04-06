import { useMemo, useState } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { Navigate, Route, Routes } from 'react-router-dom'
import AppHeader from './components/AppHeader'
import ProtectedRoute from './components/ProtectedRoute'
import ToastStack from './components/ToastStack'
import BookingPage from './pages/BookingPage'
import CenterManagementPage from './pages/CenterManagementPage'
import AdminDashboardPage from './pages/AdminDashboardPage'
import DashboardPage from './pages/DashboardPage'
import LandingPage from './pages/LandingPage'
import OtpLoginPage from './pages/LoginPage'
import QueueControlPage from './pages/QueueControlPage'
import ServiceManagementPage from './pages/ServiceManagementPage'
import TokenStatusPage from './pages/TokenStatusPage'
import { logout as logoutAction, selectAuth, setAuth as setAuthAction } from './store/slices/authSlice'

function createToastId() {
  if (globalThis.crypto?.randomUUID) {
    return globalThis.crypto.randomUUID()
  }
  return `toast-${Date.now()}-${Math.random().toString(16).slice(2)}`
}

function App() {
  const dispatch = useDispatch()
  const auth = useSelector(selectAuth)
  const [toasts, setToasts] = useState([])

  const notify = useMemo(
    () => (message, type = 'success') => {
      const id = createToastId()
      setToasts((prev) => [...prev, { id, message, type }])
      setTimeout(() => {
        setToasts((prev) => prev.filter((toast) => toast.id !== id))
      }, 4500)
    },
    [],
  )

  function onAuthenticated(payload) {
    dispatch(setAuthAction(payload))
  }

  function logoutUser() {
    dispatch(logoutAction())
    notify('Logged out successfully', 'success')
  }

  return (
    <main className="min-h-screen bg-grid pb-12 text-slate-100">
      <ToastStack toasts={toasts} onDismiss={(id) => setToasts((prev) => prev.filter((t) => t.id !== id))} />
      <AppHeader auth={auth} onLogout={logoutUser} />

      <Routes>
        <Route path="/" element={<LandingPage auth={auth} />} />
        <Route path="/login" element={<OtpLoginPage auth={auth} onAuthenticated={onAuthenticated} notify={notify} />} />
        <Route
          path="/dashboard"
          element={
            <ProtectedRoute auth={auth}>
              <DashboardPage notify={notify} />
            </ProtectedRoute>
          }
        />
        <Route
          path="/booking"
          element={
            <ProtectedRoute auth={auth}>
              <BookingPage notify={notify} />
            </ProtectedRoute>
          }
        />
        <Route
          path="/token-status"
          element={
            <ProtectedRoute auth={auth}>
              <TokenStatusPage notify={notify} />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin"
          element={
            <ProtectedRoute auth={auth} allowedRoles={['ADMIN', 'SUPER_ADMIN']}>
              <AdminDashboardPage notify={notify} />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/queue-control"
          element={
            <ProtectedRoute auth={auth} allowedRoles={['ADMIN', 'SUPER_ADMIN']}>
              <QueueControlPage notify={notify} />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/centers"
          element={
            <ProtectedRoute auth={auth} allowedRoles={['SUPER_ADMIN']}>
              <CenterManagementPage notify={notify} />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin/services"
          element={
            <ProtectedRoute auth={auth} allowedRoles={['SUPER_ADMIN']}>
              <ServiceManagementPage notify={notify} />
            </ProtectedRoute>
          }
        />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </main>
  )
}

export default App
