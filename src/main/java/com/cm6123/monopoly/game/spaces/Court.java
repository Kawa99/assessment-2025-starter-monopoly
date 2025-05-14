package com.cm6123.monopoly.game.spaces;

import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.GameConstants;
import com.cm6123.monopoly.game.Player;
import com.cm6123.monopoly.game.spaces.types.SpaceType;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Court space where players must do Jury Service.
 */
public class Court extends Space {
    /**
     * Amount paid to players for Jury Service.
     */
    private static final int JURY_SERVICE_COMPENSATION = 100;

    /**
     * Board size threshold for placing two courts instead of one.
     */
    private static final int TWO_COURTS_THRESHOLD = 25;

    /**
     * Minimum position value for court placement to avoid Home space.
     */
    private static final int MIN_COURT_POSITION = 1;

    /**
     * Minimum safe distance from Home for small boards.
     */
    private static final int MIN_SAFE_DISTANCE = 2;

    /**
     * Very small board threshold for spacing calculation.
     */
    private static final int VERY_SMALL_BOARD_THRESHOLD = 13;

    /**
     * Minimum spacing for very small boards.
     */
    private static final int VERY_SMALL_BOARD_SPACING = 2;

    /**
     * Minimum spacing for small boards.
     */
    private static final int SMALL_BOARD_SPACING = 3;

    /**
     * Minimum spacing for large boards.
     */
    private static final int LARGE_BOARD_SPACING = 5;

    /**
     * Denominator for first court position fraction (1/3 of board size).
     */
    private static final int FIRST_COURT_POSITION_DENOMINATOR = 3;

    /**
     * Numerator for second court position fraction (2/3 of board size).
     */
    private static final int SECOND_COURT_POSITION_NUMERATOR = 2;

    /**
     * Value indicating court placement failed.
     */
    private static final int PLACEMENT_FAILED = -1;

    /**
     * Creates a new Court space.
     *
     * @param name the name of the space
     */
    public Court(final String name) {
        super(name, SpaceType.COURT);
    }

    /**
     * When a player lands on a Court space, they:
     * 1. Receive £100 compensation
     * 2. Must miss their next two turns
     *
     * @param player the player who landed on the space
     * @param game the current game instance
     * @param diceRoll not used for Court spaces
     */
    @Override
    public void landOn(final Player player, final Game game, final int diceRoll) {
        // Pays the 100 GBP compensation
        player.setBalance(player.getBalance() + JURY_SERVICE_COMPENSATION);

        // Set the player's jury service status
        game.startJuryService(player);
    }

    /**
     * Places court spaces on the board.
     *
     * @param spaces the list of board spaces
     * @param boardSize the total size of the board
     */
    public static void placeCourtSpaces(final List<Space> spaces, final int boardSize) {
        // Get the positions of all the special spaces
        List<Integer> specialPositions = new ArrayList<>();
        specialPositions.add(0); // Home is always at 0

        for (int i = 0; i < spaces.size(); i++) {
            if (spaces.get(i).getType() != SpaceType.ROAD) {
                specialPositions.add(i);
            }
        }

        // Calculates the minimum spacing based on the board size
        int minSpacing = calculateMinSpacing(boardSize);

        // For boards < 25 spaces, it places one court at around middle of the board
        if (boardSize < TWO_COURTS_THRESHOLD) {
            // Targets the middle position for small boards
            int targetPosition = Math.max(MIN_SAFE_DISTANCE, boardSize / GameConstants.HALF_OF_NUMERATOR);
            placeSingleCourt(targetPosition, minSpacing, specialPositions, spaces);
        } else { // For boards >= 25 spaces, it places two courts at 1/3 and 2/3 of the board
            int firstTargetPosition = boardSize / FIRST_COURT_POSITION_DENOMINATOR;
            int secondTargetPosition = (SECOND_COURT_POSITION_NUMERATOR * boardSize) / FIRST_COURT_POSITION_DENOMINATOR;

            // Places the first court space
            int firstCourtPos = placeSingleCourt(firstTargetPosition, minSpacing, specialPositions, spaces);
            if (firstCourtPos != PLACEMENT_FAILED) {
                specialPositions.add(firstCourtPos);
            }

            // Places the second court space
            placeSingleCourt(secondTargetPosition, minSpacing, specialPositions, spaces);
        }
    }

    /**
     * Determines the minimum required spacing between courts based on the size of the board.
     *
     * @param boardSize the total size of the board
     * @return the minimum spacing to maintain between courts and special positions
     */
    private static int calculateMinSpacing(final int boardSize) {
        if (boardSize <= VERY_SMALL_BOARD_THRESHOLD) {
            return VERY_SMALL_BOARD_SPACING; // Minimum spacing for very small boards
        } else if (boardSize < TWO_COURTS_THRESHOLD) {
            return SMALL_BOARD_SPACING; // Medium spacing for small boards
        } else {
            return LARGE_BOARD_SPACING; // Larger spacing for big boards
        }
    }

    /**
     * this method places a court near a target position while respecting
     * spacing rules and avoiding special positions.
     *
     * @param targetPosition     the desired position for the court
     * @param minSpacing         the minimum spacing required from special positions
     * @param specialPositions   the list of positions that must be avoided or spaced away from
     * @param spaces             the list of available spaces on the board
     * @return the index where the court was placed, or -1 if placement failed
     */
    private static int placeSingleCourt(final int targetPosition, final int minSpacing,
                                        final List<Integer> specialPositions, final List<Space> spaces) {

        for (int offset = 0; offset < spaces.size(); offset++) {

            int forwardPos = Math.min(targetPosition + offset, spaces.size() - 1);
            if (isValidCourtPosition(forwardPos, minSpacing, specialPositions, spaces)) {
                spaces.set(forwardPos, new Court("Court " + forwardPos));
                return forwardPos;
            }

            int backwardPos = Math.max(targetPosition - offset, 1);
            if (backwardPos != forwardPos
                    && isValidCourtPosition(backwardPos, minSpacing, specialPositions, spaces)) {
                spaces.set(backwardPos, new Court("Court " + backwardPos));
                return backwardPos;
            }
        }
        return PLACEMENT_FAILED;
    }

    /**
     * Validates whether a given position is suitable for placing a court.
     *
     * @param position           the position to evaluate
     * @param minSpacing         the required spacing from special positions
     * @param specialPositions   the list of special positions to avoid
     * @param spaces             the list of spaces representing the board
     * @return true if the position is valid for court placement, false otherwise
     */
    private static boolean isValidCourtPosition(final int position, final int minSpacing,
                                                final List<Integer> specialPositions,
                                                final List<Space> spaces) {
        // Checks the basic bounds
        if (position <= 0 || position >= spaces.size()) {
            return false;
        }

        // Checks if the position is a road space
        if (spaces.get(position).getType() != SpaceType.ROAD) {
            return false;
        }

        // Checks the minimum distance from all special spaces
        for (int specialPos : specialPositions) {
            if (Math.abs(position - specialPos) < minSpacing) {
                return false;
            }
        }

        return true;
    }
}
