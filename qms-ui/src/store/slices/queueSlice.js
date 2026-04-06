import { createSlice } from '@reduxjs/toolkit'

const STORAGE_KEY = 'qms_queue_state'

const defaultState = {
  selectedCenterId: null,
  selectedServiceId: null,
  activeToken: null,
}

function normalizeQueueState(value) {
  if (!value || typeof value !== 'object') return defaultState
  return {
    selectedCenterId: value.selectedCenterId ?? null,
    selectedServiceId: value.selectedServiceId ?? null,
    activeToken: value.activeToken ?? null,
  }
}

function readStoredQueueState() {
  if (typeof window === 'undefined') return defaultState
  const raw = localStorage.getItem(STORAGE_KEY)
  if (!raw) return defaultState

  try {
    const parsed = JSON.parse(raw)
    const stateCandidate = parsed?.state ?? parsed
    return normalizeQueueState(stateCandidate)
  } catch {
    localStorage.removeItem(STORAGE_KEY)
    return defaultState
  }
}

export function persistQueueState(queueState) {
  if (typeof window === 'undefined') return
  const partialState = normalizeQueueState(queueState)
  localStorage.setItem(STORAGE_KEY, JSON.stringify(partialState))
}

const queueSlice = createSlice({
  name: 'queue',
  initialState: readStoredQueueState(),
  reducers: {
    setSelection: (state, action) => {
      const { centerId, serviceId } = action.payload ?? {}
      state.selectedCenterId = centerId ?? null
      state.selectedServiceId = serviceId ?? null
    },
    setActiveToken: (state, action) => {
      state.activeToken = action.payload ?? null
    },
  },
})

export const { setSelection, setActiveToken } = queueSlice.actions
export const queueReducer = queueSlice.reducer
