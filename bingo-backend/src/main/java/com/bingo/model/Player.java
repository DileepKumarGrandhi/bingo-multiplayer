package com.bingo.model;

public class Player {
    private final String id;
    private final String name;
    private final BingoCard card;
    private boolean winner;

    public Player(String id, String name) {
        this.id = id;
        this.name = name;
        this.card = new BingoCard();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public BingoCard getCard() { return card; }
    public boolean isWinner() { return winner; }
    public void setWinner(boolean winner) { this.winner = winner; }
}
