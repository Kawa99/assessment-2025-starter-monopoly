package com.cm6123.monopoly.game;

/**
 * Utility class containing game-wide constants used throughout the Monopoly implementation.
 * These constants define the rules and limitations of the game.
 */
public final class GameConstants {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private GameConstants() {
        // Utility class should not be instantiated
    }

    /**
     * The minimum allowed board size.
     */
    public static final int MIN_BOARD_SIZE = 10;

    /**
     * The maximum allowed board size.
     */
    public static final int MAX_BOARD_SIZE = 50;

    /**
     * The minimum number of players required to play the game.
     */
    public static final int MIN_PLAYERS = 2;

    /**
     * The maximum number of players allowed in the game.
     */
    public static final int MAX_PLAYERS = 10;

    /**
     * The maximum allowed purchase price for any property.
     */
    public static final int MAX_PROPERTY_PRICE = 500;

    /**
     * The number of faces of a die.
     */
    public static final int DICE_FACES = 6;

    /**
     * The board is index based in the background, however,
     * the players see the board as 1 based in the console,
     * meaning that Home is at position 1 but at index 0.
     */
    public static final int POSITION_INDEX_DIFFERENCE = 1;

    /**
     * Proportion of property places to be placed in comparision
     * to Road spaces.
     */
    public static final int HALF_OF_NUMERATOR = 2;
}
