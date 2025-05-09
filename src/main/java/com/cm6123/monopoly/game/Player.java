package com.cm6123.monopoly.game;

import java.util.ArrayList;
import java.util.List;
import com.cm6123.monopoly.game.spaces.Property;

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
     * Fixed amount awarded when a player when landing on or passing home.
     */
    private static final int WAGE = 200;

    /**
     * Bonus added to rent based on the owner's total balance (1%).
     */
    private static final double RENTAL_BONUS_PERCENTAGE = 0.01; // 1%

    private int lastRoll1;
    private int lastRoll2;

    public int getLastRoll1() {
        return lastRoll1;
    }

    public int getLastRoll2() {
        return lastRoll2;
    }

    public void setLastRolls(final int roll1, final int roll2) {
        this.lastRoll1 = roll1;
        this.lastRoll2 = roll2;
    }

    public int getTotalRoll() {
        return lastRoll1 + lastRoll2;
    }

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
        if (newPosition < 0) {
            throw new IllegalArgumentException("Position cannot be negative");
        }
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
     * Handles the player passing Go (Home), adding £200 base wage plus
     * 1% of their total rental income from owned properties.
     */
    public void passGo() {
        int rentalBonus = (int) (calculateTotalRentalIncome() * RENTAL_BONUS_PERCENTAGE);
        balance += WAGE + rentalBonus;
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

    /**
     * List of properties currently owned by the player.
     */
    private final List<Property> ownedProperties = new ArrayList<>();

    /**
     * Returns a copy of the player's owned properties.
     *
     * @return a list of properties owned by the player
     */
    public List<Property> getOwnedProperties() {
        return new ArrayList<>(ownedProperties);
    }

    /**
     * Adds a property to the player's ownership.
     *
     * @param property the property to add
     */
    public void addProperty(final Property property) {
        ownedProperties.add(property);
    }

    /**
     * Removes a property from the player's ownership.
     *
     * @param property the property to remove
     */
    public void removeProperty(final Property property) {
        ownedProperties.remove(property);
    }

    /**
     * Calculates the total rental income from all owned properties.
     *
     * @return the sum of rental values
     */
    public int calculateTotalRentalIncome() {
        return ownedProperties.stream()
                .mapToInt(Property::getRentalValue)
                .sum();
    }

    /**
     * Calculates the total purchase value of all owned properties.
     *
     * @return the sum of property purchase prices
     */
    public int calculateTotalPropertyValue() {
        return ownedProperties.stream()
                .mapToInt(Property::getPurchasePrice)
                .sum();
    }

    /**
     * Indicates whether the player is bankrupt and out of the game.
     */
    private boolean bankrupt = false;

    /**
     * Determines if the player is bankrupt.
     * A player is considered bankrupt if explicitly marked as such,
     * or if they have no money and own no properties.
     *
     * @return true if the player is bankrupt; false otherwise
     */
    public boolean isBankrupt() {
        return bankrupt || (balance <= 0 && ownedProperties.isEmpty());
    }

    /**
     * Sets the player's bankruptcy status.
     *
     * @param isBankrupt true to mark the player as bankrupt; false otherwise
     */
    public void setBankrupt(final boolean isBankrupt) {
        this.bankrupt = isBankrupt;
    }

    /**
     * Attempts to recover from a negative balance by selling owned properties.
     *
     * Properties are sold starting with the lowest purchase price, at 50% value.
     * If the player still has a non-positive balance and no properties left, they are declared bankrupt.
     */
    public void handleNegativeBalance() {
        // Reset bankrupt status at start
        bankrupt = false;

        // If player has properties, attempt to sell them to recover
        while (balance < 0 && !ownedProperties.isEmpty()) {
            // Find property with the lowest purchase price
            Property lowestPriceProperty = ownedProperties.stream()
                    .min((p1, p2) -> Integer.compare(p1.getPurchasePrice(), p2.getPurchasePrice()))
                    .orElse(null);

            if (lowestPriceProperty == null) {
                break;
            }

            // Sell property at 50% value
            int salePrice = lowestPriceProperty.getPurchasePrice() / 2;
            balance += salePrice;

            // Remove property from ownership
            lowestPriceProperty.setOwner(null);
            removeProperty(lowestPriceProperty);
        }

        // If still negative or zero with no properties left, declare bankruptcy
        if (balance <= 0 && ownedProperties.isEmpty()) {
            bankrupt = true;
        }
    }
}
