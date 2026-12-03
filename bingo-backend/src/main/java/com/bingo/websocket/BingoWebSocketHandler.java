package com.bingo.websocket;

import com.bingo.service.RoomService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class BingoWebSocketHandler extends TextWebSocketHandler {
    private final Map<String, Set<WebSocketSession>> sessions = new ConcurrentHashMap<>();
    private final ObjectMapper mapper;
    private final RoomService roomService;

    public BingoWebSocketHandler(ObjectMapper mapper, RoomService roomService) {
        this.mapper = mapper;
        this.roomService = roomService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String code = getRoomCode(session);
        try {
            roomService.getRoom(code);
            sessions.computeIfAbsent(code, key -> ConcurrentHashMap.newKeySet()).add(session);
            sendSnapshot(code);
        } catch (RuntimeException ex) {
            session.close(CloseStatus.BAD_DATA.withReason("Invalid room code"));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String code = getRoomCode(session);
        Set<WebSocketSession> roomSessions = sessions.get(code);
        if (roomSessions != null) {
            roomSessions.remove(session);
            if (roomSessions.isEmpty()) sessions.remove(code);
        }
    }

    public void broadcastRoom(String code) {
        sendSnapshot(code);
    }

    private void sendSnapshot(String code) {
        Set<WebSocketSession> roomSessions = sessions.get(code);
        if (roomSessions == null || roomSessions.isEmpty()) return;
        try {
            String json = mapper.writeValueAsString(Map.of(
                    "type", "ROOM_UPDATE",
                    "room", roomService.getRoom(code)
            ));
            TextMessage message = new TextMessage(json);
            for (WebSocketSession session : roomSessions) {
                try {
                    if (session.isOpen()) session.sendMessage(message);
                } catch (Exception ignored) {
                    // A disconnected client must not prevent updates to other players.
                }
            }
        } catch (Exception ignored) {
            // The REST operation remains successful even if a client disconnects.
        }
    }

    private String getRoomCode(WebSocketSession session) {
        String query = session.getUri() == null ? "" : session.getUri().getQuery();
        if (query == null) return "";
        for (String part : query.split("&")) {
            String[] pair = part.split("=", 2);
            if (pair.length == 2 && pair[0].equals("room")) return pair[1].toUpperCase();
        }
        return "";
    }
}
