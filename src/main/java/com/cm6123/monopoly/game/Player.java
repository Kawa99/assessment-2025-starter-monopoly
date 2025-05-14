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
     * The amount of money a player receives when passing or landing on Home.
     */
    public static final int WAGE = 200;

    /**
     * The starting position of each player.
     */
    private static final int STARTING_POSITION = 0;

    /**
     * Creates a new player.
     *
     * @param playerName the name of the player
     * @param initialBalance the starting balance for the player
     */
    public Player(final String playerName, final int initialBalance) {
        this.name = playerName;
        this.balance = initialBalance;
        this.position = STARTING_POSITION;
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
     * Moves the player by the specified number of spaces.
     *
     * @param spaces the number of spaces to move
     * @param boardSize the total number of spaces on the board
     * @return true if player passes or lands on Home, false otherwise
     */
    public boolean move(final int spaces, final int boardSize) {
        int oldPosition = position;

        position = (position + spaces) % boardSize;

        // Return true if either:
        // 1. New position is less than old position (wrapped around)
        // 2. Total movement was >= board size (complete lap)
        // 3. Landed exactly on Home (position 0) but didn't start there
        return position < oldPosition
                || spaces >= boardSize
                || (position == 0 && oldPosition != 0);
    }

    /**
     * Gets the player's current position on the board (1-based).
     *
     * @return the current position (1 is Home)
     */
    public int getPosition() {
        return position + 1;
    }
    /**
     * Sets the player's position on the board (1-based).
     *
     * @param newPosition the new position (1 is Home)
     */
    public void setPosition(final int newPosition) {
        if (newPosition < 1) {
            throw new IllegalArgumentException("Position must be non-negative");
        }
        this.position = newPosition - 1;
    }

    /**
     * Handles the player passing Go (Home), adding £200 base wage plus
     * 1% of their total rental income from owned properties.
     */
    public void passGo() {
        balance += WAGE;
    }

    /**
     * Checks if the player's cash balance is negative.
     *
     * @return true if balance is less than zero, false otherwise
     */
    public boolean hasNegativeBalance() {
        return balance < 0;
    }

    /**
     * Calculates the player's total assets (cash balance + property values).
     * This requires property information from the Game class.
     *
     * @param propertyValue the total value of all properties owned by the player
     * @return the total assets value
     */
    public int calculateTotalAssets(final int propertyValue) {
        return balance + propertyValue;
    }

    /**
     * Checks if the player is bankrupt (negative balance and no properties).
     * A player is bankrupt when they have a negative balance and own no properties.
     *
     * @param ownedPropertyCount the number of properties owned by the player
     * @return true if the player is bankrupt, false otherwise
     */
    public boolean isBankrupt(final int ownedPropertyCount) {
        return balance < 0 && ownedPropertyCount == 0;
    }

    /**
     * Adds the specified amount to the player's balance.
     * This is used when selling properties during bankruptcy.
     *
     * @param amount the amount to add to the balance
     */
    public void addToBalance(final int amount) {
        this.balance += amount;
    }

    /**
     * Gets a string representation of the player's status including bankruptcy state.
     *
     * @param ownedPropertyCount the number of properties owned by the player
     * @return a string representation of the player's status
     */
    public String getStatus(final int ownedPropertyCount) {
        StringBuilder status = new StringBuilder();
        status.append(name).append(" - Balance: £").append(balance);

        if (isBankrupt(ownedPropertyCount)) {
            status.append(" (BANKRUPT)");
        } else if (hasNegativeBalance()) {
            status.append(" (NEGATIVE BALANCE)");
        }

        return status.toString();
    }
}
