# Distributed Student Notification System — B232270057

Peer-to-peer distributed notification system using Spring Boot + SQLite.

---

## LAN дээр найзуудтай холбогдох

### 1. Өөрийн IP олох
```bash
ip addr show | grep "inet " | grep -v 127
```

### 2. `.env` файл засах
```bash
# MY_IP = чиний IP
# SEED_PEERS = найзуудын IP:8080 таслалаар тусгаарлан
MY_IP=192.168.1.15
SEED_PEERS=192.168.1.20:8080,192.168.1.25:8080,192.168.1.30:8080
```

### 3. Портоо нээх
```bash
sudo ufw allow 8080/tcp
```

### 4. Ажиллуулах
```bash
docker compose up --build
```

Swagger UI: `http://localhost:8080/swagger-ui.html`

---

## Локал тест (3 node нэг машин дээр)

```bash
docker compose -f docker-compose.local.yml up --build
```

- node1 → http://localhost:8081
- node2 → http://localhost:8082
- node3 → http://localhost:8083

---

## API

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/notifications | Receive message from peer |
| POST | /api/send | Send new message to all peers |
| GET | /api/messages | Get message history |
| POST | /api/peers | Register a peer |
| GET | /api/peers | List all peers |
| DELETE | /api/peers/{address} | Remove a peer |
| GET | /api/health | Health check |

### Мессеж илгээх
```bash
curl -X POST http://localhost:8080/api/send \
  -H "Content-Type: application/json" \
  -d '{"text": "Сайн уу!", "type": "MESSAGE"}'
```

### Peer нэмэх (хожим нэмэхэд)
```bash
curl -X POST http://localhost:8080/api/peers \
  -H "Content-Type: application/json" \
  -d '{"address": "192.168.1.35:8080"}'
```

---

## Tests
```bash
cd chat && mvn test
```
