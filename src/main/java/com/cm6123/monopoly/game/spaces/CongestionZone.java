package com.cm6123.monopoly.game.spaces;

import com.cm6123.monopoly.game.Game;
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
                "%s landed on a Congestion Zone and paid £%d (£10 × %d)%n",
                player.getName(), fine, diceRoll);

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
            return Math.max(1, (int) Math.floor(boardSize / BASE_SPACES_PER_ZONE));
        }

        private int calculateSpacesPerZone(final int boardSize) {
            return Math.min(3, Math.max(2,
                    (int) Math.floor((boardSize - 1) / (numberOfZones * 3.0))));
        }

        private int[] calculateZonePositions(final int boardSize) {
            int[] positions = new int[numberOfZones];
            int availableSpace = boardSize - 1; // Exclude Home

            int spacing = Math.max(MIN_SPACE_BETWEEN_ZONES,
                    (availableSpace - (numberOfZones * spacesPerZone)) / (numberOfZones + 1));

            for (int i = 0; i < numberOfZones; i++) {
                positions[i] = 1 + spacing + i * (spacing + spacesPerZone);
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
