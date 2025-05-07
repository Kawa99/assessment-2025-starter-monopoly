package com.cm6123.monopoly.game.spaces;

import java.util.HashSet;
import java.util.Set;

/**
 * Represents a congestion zone on the board.
 * A congestion zone is a collection of road spaces where players must pay a fine when landing.
 */
public class CongestionZone {
    /**
     * The board indexes that define which road spaces belong to a congestion zone.
     * Used to identify when a player is in the zone and may be fined.
     */
    private final Set<Integer> roadPositions;
    /**
     * Unique name identifying the congestion zone.
     * Immutable and used to distinguish between zones.
     */
    private final String name;
    /**
     * Multiplier for calculating congestion zone fines based on dice roll.
     */
    private static final int FINE_MULTIPLIER = 10;

    /**
     * Constructs a congestion zone with a given name.
     *
     * @param zoneName unique name for the zone (must not be null or empty)
     * @throws IllegalArgumentException if the name is invalid
     */
    public CongestionZone(final String zoneName) {
        if (zoneName == null || zoneName.trim().isEmpty()) {
            throw new IllegalArgumentException("Congestion zone name cannot be empty");
        }
        this.name = zoneName;
        this.roadPositions = new HashSet<>();
    }

    /**
     * Adds a board position to the congestion zone.
     *
     * @param position index of the space on the board
     * @param space the space at that position (must be a Road)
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
