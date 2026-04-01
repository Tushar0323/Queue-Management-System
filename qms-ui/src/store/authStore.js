import { create } from 'zustand'

const STORAGE_KEY = 'qms_auth_v2'

function readStoredAuth() {
  const raw = localStorage.getItem(STORAGE_KEY)
  if (!raw) return null
  try {
    return JSON.parse(raw)
  } catch {
    localStorage.removeItem(STORAGE_KEY)
    return null
  }
}

function persistAuth(auth) {
  if (!auth) {
    localStorage.removeItem(STORAGE_KEY)
    return
  }
  localStorage.setItem(STORAGE_KEY, JSON.stringify(auth))
}

export const useAuthStore = create((set) => ({
  auth: readStoredAuth(),
  setAuth: (auth) => {
    persistAuth(auth)
    set({ auth })
  },
  logout: () => {
    persistAuth(null)
    set({ auth: null })
  },
}))

export function getAccessToken() {
  return useAuthStore.getState().auth?.accessToken || null
}
