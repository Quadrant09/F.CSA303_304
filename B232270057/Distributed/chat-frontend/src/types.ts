export interface Message {
  id: string
  type: 'MESSAGE' | 'ANNOUNCEMENT' | 'REACTION'
  from: string
  text: string
  timestamp: number
  sentBySelf: boolean
  targetMessageId?: string
}

export interface Peer {
  address: string
  status: 'ACTIVE' | 'INACTIVE'
  lastSeen: number
}
