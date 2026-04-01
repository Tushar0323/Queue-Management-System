import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'

export function createWsClient(baseUrl, { onQueueUpdate, onNearTurn }) {
  const client = new Client({
    reconnectDelay: 4000,
    webSocketFactory: () => new SockJS(`${baseUrl}/ws`),
    onStompError: (frame) => {
      console.error('STOMP error:', frame.headers.message)
    },
  })

  let queueSubscription
  let nearTurnSubscription
  let connected = false
  let pendingCenterId = null

  function subscribeQueueInternal(centerId) {
    queueSubscription?.unsubscribe()
    if (!centerId) return
    queueSubscription = client.subscribe(`/topic/queue/${centerId}`, (message) => {
      const payload = JSON.parse(message.body)
      onQueueUpdate?.(payload)
    })
  }

  client.onConnect = () => {
    connected = true
    if (onNearTurn) {
      nearTurnSubscription = client.subscribe('/user/queue/turn-near', (message) => {
        const payload = JSON.parse(message.body)
        onNearTurn(payload)
      })
    }

    if (pendingCenterId) {
      subscribeQueueInternal(pendingCenterId)
    }
  }

  client.onWebSocketClose = () => {
    connected = false
  }

  return {
    connect: () => client.activate(),
    disconnect: () => {
      connected = false
      queueSubscription?.unsubscribe()
      nearTurnSubscription?.unsubscribe()
      client.deactivate()
    },
    subscribeQueue: (centerId) => {
      pendingCenterId = centerId || null
      if (!centerId || !connected) return
      subscribeQueueInternal(centerId)
    },
  }
}
