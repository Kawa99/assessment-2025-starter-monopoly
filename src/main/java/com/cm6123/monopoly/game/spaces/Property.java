package com.cm6123.monopoly.game.spaces;

import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.Player;

public class Property extends Space {
    /**
     * The purchase price of the property.
     */
    private final int purchasePrice;
    /**
     * The rental value charged when another player lands on this property.
     */
    private final int rentalValue;
    /**
     * The current owner of the property (null if unowned).
     */
    private Player owner;
    /**
     * Maximum allowed purchase price for any property.
     */
    private static final int MAX_PURCHASE_PRICE = 500;
    /**
     * Maximum rental value as percentage of purchase price (10%).
     */
    private static final double MAX_RENTAL_PERCENTAGE = 0.10;

    /**
     * Creates a new Property space.
     *
     * @param name the name of the property
     * @param price the purchase price (must be ≤ 500)
     * @param rent the rental value (must be ≤ 10% of price)
     * @throws IllegalArgumentException if price or rent are invalid
     */
    public Property(final String name, final int price, final int rent) {
        super(name);
        if (price <= 0 || price > MAX_PURCHASE_PRICE) {
            throw new IllegalArgumentException(
                    "Purchase price must be between 1 and " + MAX_PURCHASE_PRICE);
        }
        if (rent <= 0 || rent > price * MAX_RENTAL_PERCENTAGE) {
            throw new IllegalArgumentException(
                    "Rental value must be between 1 and "
                            + (int)(price * MAX_RENTAL_PERCENTAGE));
        }
        this.purchasePrice = price;
        this.rentalValue = rent;
        this.owner = null;
    }

    /**
     * Gets the purchase price of the property.
     *
     * @return the purchase price
     */
    public int getPurchasePrice() {
        return purchasePrice;
    }

    /**
     * Gets the rental value of the property.
     *
     * @return the rental value
     */
    public int getRentalValue() {
        return rentalValue;
    }

    /**
     * Gets the current owner of the property.
     *
     * @return the owner, or null if unowned
     */
    public Player getOwner() {
        return owner;
    }

    /**
     * Sets the owner of the property.
     *
     * @param newOwner the new owner
     */
    public void setOwner(final Player newOwner) {
        this.owner = newOwner;
    }

    /**
     * Whether this property is available for purchase.
     * A property is available if it's unowned and the player has sufficient funds.
     *
     * @param player the player to check
     * @return true if the property can be purchased by this player
     */
    public boolean canBePurchasedBy(final Player player) {
        return owner == null && player.getBalance() >= purchasePrice;
    }

    /**
     * Returns the rent amount for this property.
     *
     * @return the rental value to be paid by a player landing on this space
     */
    public int calculateRent() {
        return rentalValue;
    }

    /**
     * Called when a player lands on this property.
     * If unowned, the player may purchase it.
     *
     * @param player the player who landed here
     * @param game the current game instance
     * @param diceRoll not used for properties
     */
    @Override
    public void landOn(final Player player, final Game game, final int diceRoll) {
        if (owner != null && owner != player) {
            int rentDue = calculateRent();
            // Player can only pay what they have
            int rentToPay = Math.min(rentDue, player.getBalance());

            // Transfer the rent
            player.setBalance(player.getBalance() - rentToPay);
            owner.setBalance(owner.getBalance() + rentToPay);

            // If they couldn't pay full rent, handle bankruptcy
            if (rentToPay < rentDue) {
                player.handleNegativeBalance();

                // Double-check bankruptcy status after handling negative balance
                if (player.getBalance() <= 0 && player.getOwnedProperties().isEmpty()) {
                    player.setBankrupt(true);
                }
            }
        }
    }
}
