package com.bingo.service;

import com.bingo.model.Player;
import com.bingo.model.Room;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.UUID;

@Service
public class RoomService {
    private final Map<String, Room> rooms = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    public synchronized Room create(String playerName) {
        String code;
        do {
            code = String.format("%04d", random.nextInt(10000));
        } while (rooms.containsKey(code));

        String playerId = UUID.randomUUID().toString();
        Room room = new Room(code, playerId);
        room.getPlayers().put(playerId, new Player(playerId, cleanName(playerName)));
        rooms.put(code, room);
        return room;
    }

    public synchronized Player join(String code, String playerName) {
        Room room = getRoom(code);
        if (room.isStarted()) throw new IllegalStateException("This game has already started.");
        if (room.getPlayers().size() >= 10) throw new IllegalStateException("This room is full (maximum 10 players).");
        String id = UUID.randomUUID().toString();
        Player player = new Player(id, cleanName(playerName));
        room.getPlayers().put(id, player);
        return player;
    }

    public Room getRoom(String code) {
        Room room = rooms.get(code.toUpperCase(Locale.ROOT));
        if (room == null) throw new IllegalArgumentException("Room not found. Check the room code.");
        return room;
    }

    private String cleanName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Player name is required.");
        return name.trim();
    }
}
