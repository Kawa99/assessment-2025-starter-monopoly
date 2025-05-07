package com.cm6123.monopoly.game;

public class Player {
    /**
     * The name of the player.
     */
    private final String name;
    /**
     * The player's current balance, updated through game events like income or expenses.
     */
    private int balance;
    /**
     * Current board position of the player, updated after movement.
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

    /**
     * Number of turns the player must skip.
     */
    private int turnsToSkip = 0;

    /**
     * Gets the number of turns the player must skip.
     *
     * @return the number of turns to skip
     */
    public int getTurnsToSkip() {
        return turnsToSkip;
    }

    /**
     * Sets the number of turns the player must skip.
     *
     * @param turns number of turns to skip
     */
    public void setTurnsToSkip(final int turns) {
        this.turnsToSkip = turns;
    }

    /**
     * Decrements the turns to skip counter if positive.
     */
    public void decrementTurnsToSkip() {
        if (turnsToSkip > 0) {
            turnsToSkip--;
        }
    }
}
