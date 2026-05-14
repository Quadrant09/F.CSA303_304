import type { Peer } from '../types'
import './PeerList.css'

interface Props {
  peers: Peer[]
}

export default function PeerList({ peers }: Props) {
  return (
    <div className="peer-list">
      <h3 className="peer-title">Peers ({peers.filter(p => p.status === 'ACTIVE').length} онлайн)</h3>
      {peers.length === 0 && <p className="no-peers">Peer байхгүй</p>}
      {peers.map((peer) => (
        <div key={peer.address} className={`peer-item ${peer.status.toLowerCase()}`}>
          <span className="peer-dot" />
          <span className="peer-addr">{peer.address}</span>
        </div>
      ))}
    </div>
  )
}
