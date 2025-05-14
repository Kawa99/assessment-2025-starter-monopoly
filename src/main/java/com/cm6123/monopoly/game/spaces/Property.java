package com.cm6123.monopoly.game.spaces;

import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.GameConstants;
import com.cm6123.monopoly.game.Player;
import com.cm6123.monopoly.game.spaces.types.PropertyType;
import com.cm6123.monopoly.game.spaces.types.SpaceType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a property space that can be purchased and owned by players.
 */
public class Property extends Space {
    /**
     * Logger for the Property class.
     */
    private static final Logger LOGGER = LogManager.getLogger(Property.class);

    /**
     * The purchase price of this property.
     */
    private final int purchasePrice;

    /**
     * The rental value of this property.
     */
    private final int rentalValue;

    /**
     * The current owner of this property (null if unowned).
     */
    private Player owner;

    /**
     * The maximum allowed rental value as a proportion of purchase price (10%).
     */
    public static final double MAX_RENTAL_RATIO = 0.1;

    /**
     * Creates a new Property space.
     *
     * @param name the name of the property (e.g., "Mayfair")
     * @param price the purchase price (must be positive and not exceed £500)
     * @param rental the rental value (must be positive and not exceed 10% of purchase price)
     * @throws IllegalArgumentException if any validation constraints are violated
     */
    public Property(final String name, final int price, final int rental) {
        super(name, SpaceType.PROPERTY);

        // Validate purchase price
        if (price <= 0) {
            throw new IllegalArgumentException("Purchase price must be positive");
        }
        if (price > GameConstants.MAX_PROPERTY_PRICE) {
            throw new IllegalArgumentException(
                    "Purchase price cannot exceed £" + GameConstants.MAX_PROPERTY_PRICE);
        }

        // Validate rental value
        if (rental <= 0) {
            throw new IllegalArgumentException("Rental value must be positive");
        }
        int maxRental = (int) (price * MAX_RENTAL_RATIO);
        if (rental > maxRental) {
            throw new IllegalArgumentException(
                    "Rental value cannot exceed 10% of purchase price (£" + maxRental + ")");
        }

        this.purchasePrice = price;
        this.rentalValue = rental;
        this.owner = null; // Initially unowned
    }

    /**
     * Handles what happens when a player lands on a property space.
     *
     * @param player the player who landed on the space
     * @param game the current game instance
     * @param diceRoll the total value of the dice roll (not used for properties)
     */
    @Override
    public void landOn(final Player player, final Game game, final int diceRoll) {
        LOGGER.info("Player {} landed on property {}", player.getName(), getName());

        if (!isOwned()) {
            // Property is unowned - offer to purchase
            LOGGER.info("Property {} is unowned", getName());

            boolean wantsToPurchase = game.offerPropertyPurchase(player, this);

            if (wantsToPurchase && canAffordPurchase(player)) {
                // Player chooses to purchase and has enough money
                purchase(player);
                LOGGER.info("Player {} purchased {}", player.getName(), getName());
            } else if (wantsToPurchase) {
                // Player wants to purchase but can't afford it
                LOGGER.info("Player {} cannot afford to purchase {}", player.getName(), getName());
                game.notifyInsufficientFunds(player, this);
            } else {
                // Player declines to purchase
                LOGGER.info("Player {} declined to purchase {}", player.getName(), getName());
            }
        } else if (owner != player) {
            // Property is owned by another player - collect rent
            LOGGER.info("Property {} is owned by {}", getName(), owner.getName());

            // This will handle bankruptcy if the player can't afford rent
            int rentPaid = game.processRentPayment(player, owner, this);

            // Notify about the rent payment
            game.notifyRentPaid(player, owner, this, rentPaid);
        } else {
            // Property is owned by the current player - no action
            LOGGER.info("Player {} landed on their own property {}", player.getName(), getName());
            game.notifyLandedOnOwnProperty(player, this);
        }
    }

    /**
     * Checks if a player can afford to purchase this property.
     *
     * @param player the player to check
     * @return true if the player can afford the purchase, false otherwise
     */
    public boolean canAffordPurchase(final Player player) {
        return player.getBalance() >= purchasePrice;
    }

    /**
     * Processes the purchase of this property by a player.
     * Updates ownership and deducts the purchase price from the player's balance.
     *
     * @param player the player purchasing the property
     * @return true if the purchase was successful, false otherwise
     */
    public boolean purchase(final Player player) {
        if (!canAffordPurchase(player)) {
            return false;
        }

        // Deduct purchase price from player's balance
        player.setBalance(player.getBalance() - purchasePrice);

        // Set the owner
        this.owner = player;

        return true;
    }

    /**
     * Gets the purchase price of this property.
     *
     * @return the purchase price
     */
    public int getPurchasePrice() {
        return purchasePrice;
    }

    /**
     * Gets the rental value of this property.
     *
     * @return the rental value
     */
    public int getRentalValue() {
        return rentalValue;
    }

    /**
     * Gets the current owner of this property.
     *
     * @return the owner, or null if unowned
     */
    public Player getOwner() {
        return owner;
    }

    /**
     * Sets the owner of this property.
     *
     * @param newOwner the new owner, or null to make it unowned
     */
    public void setOwner(final Player newOwner) {
        this.owner = newOwner;
    }

    /**
     * Checks if this property is currently owned.
     *
     * @return true if owned, false otherwise
     */
    public boolean isOwned() {
        return owner != null;
    }

    /**
     * Places property spaces on the board.
     * Properties are placed on Road spaces, making up approximately half of all Road spaces.
     *
     * @param spaces the list of board spaces
     * @param boardSize the total size of the board
     */
    public static void placeProperties(final List<Space> spaces, final int boardSize) {
        // Find available Road spaces
        List<Integer> roadPositions = findRoadPositions(spaces);

        // Calculate how many properties to place (approximately half of road spaces)
        int numProperties = Math.min(roadPositions.size() / GameConstants.HALF_OF_NUMERATOR, PropertyType.values().length);

        // Must have at least one property
        numProperties = Math.max(1, numProperties);

        // Select evenly distributed positions for properties
        List<Integer> propertyPositions = selectPropertyPositions(roadPositions, numProperties);

        // Place properties at selected positions
        placePropertiesAtPositions(spaces, propertyPositions);
    }

    /**
     * Finds the positions of all Road spaces on the board.
     *
     * @param spaces the list of board spaces
     * @return list of indices where Road spaces are located
     */
    private static List<Integer> findRoadPositions(final List<Space> spaces) {
        List<Integer> roadPositions = new ArrayList<>();

        for (int i = 0; i < spaces.size(); i++) {
            if (spaces.get(i).getType() == SpaceType.ROAD) {
                roadPositions.add(i);
            }
        }

        return roadPositions;
    }

    /**
     * Selects positions for properties, ensuring they are evenly distributed.
     *
     * @param roadPositions list of positions with Road spaces
     * @param numProperties number of properties to place
     * @return list of selected positions for properties
     */
    private static List<Integer> selectPropertyPositions(
            final List<Integer> roadPositions, final int numProperties) {

        List<Integer> selectedPositions = new ArrayList<>();
        if (numProperties <= 0 || roadPositions.isEmpty()) {
            return selectedPositions;
        }

        // For very few road spaces
        if (roadPositions.size() <= numProperties) {
            return new ArrayList<>(roadPositions);
        }

        // Calculate spacing between properties for even distribution
        double spacing = (double) roadPositions.size() / numProperties;

        // Select positions with appropriate spacing
        for (int i = 0; i < numProperties; i++) {
            int index = (int) Math.floor(i * spacing);
            selectedPositions.add(roadPositions.get(index));
        }

        return selectedPositions;
    }

    /**
     * Places properties at the selected positions on the board.
     *
     * @param spaces the list of board spaces
     * @param propertyPositions the positions where properties should be placed
     */
    private static void placePropertiesAtPositions(
            final List<Space> spaces, final List<Integer> propertyPositions) {

        PropertyType[] propertyTypes = PropertyType.values();

        // Ensure we don't try to place more properties than we have types
        int numPropertiesToPlace = Math.min(propertyPositions.size(), propertyTypes.length);

        // Place properties, using different property types
        for (int i = 0; i < numPropertiesToPlace; i++) {
            int position = propertyPositions.get(i);

            // Select a property type based on position (for distribution of property values)
            PropertyType propertyType = propertyTypes[i % propertyTypes.length];

            // Create and place the property
            Property property = propertyType.createProperty();
            spaces.set(position, property);
        }
    }

    /**
     * Collects rent from a player who landed on this property.
     * Handles cases where players cannot afford the full rent amount.
     *
     * @param player the player who landed on the property
     * @return the amount of rent collected (may be less than the rental value)
     */
    public int collectRent(final Player player) {
        if (owner == null || owner == player) {
            return 0; // No rent if unowned or owned by landing player
        }

        // Calculate how much rent the player can actually pay
        int rentToPay = Math.min(rentalValue, player.getBalance());

        // Deduct available rent from the landing player's balance
        player.setBalance(player.getBalance() - rentToPay);

        // Add the collected rent to the property owner's balance
        owner.setBalance(owner.getBalance() + rentToPay);

        // Return the amount actually collected for reporting
        return rentToPay;
    }

    /**
     * Checks if this property has the lowest purchase price among a list of properties.
     *
     * @param properties list of properties to compare with
     * @return true if this property has the lowest purchase price, false otherwise
     */
    public boolean hasLowestPurchasePrice(final List<Property> properties) {
        if (properties == null || properties.isEmpty()) {
            return false;
        }

        for (Property property : properties) {
            if (property.getPurchasePrice() < this.purchasePrice) {
                return false;
            }
        }

        return true;
    }

    /**
     * Calculates the selling price of this property (50% of purchase price).
     *
     * @return the amount that would be received if this property is sold
     */
    public int getSellingPrice() {
        return purchasePrice / GameConstants.HALF_OF_NUMERATOR;
    }

    /**
     * Sells this property and returns 50% of the purchase price.
     * Clears ownership so the property becomes available again.
     *
     * @return the amount received from selling (50% of purchase price)
     * @throws IllegalStateException if the property is not owned
     */
    public int sellProperty() {
        if (owner == null) {
            throw new IllegalStateException("Cannot sell an unowned property");
        }

        // Calculate selling price (50% of purchase price)
        int sellingPrice = purchasePrice / GameConstants.HALF_OF_NUMERATOR;

        // Clear ownership
        owner = null;

        // Return the selling price
        return sellingPrice;
    }
}
