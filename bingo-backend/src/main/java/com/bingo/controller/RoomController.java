package com.bingo.controller;

import com.bingo.dto.ActionRequest;
import com.bingo.dto.PlayerRequest;
import com.bingo.model.Player;
import com.bingo.model.Room;
import com.bingo.service.GameService;
import com.bingo.service.RoomService;
import com.bingo.websocket.BingoWebSocketHandler;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/rooms")
@CrossOrigin(origins = "*")
public class RoomController {
    private final RoomService roomService;
    private final GameService gameService;
    private final BingoWebSocketHandler webSocketHandler;

    public RoomController(RoomService roomService, GameService gameService,
                          BingoWebSocketHandler webSocketHandler) {
        this.roomService = roomService;
        this.gameService = gameService;
        this.webSocketHandler = webSocketHandler;
    }

    @PostMapping
    public Map<String, Object> create(@Valid @RequestBody PlayerRequest request) {
        Room room = roomService.create(request.playerName());
        String playerId = room.getHostPlayerId();
        return Map.of("roomCode", room.getCode(), "playerId", playerId, "room", room);
    }

    @PostMapping("/{code}/join")
    public Map<String, Object> join(@PathVariable String code, @Valid @RequestBody PlayerRequest request) {
        Player player = roomService.join(code, request.playerName());
        webSocketHandler.broadcastRoom(code);
        return Map.of("playerId", player.getId(), "room", roomService.getRoom(code));
    }

    @GetMapping("/{code}")
    public Room getRoom(@PathVariable String code) {
        return roomService.getRoom(code);
    }

    @PostMapping("/{code}/start")
    public Map<String, Object> start(@PathVariable String code, @Valid @RequestBody ActionRequest request) {
        gameService.start(code, request.playerId());
        webSocketHandler.broadcastRoom(code);
        return Map.of("message", "Game started", "room", roomService.getRoom(code));
    }

    @PostMapping("/{code}/draw")
    public Map<String, Object> draw(@PathVariable String code, @Valid @RequestBody ActionRequest request) {
        Integer number = gameService.draw(code, request.playerId());
        webSocketHandler.broadcastRoom(code);
        return Map.of("calledNumber", number, "room", roomService.getRoom(code));
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleGameError(RuntimeException exception) {
        return Map.of("error", exception.getMessage());
    }

    @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleValidation(Exception exception) {
        return Map.of("error", "Please provide a valid player name and request.");
    }
}
