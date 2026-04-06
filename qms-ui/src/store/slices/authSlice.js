import { createSlice } from '@reduxjs/toolkit'

const STORAGE_KEY = 'qms_auth_v2'

function readStoredAuth() {
  if (typeof window === 'undefined') return null
  const raw = localStorage.getItem(STORAGE_KEY)
  if (!raw) return null
  try {
    return JSON.parse(raw)
  } catch {
    localStorage.removeItem(STORAGE_KEY)
    return null
  }
}

export function persistAuth(auth) {
  if (typeof window === 'undefined') return
  if (!auth) {
    localStorage.removeItem(STORAGE_KEY)
    return
  }
  localStorage.setItem(STORAGE_KEY, JSON.stringify(auth))
}

const authSlice = createSlice({
  name: 'auth',
  initialState: {
    auth: readStoredAuth(),
  },
  reducers: {
    setAuth: (state, action) => {
      state.auth = action.payload ?? null
    },
    logout: (state) => {
      state.auth = null
    },
  },
})

export const { setAuth, logout } = authSlice.actions
export const authReducer = authSlice.reducer
export const selectAuth = (state) => state.auth.auth
