import { useState } from 'react'
import type { Message } from '../types'
import './MessageInput.css'

interface Props {
  onSend: (text: string, type: Message['type'], targetId?: string) => void
}

export default function MessageInput({ onSend }: Props) {
  const [text, setText] = useState('')
  const [type, setType] = useState<Message['type']>('MESSAGE')

  const submit = () => {
    const t = text.trim()
    if (!t) return
    onSend(t, type)
    setText('')
  }

  return (
    <div className="input-bar">
      <select className="type-select" value={type} onChange={(e) => setType(e.target.value as Message['type'])}>
        <option value="MESSAGE">💬 Мессеж</option>
        <option value="ANNOUNCEMENT">📢 Зарлал</option>
        <option value="REACTION">👍 Reaction</option>
      </select>
      <input
        className="text-input"
        value={text}
        onChange={(e) => setText(e.target.value)}
        onKeyDown={(e) => e.key === 'Enter' && submit()}
        placeholder="Мессеж бичнэ үү..."
      />
      <button className="send-btn" onClick={submit}>Илгээх</button>
    </div>
  )
}
