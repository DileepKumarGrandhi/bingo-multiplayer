# Multiplayer Bingo

A small multiplayer Bingo MVP:
- Java 17+ / Spring Boot 3 / Maven backend
- REST APIs for rooms, joining and starting
- Native WebSocket broadcasts for live room updates
- HTML/CSS/JavaScript frontend
- In-memory rooms (rooms are lost when backend restarts)
- 2–10 players per room; first horizontal, vertical or diagonal line wins
- Centre FREE square counts as marked

## Requirements
- JDK 17 or newer
- Maven 3.8+
- VS Code with Extension Pack for Java (recommended)
- Internet access on first Maven build so dependencies can download

## Run locally

### 1. Start backend
Open `bingo-backend` in VS Code or a terminal:

```bash
cd bingo-backend
mvn spring-boot:run
```

Backend: http://localhost:8080

### 2. Start frontend
Open `bingo-frontend/index.html` in a browser, or use VS Code Live Server.
The page defaults to `http://localhost:8080` for its API and WebSocket connection.

If you use Live Server, that's fine: frontend and backend run on separate local ports.

### 3. Test multiplayer
1. Open the frontend in two or more browser windows (or devices on the same network).
2. In the first window, enter a name and create a room.
3. Copy the room code.
4. In the other windows, enter a name and join with that code.
5. The host starts the game and draws numbers.
6. All players see called numbers and their cards update live.

For a second device on your Wi-Fi, replace `localhost` in the frontend's backend URL fields with your computer's LAN IP, and make sure port 8080 is reachable.

## API overview
- `POST /api/rooms` `{ "playerName": "Alex" }` -> creates room and host
- `POST /api/rooms/{code}/join` `{ "playerName": "Sam" }` -> joins room
- `GET /api/rooms/{code}` -> room snapshot
- `POST /api/rooms/{code}/start` `{ "playerId": "..." }` -> host starts game
- `POST /api/rooms/{code}/draw` `{ "playerId": "..." }` -> host draws next number
- WebSocket: `ws://localhost:8080/ws?room=ROOMCODE`

## Deployment note
Vercel does not run a traditional Java Spring Boot server. Deploy `bingo-frontend` to Vercel and deploy `bingo-backend` to a Java-capable host. Configure the frontend's backend URL in `bingo-frontend/js/config.js` before deploying:
- `API_BASE_URL`: backend HTTPS URL
- `WS_BASE_URL`: backend WSS URL

The backend currently allows cross-origin requests for development. Before production, restrict allowed origins to your deployed Vercel domain.

## Important MVP limitations
- In-memory only: a backend restart clears all rooms.
- No user accounts, database, chat, reconnection identity recovery, or anti-cheat system.
- Anyone who knows a room code can view its state; game actions still require the player ID.
