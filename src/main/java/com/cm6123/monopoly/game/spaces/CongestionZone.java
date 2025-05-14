package com.cm6123.monopoly.game.spaces;

import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.GameConstants;
import com.cm6123.monopoly.game.Player;
import com.cm6123.monopoly.game.spaces.types.SpaceType;
import java.util.List;


/**
 * Represents a congestion zone on the board where players pay a fine
 * based on their dice roll when landing on it.
 * Also includes logic to dynamically place congestion zones on the board.
 */
public class CongestionZone extends Space {
    /**
     * Multiplier for congestion charge calculation.
     */
    private static final int CHARGE_MULTIPLIER = 10;

    /**
     * Minimum number of spaces between zones.
     */
    private static final int MIN_SPACE_BETWEEN_ZONES = 5;

    /**
     * Base number of spaces per zone.
     */
    private static final int BASE_SPACES_PER_ZONE = 25;

    /**
     * First available position after Home.
     */
    public static final int FIRST_AVAILABLE_POSITION = 1;

    /**
     * Maximum number of consecutive spaces for congestion zones.
     */
    public static final int MAX_CONGESTION_ZONE_LENGTH = 3;

    /**
     * Minimum number of consecutive spaces for congestion zones.
     */
    public static final int MIN_CONGESTION_ZONE_LENGTH = 2;

    /**
     * Scaling factor for zone spacing calculation.
     */
    private static final double ZONE_SPACING_FACTOR = 3.0;

    /**
     * Zone distribution adjustment factor.
     */
    private static final int ZONE_DISTRIBUTION_ADJUSTMENT = 1;

    /**
     * Creates a new Congestion Zone space.
     *
     * @param name the name of the space
     */
    public CongestionZone(final String name) {
        super(name, SpaceType.CONGESTION_ZONE);
    }

    /**
     * Applies a congestion fine when a player lands on this space.
     * The fine is calculated as diceRoll × CHARGE_MULTIPLIER.
     *
     * @param player the player who landed on the space
     * @param game the current game instance
     * @param diceRoll the total value of the dice roll
     */
    @Override
    public void landOn(final Player player, final Game game, final int diceRoll) {
        int fine = diceRoll * CHARGE_MULTIPLIER;
        player.setBalance(player.getBalance() - fine);

        // Notify about the fine
        System.out.printf(
                "%s landed on a Congestion Zone and paid £%d (£1%d × %d)%n",
                player.getName(), fine, CHARGE_MULTIPLIER, diceRoll);

        // Check for bankruptcy after payment
        game.handleBankruptcy(player);
    }

    /**
     * Calculates and stores congestion zone placement details
     * based on the board size.
     */
    public static class ZoneConfig {
        /**
         * Total number of congestion zones to be placed on the board.
         */
        private final int numberOfZones;

        /**
         * Number of consecutive spaces that make up each congestion zone.
         */
        private final int spacesPerZone;

        /**
         * Starting board positions for each congestion zone.
         */
        private final int[] zoneStartPositions;


        /**
         * Creates zone configuration based on board size.
         *
         * @param boardSize total number of spaces on board
         */
        private ZoneConfig(final int boardSize) {
            this.numberOfZones = calculateNumberOfZones(boardSize);
            this.spacesPerZone = calculateSpacesPerZone(boardSize);
            this.zoneStartPositions = calculateZonePositions(boardSize);
        }

        private int calculateNumberOfZones(final int boardSize) {
            return Math.max(ZONE_DISTRIBUTION_ADJUSTMENT,
                    (int) Math.floor(boardSize / BASE_SPACES_PER_ZONE));
        }

        private int calculateSpacesPerZone(final int boardSize) {
            return Math.min(MAX_CONGESTION_ZONE_LENGTH,
                    Math.max(MIN_CONGESTION_ZONE_LENGTH,
                            (int) Math.floor((boardSize - ZONE_DISTRIBUTION_ADJUSTMENT)
                                    / (numberOfZones * ZONE_SPACING_FACTOR))));
        }

        private int[] calculateZonePositions(final int boardSize) {
            int[] positions = new int[numberOfZones];
            int availableSpace = boardSize - GameConstants.POSITION_INDEX_DIFFERENCE; // Exclude Home

            int spacing = Math.max(MIN_SPACE_BETWEEN_ZONES,
                    (availableSpace - (numberOfZones * spacesPerZone))
                            / (numberOfZones + ZONE_DISTRIBUTION_ADJUSTMENT));

            for (int i = 0; i < numberOfZones; i++) {
                positions[i] = FIRST_AVAILABLE_POSITION + spacing + i * (spacing + spacesPerZone);
            }

            return positions;
        }

        /**
         * Returns the total number of congestion zones.
         *
         * @return number of zones
         */
        public int getNumberOfZones() {
            return numberOfZones;
        }

        /**
         * Returns how many spaces each congestion zone covers.
         *
         * @return number of spaces per zone
         */
        public int getSpacesPerZone() {
            return spacesPerZone;
        }

        /**
         * Returns the starting positions of all congestion zones.
         *
         * @return array of starting indexes
         */
        public int[] getZoneStartPositions() {
            return zoneStartPositions.clone();
        }

    }

    /**
     * Places congestion zones on the board.
     *
     * @param spaces the list of board spaces
     * @param boardSize the total size of the board
     */
    public static void placeCongestionZones(final List<Space> spaces, final int boardSize) {
        ZoneConfig config = new ZoneConfig(boardSize);

        int[] zoneStarts = config.getZoneStartPositions();
        int spacesPerZone = config.getSpacesPerZone();

        // Replace road spaces with congestion zones at calculated positions
        for (int zoneStart : zoneStarts) {
            for (int offset = 0; offset < spacesPerZone; offset++) {
                int position = zoneStart + offset;
                if (position < boardSize) {
                    spaces.set(position,
                            new CongestionZone("Congestion Zone " + position));
                }
            }
        }
    }

}
