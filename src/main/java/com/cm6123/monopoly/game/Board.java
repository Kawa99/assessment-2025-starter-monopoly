package com.cm6123.monopoly.game;

import com.cm6123.monopoly.game.spaces.Space;
import com.cm6123.monopoly.game.spaces.Home;
import com.cm6123.monopoly.game.spaces.Road;
import com.cm6123.monopoly.game.spaces.CongestionZone;
import com.cm6123.monopoly.game.spaces.Court;
import com.cm6123.monopoly.game.spaces.Property;

import java.util.ArrayList;
import java.util.List;

public class Board {
    /**
     * The total number of spaces on the board.
     * Set by getBoardSize() from Application.
     */
    private final int boardSize;

    /**
     * Creates a list to be used as the board further down.
     */
    private final List<Space> spaces;

    /**
     * Creates a new board with the specified number of spaces.
     *
     * @param numberOfSpaces board size from Application.getBoardSize()
     * @throws IllegalArgumentException if the number of spaces is invalid
     */
    public Board(final int numberOfSpaces) {
        validateBoardSize(numberOfSpaces);
        this.boardSize = numberOfSpaces;
        this.spaces = initializeBoard();
    }

    private void validateBoardSize(final int numberOfSpaces) {
        if (numberOfSpaces < GameConstants.MIN_BOARD_SIZE || numberOfSpaces > GameConstants.MAX_BOARD_SIZE) {
            throw new IllegalArgumentException("Board must have between 10 and 50 spaces.");
        }
    }

    private List<Space> initializeBoard() {
        List<Space> newSpaces = new ArrayList<>(boardSize);  // Use boardSize field
        // First space (index 0) is Home
        newSpaces.add(new Home("H"));

        // Rest are roads
        for (int i = 1; i < boardSize; i++) {  // Use boardSize field
            newSpaces.add(new Road("Space " + i));
        }

        // Add congestion zones
        CongestionZone.placeCongestionZones(newSpaces, boardSize);

        // Add courts after congestion zones
        Court.placeCourtSpaces(newSpaces, boardSize);

        // Adds Properties (after other special spaces)
        Property.placeProperties(newSpaces, boardSize);

        return newSpaces;
    }

    /**
     * Gets the total number of spaces on the board.
     *
     * @return the board size
     */
    public int getBoardSize() {
        return boardSize;
    }

    /**
     * Gets a string representation of the board showing all space types.
     * H = Home, R = Road, P = Property, C = Court, Z = Congestion Zone
     *
     * @return string showing space types (e.g., "HRRRPRRCZRPRRPRR")
     */
    public String getBoardLayout() {
        StringBuilder layout = new StringBuilder();

        // Loop through all spaces and append their symbols
        for (Space space : spaces) {
            layout.append(space.getType().getSymbol());
        }

        return layout.toString();
    }

    /**
     * Gets the space at the specified position.
     *
     * @param position the position of the space to get (0-based index)
     * @return the Space at the specified position
     * @throws IndexOutOfBoundsException if the position is invalid
     */
    public Space getSpace(final int position) {
        if (position < 0 || position >= spaces.size()) {
            throw new IllegalArgumentException(
                    "Position " + position + " is out of bounds (board size: " + spaces.size() + ")"
            );
        }
        return spaces.get(position);
    }

    /**
     * Gets the total number of spaces on the board.
     *
     * @return the number of spaces
     */
    public int getNumberOfSpaces() {
        return spaces.size();
    }

    /**
     * Gets the position of the Home space (always 0).
     *
     * @return the position of the Home space
     */
    public int getHomePosition() {
        return 0;
    }

    /**
     * Gets an unmodifiable view of all spaces on the board.
     * This prevents external code from modifying the board's spaces
     * while still allowing read access.
     *
     * @return unmodifiable list of spaces
     */
    public List<Space> getSpaces() {
        return List.copyOf(spaces);  // Returns an unmodifiable copy
    }

    /**
     * Checks if a move would pass or land on Home.
     *
     * @param oldPosition the starting position
     * @param newPosition the ending position
     * @return true if the move passes or lands on Home, false otherwise
     */
    public boolean passesOrLandsOnHome(final int oldPosition, final int newPosition) {
        // 1. New position is less than old position (crossed Home)
        // 2. Landed exactly on Home (position 0) but didn't start there
        // 3. Made a full lap (same position means we went around the board)
        return newPosition < oldPosition
                || (newPosition == 0 && oldPosition != 0)
                || (oldPosition == newPosition && oldPosition != 0);
    }

    /**
     * Gets all property spaces on the board.
     * This is useful for testing property placement and for game logic
     * involving property ownership and rental calculation.
     *
     * @return list of all Property spaces on the board
     */
    public List<Property> getProperties() {
        List<Property> properties = new ArrayList<>();

        for (Space space : spaces) {
            if (space instanceof Property) {
                properties.add((Property) space);
            }
        }

        return properties;
    }

    /**
     * Gets the number of property spaces on the board.
     *
     * @return the count of properties
     */
    public int getPropertyCount() {
        return getProperties().size();
    }

    /**
     * Checks if a space is a property.
     *
     * @param position the position to check (0-based index)
     * @return true if the space at the position is a property, false otherwise
     * @throws IllegalArgumentException if the position is invalid
     */
    public boolean isProperty(final int position) {
        if (position < 0 || position >= spaces.size()) {
            throw new IllegalArgumentException(
                    "Position " + position + " is out of bounds (board size: " + spaces.size() + ")"
            );
        }
        return spaces.get(position) instanceof Property;
    }

    /**
     * Gets the property at the specified position, if it exists.
     *
     * @param position the position to check (0-based index)
     * @return the Property at the specified position
     * @throws IllegalArgumentException if the position is invalid or not a property
     */
    public Property getPropertyAt(final int position) {
        if (!isProperty(position)) {
            throw new IllegalArgumentException("Space at position " + position + " is not a property");
        }
        return (Property) spaces.get(position);
    }
 }
