package com.cm6123.monopoly.game.spaces.types;

/**
 * Represents the different types of spaces that can exist on the board.
 */
public enum SpaceType {
    /**
     * Starting space where all players begin (always at index 0).
     */
    HOME('H'),

    /**
     * Basic space with no special actions (default type for most spaces).
     */
    ROAD('R'),

    /**
     * Space to represent Congestion Zones (placed with specific rules).
     */
    CONGESTION_ZONE('Z'),

    /**
     * Space representing a Court where players must do Jury Service.
     */
    COURT('C'),

    /**
     * Property space that can be purchased and owned by players.
     */
    PROPERTY('P');

    /**
     * Symbol used to represent this space type in the board visualization.
     */
    private final char symbol;

    /**
     * Creates a space type with its visualization symbol.
     *
     * @param aSymbol single character used to represent this space type
     */
    SpaceType(final char aSymbol) {
        symbol = aSymbol;
    }

    /**
     * Gets the symbol that represents this space type.
     *
     * @return single character symbol for board visualization
     */
    public char getSymbol() {
        return symbol;
    }
}
