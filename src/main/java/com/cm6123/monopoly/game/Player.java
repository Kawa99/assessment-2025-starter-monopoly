package com.cm6123.monopoly.game;

public class Player {
    /**
     * The name of the player.
     * This is a unique identifier for each player in the game.
     */
    private final String name;
    /**
     * Represents the player's current balance in the game.
     * This value is updated based on gameplay events such as
     * receiving income, paying expenses, or passing certain landmarks.
     */
    private int balance;
    /**
     * Represents the current position of the player on the game board.
     * This value is updated when the player moves and is used to track
     * their location relative to the total spaces on the board.
     */
    private int position;

    /**
     * Creates a new player.
     *
     * @param playerName the name of the player
     * @param initialBalance the starting balance for the player
     */
    public Player(final String playerName, final int initialBalance) {
        this.name = playerName;
        this.balance = initialBalance;
        this.position = 0;
    }

    /**
     * Gets the player's name.
     *
     * @return the player's name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the player's current balance.
     *
     * @return the current balance
     */
    public int getBalance() {
        return balance;
    }

    /**
     * Sets the player's balance.
     *
     * @param newBalance the new balance
     */
    public void setBalance(final int newBalance) {
        this.balance = newBalance;
    }

    /**
     * Gets the player's current position on the board.
     *
     * @return the current position
     */
    public int getPosition() {
        return position;
    }

    /**
     * Sets the player's position on the board.
     *
     * @param newPosition the new position
     */
    public void setPosition(final int newPosition) {
        this.position = newPosition;
    }

    /**
     * Moves the player by the specified number of spaces.
     *
     * @param spaces the number of spaces to move
     * @param boardSize the total number of spaces on the board
     * @return true if player passes or lands on Home, false otherwise
     */
    public boolean move(final int spaces, final int boardSize) {
        int oldPosition = position;
        position = (position + spaces) % boardSize;
        boolean passedGo = position < oldPosition || spaces >= boardSize;
        return passedGo;
    }

    /**
     * Handles the player passing Go (Home), adding £200 to their balance.
     */
    public void passGo() {
        balance += 200;
    }

    /**
     * Checks if the player is bankrupt (balance <= 0).
     *
     * @return true if the player is bankrupt, false otherwise
     */
    public boolean isBankrupt() {
        return balance <= 0;
    }
}
