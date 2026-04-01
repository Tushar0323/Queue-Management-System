const STORAGE_KEY = 'qms_auth'

export function saveAuth(authPayload) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(authPayload))
}

export function readAuth() {
  const raw = localStorage.getItem(STORAGE_KEY)
  if (!raw) return null
  try {
    return JSON.parse(raw)
  } catch {
    localStorage.removeItem(STORAGE_KEY)
    return null
  }
}

export function clearAuth() {
  localStorage.removeItem(STORAGE_KEY)
}

export function getAccessToken() {
  return readAuth()?.accessToken || null
}
