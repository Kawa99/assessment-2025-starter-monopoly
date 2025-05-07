package com.cm6123.monopoly.game.spaces;

import java.util.HashSet;
import java.util.Set;

/**
 * Represents a congestion zone on the board.
 * A congestion zone is a collection of road spaces where players must pay a fine when landing.
 */
public class CongestionZone {
    /**
     * Holds the set of board positions corresponding to the roads included
     * in this congestion zone. A road position is represented as an integer,
     * which identifies its location on the game board.
     *
     * This set is mutable during the lifecycle of the congestion zone, allowing
     * adding or removing road positions dynamically. It is primarily used
     * to determine whether a player's position falls within the specific
     * congestion zone and subsequently calculate any applicable fines.
     */
    private final Set<Integer> roadPositions;
    /**
     * Stores the name of the congestion zone.
     * Represents a unique identifier for the congestion zone, allowing differentiation between various zones.
     * The value is immutable and cannot be null or empty.
     */
    private final String name;
    /**
     * Multiplier used to calculate the fine in a congestion zone.
     * The fine is determined by multiplying this value with the dice roll.
     */
    private static final int FINE_MULTIPLIER = 10;

    /**
     * Creates a new congestion zone with the specified name.
     *
     * @param zoneName the name of the congestion zone
     * @throws IllegalArgumentException if the name is null or empty
     */
    public CongestionZone(final String zoneName) {
        if (zoneName == null || zoneName.trim().isEmpty()) {
            throw new IllegalArgumentException("Congestion zone name cannot be empty");
        }
        this.name = zoneName;
        this.roadPositions = new HashSet<>();
    }

    /**
     * Adds a road position to the congestion zone.
     *
     * @param position the board position to add
     * @param space the space at that position
     * @throws IllegalArgumentException if the space is not a Road
     */
    public void addPosition(final int position, final Space space) {
        if (!(space instanceof Road)) {
            throw new IllegalArgumentException(
                    "Only road spaces can be added to congestion zones");
        }
        roadPositions.add(position);
    }

    /**
     * Checks if a position is within this congestion zone.
     *
     * @param position the position to check
     * @return true if the position is in the zone, false otherwise
     */
    public boolean contains(final int position) {
        return roadPositions.contains(position);
    }

    /**
     * Calculates the fine for landing in the congestion zone.
     *
     * @param diceRoll the value of the dice roll
     * @return the fine amount (£10 * dice roll)
     */
    public int calculateFine(final int diceRoll) {
        return FINE_MULTIPLIER * diceRoll;
    }

    /**
     * Gets the name of the congestion zone.
     *
     * @return the zone name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the set of positions in this congestion zone.
     *
     * @return an unmodifiable set of positions
     */
    public Set<Integer> getPositions() {
        return new HashSet<>(roadPositions);
    }
}
