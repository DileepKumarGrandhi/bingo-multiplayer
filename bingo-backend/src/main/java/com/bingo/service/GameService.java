package com.bingo.service;

import com.bingo.model.Player;
import com.bingo.model.Room;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class GameService {
    private final RoomService roomService;

    public GameService(RoomService roomService) {
        this.roomService = roomService;
    }

    public synchronized void start(String code, String playerId) {
        Room room = roomService.getRoom(code);
        requireHost(room, playerId);
        if (room.getPlayers().size() < 2) throw new IllegalStateException("At least 2 players are required to start.");
        if (room.isStarted()) throw new IllegalStateException("Game has already started.");
        room.setStarted(true);
    }

    public synchronized Integer draw(String code, String playerId) {
        Room room = roomService.getRoom(code);
        requireHost(room, playerId);
        if (!room.isStarted()) throw new IllegalStateException("Start the game before drawing numbers.");
        if (room.getWinnerPlayerId() != null) throw new IllegalStateException("The game is already over.");

        List<Integer> remaining = new ArrayList<>();
        for (int n = 1; n <= 75; n++) {
            if (!room.getCalledNumbers().contains(n)) remaining.add(n);
        }
        if (remaining.isEmpty()) throw new IllegalStateException("All numbers have been drawn.");

        Collections.shuffle(remaining);
        int number = remaining.get(0);
        room.getCalledNumbers().add(number);

        for (Player player : room.getPlayers().values()) {
            player.getCard().mark(number);
            if (player.getCard().hasWinningLine() && room.getWinnerPlayerId() == null) {
                player.setWinner(true);
                room.setWinnerPlayerId(player.getId());
            }
        }
        return number;
    }

    private void requireHost(Room room, String playerId) {
        if (!room.getHostPlayerId().equals(playerId)) {
            throw new IllegalArgumentException("Only the room host can perform this action.");
        }
    }
}
