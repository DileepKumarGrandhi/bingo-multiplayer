package com.bingo.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Room {
    private final String code;
    private final String hostPlayerId;
    private final Map<String, Player> players = new LinkedHashMap<>();
    private final List<Integer> calledNumbers = new ArrayList<>();
    private boolean started;
    private String winnerPlayerId;

    public Room(String code, String hostPlayerId) {
        this.code = code;
        this.hostPlayerId = hostPlayerId;
    }

    public String getCode() { return code; }
    public String getHostPlayerId() { return hostPlayerId; }
    public Map<String, Player> getPlayers() { return players; }
    public List<Integer> getCalledNumbers() { return calledNumbers; }
    public boolean isStarted() { return started; }
    public void setStarted(boolean started) { this.started = started; }
    public String getWinnerPlayerId() { return winnerPlayerId; }
    public void setWinnerPlayerId(String winnerPlayerId) { this.winnerPlayerId = winnerPlayerId; }
}
