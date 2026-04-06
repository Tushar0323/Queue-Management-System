import { configureStore } from '@reduxjs/toolkit'
import { authReducer, persistAuth, selectAuth } from './slices/authSlice'
import { persistQueueState, queueReducer } from './slices/queueSlice'

export const store = configureStore({
  reducer: {
    auth: authReducer,
    queue: queueReducer,
  },
})

let previousAuth = selectAuth(store.getState())
let previousQueueState = store.getState().queue

store.subscribe(() => {
  const state = store.getState()
  const nextAuth = selectAuth(state)
  const nextQueueState = state.queue

  if (nextAuth !== previousAuth) {
    persistAuth(nextAuth)
    previousAuth = nextAuth
  }

  if (nextQueueState !== previousQueueState) {
    persistQueueState(nextQueueState)
    previousQueueState = nextQueueState
  }
})
