import { Link, NavLink } from 'react-router-dom'

export default function AppHeader({ auth, onLogout }) {
  const isAuthenticated = Boolean(auth?.accessToken)
  const isAdmin = auth?.role === 'ADMIN' || auth?.role === 'SUPER_ADMIN'
  const isSuperAdmin = auth?.role === 'SUPER_ADMIN'

  return (
    <header className="sticky top-0 z-40 border-b border-cyan-300/20 bg-slate-950/80 backdrop-blur-xl">
      <div className="mx-auto flex max-w-7xl flex-wrap items-center justify-between gap-4 px-4 py-4 md:px-6">
        <div>
          <p className="text-xs font-semibold uppercase tracking-[0.25em] text-cyan-300">Queue Management System</p>
          <h1 className="text-2xl font-black text-slate-100 md:text-3xl">Citizen Service Queue Grid</h1>
        </div>

        <div className="flex items-center gap-5">
          <nav className="flex items-center gap-3 text-sm font-semibold">
            <NavLink className={({ isActive }) => (isActive ? 'text-cyan-300' : 'text-slate-400 hover:text-slate-100')} to="/">
              Home
            </NavLink>
            {!isAuthenticated && (
              <NavLink className={({ isActive }) => (isActive ? 'text-cyan-300' : 'text-slate-400 hover:text-slate-100')} to="/login">
                Login
              </NavLink>
            )}
            {isAuthenticated && (
              <NavLink className={({ isActive }) => (isActive ? 'text-cyan-300' : 'text-slate-400 hover:text-slate-100')} to="/dashboard">
                Dashboard
              </NavLink>
            )}
            {isAuthenticated && (
              <NavLink className={({ isActive }) => (isActive ? 'text-cyan-300' : 'text-slate-400 hover:text-slate-100')} to="/booking">
                Book Token
              </NavLink>
            )}
            {isAuthenticated && (
              <NavLink className={({ isActive }) => (isActive ? 'text-cyan-300' : 'text-slate-400 hover:text-slate-100')} to="/token-status">
                Token Status
              </NavLink>
            )}
            {isAdmin && (
              <NavLink className={({ isActive }) => (isActive ? 'text-cyan-300' : 'text-slate-400 hover:text-slate-100')} to="/admin">
                Admin
              </NavLink>
            )}
            {isAdmin && (
              <NavLink className={({ isActive }) => (isActive ? 'text-cyan-300' : 'text-slate-400 hover:text-slate-100')} to="/admin/queue-control">
                Queue Control
              </NavLink>
            )}
            {isSuperAdmin && (
              <NavLink className={({ isActive }) => (isActive ? 'text-cyan-300' : 'text-slate-400 hover:text-slate-100')} to="/admin/centers">
                Centers
              </NavLink>
            )}
            {isSuperAdmin && (
              <NavLink className={({ isActive }) => (isActive ? 'text-cyan-300' : 'text-slate-400 hover:text-slate-100')} to="/admin/services">
                Services
              </NavLink>
            )}
          </nav>

          {isAuthenticated ? (
            <div className="text-right">
              <p className="text-sm font-semibold text-slate-100">{auth.fullName}</p>
              <p className="text-xs text-slate-400">{auth.role}</p>
              <button className="mt-1 text-sm font-semibold text-cyan-300 hover:text-cyan-200" onClick={onLogout} type="button">
                Logout
              </button>
            </div>
          ) : (
            <Link className="rounded-full border border-cyan-300/40 bg-cyan-500/15 px-4 py-2 text-sm font-semibold text-cyan-100 hover:bg-cyan-400/25" to="/login">
              Sign In
            </Link>
          )}
        </div>
      </div>
    </header>
  )
}
