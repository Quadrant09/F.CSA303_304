import { useEffect, useRef, useState } from 'react'
import { Client } from '@stomp/stompjs'
import MessageList from './components/MessageList'
import MessageInput from './components/MessageInput'
import PeerList from './components/PeerList'
import './App.css'
import type { Message, Peer } from './types'

const HTTP = import.meta.env.VITE_BACKEND_URL || ''
const WS   = import.meta.env.VITE_BACKEND_WS  || 'ws://localhost:8080/ws'

export default function App() {
  const [messages, setMessages] = useState<Message[]>([])
  const [peers, setPeers] = useState<Peer[]>([])
  const [connected, setConnected] = useState(false)
  const clientRef = useRef<Client | null>(null)

  // WebSocket холболт
  useEffect(() => {
    const client = new Client({
      brokerURL: WS,
      reconnectDelay: 3000,
      onConnect: () => {
        setConnected(true)
        client.subscribe('/topic/messages', (frame) => {
          const msg: Message = JSON.parse(frame.body)
          setMessages((prev) => {
            if (prev.find((m) => m.id === msg.id)) return prev
            return [...prev, msg]
          })
        })
      },
      onDisconnect: () => setConnected(false),
      onStompError: () => setConnected(false),
    })
    client.activate()
    clientRef.current = client
    return () => { client.deactivate() }
  }, [])

  // Өмнөх мессежүүдийг татах
  useEffect(() => {
    fetch(`${HTTP}/api/messages`)
      .then((r) => r.json())
      .then((data: Message[]) => setMessages(data))
      .catch(() => {})
  }, [])

  // Peer жагсаалт — 5 секунд тутамд шинэчлэх
  useEffect(() => {
    const load = () =>
      fetch(`${HTTP}/api/peers`)
        .then((r) => r.json())
        .then((data: Peer[]) => setPeers(data))
        .catch(() => {})
    load()
    const id = setInterval(load, 5000)
    return () => clearInterval(id)
  }, [])

  const handleSend = async (text: string, type: Message['type'], targetMessageId?: string) => {
    await fetch(`${HTTP}/api/send`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ text, type, targetMessageId }),
    })
  }

  return (
    <div className="layout">
      <aside className="sidebar">
        <div className="node-info">
          <span className={`dot ${connected ? 'online' : 'offline'}`} />
          {connected ? 'Холбогдсон' : 'Холбогдоогүй'}
        </div>
        <PeerList peers={peers} />
      </aside>
      <main className="chat">
        <MessageList messages={messages} />
        <MessageInput onSend={handleSend} />
      </main>
    </div>
  )
}
