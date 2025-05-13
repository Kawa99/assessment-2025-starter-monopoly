package com.cm6123.monopoly.game.spaces;

import com.cm6123.monopoly.game.Game;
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
     * Maximum allowed purchase price for any property.
     */
    private static final int MAX_PURCHASE_PRICE = 500;

    /**
     * Maximum rental value as a percentage of purchase price.
     */
    private static final double MAX_RENTAL_PERCENTAGE = 0.1;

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
        if (price > MAX_PURCHASE_PRICE) {
            throw new IllegalArgumentException(
                    "Purchase price cannot exceed £" + MAX_PURCHASE_PRICE);
        }

        // Validate rental value
        if (rental <= 0) {
            throw new IllegalArgumentException("Rental value must be positive");
        }
        int maxRental = (int) (price * MAX_RENTAL_PERCENTAGE);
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

            // Handles the rental transaction
            int rentPaid = collectRent(player);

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
        int numProperties = Math.min(roadPositions.size() / 2, PropertyType.values().length);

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
     * Transfers the rental value from the landing player to the property owner.
     * For Stage 5, assumes players always have sufficient funds.
     *
     * @param player the player who landed on the property
     * @return the amount of rent collected
     */
    public int collectRent(final Player player) {
        if (owner == null || owner == player) {
            return 0; // No rent if unowned or owned by landing player
        }

        // For Stage 5, assume the players always have sufficient funds
        // Deducts rent from the landing player's balance
        player.setBalance(player.getBalance() - rentalValue);

        // Adds rent to the property owner's balance
        owner.setBalance(owner.getBalance() + rentalValue);

        // Returns the amount collected for reporting
        return rentalValue;
    }
}
