import { useEffect, useRef } from 'react'
import type { Message } from '../types'
import './MessageList.css'

interface Props {
  messages: Message[]
}

const TYPE_LABEL: Record<string, string> = {
  MESSAGE: '',
  ANNOUNCEMENT: '📢',
  REACTION: '👍',
}

export default function MessageList({ messages }: Props) {
  const bottomRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages])

  return (
    <div className="message-list">
      {messages.length === 0 && (
        <p className="empty">Мессеж байхгүй байна</p>
      )}
      {messages.map((msg) => (
        <div key={msg.id} className={`bubble ${msg.type.toLowerCase()} ${msg.sentBySelf ? 'self' : 'other'}`}>
          <div className="bubble-header">
            <span className="from">{msg.sentBySelf ? 'Би' : msg.from}</span>
            <span className="badge">{TYPE_LABEL[msg.type] || msg.type}</span>
          </div>
          <div className="bubble-text">{msg.text}</div>
          {msg.targetMessageId && (
            <div className="target-id">↩ {msg.targetMessageId.slice(0, 8)}...</div>
          )}
        </div>
      ))}
      <div ref={bottomRef} />
    </div>
  )
}
