package com.cm6123.monopoly.game;

import com.cm6123.monopoly.game.spaces.Court;
import com.cm6123.monopoly.game.spaces.CongestionZone;
import com.cm6123.monopoly.game.spaces.Home;
import com.cm6123.monopoly.game.spaces.Road;
import com.cm6123.monopoly.game.spaces.Space;
import com.cm6123.monopoly.game.spaces.Property;

// TODO: Why is the CongestionZone code here and not in its own class?

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Board {
    /**
     * List of spaces on the board.
     */
    private final List<Space> spaces = new ArrayList<>();
    /**
     * Set of congestion zones on the board.
     * Each zone defines road spaces where players pay a fine when landing.
     */
    private final Set<CongestionZone> congestionZones = new HashSet<>();

    /**
     * Creates a new board with the specified number of spaces.
     *
     * @param numberOfSpaces the total number of spaces on the board (must be between 10 and 50)
     * @throws IllegalArgumentException if the number of spaces is invalid
     */
    public Board(final int numberOfSpaces) {
        if (numberOfSpaces < 10 || numberOfSpaces > 50) {
            throw new IllegalArgumentException("Board must have between 10 and 50 spaces.");
        }
        createBoard(numberOfSpaces);
    }

    /**
     * Creates a new congestion zone and adds it to the board.
     *
     * @param name the name of the congestion zone
     * @param positions the positions to include in the zone
     * @throws IllegalArgumentException if any position is invalid or not a Road
     * @return the created congestion zone
     */
    // TODO: the entire logic is off, the congestion zone should be represented as letters in the board list
    public CongestionZone createCongestionZone(final String name, final Set<Integer> positions) {
        if (positions == null || positions.isEmpty()) {
            throw new IllegalArgumentException("Congestion zone must contain at least one position");
        }

        CongestionZone zone = new CongestionZone(name);

        for (Integer pos : positions) {
            if (pos < 0 || pos >= spaces.size()) {
                throw new IllegalArgumentException("Invalid position: " + pos);
            }
            if (!(spaces.get(pos) instanceof Road)) {
                throw new IllegalArgumentException(
                        "Position " + pos + " is not a road space");
            }
            zone.addPosition(pos, spaces.get(pos));
        }

        congestionZones.add(zone);
        return zone;
    }

    /**
     * Gets the congestion zone containing a position, if any.
     *
     * @param position the position to check
     * @return the congestion zone containing the position, or null if none
     */
    public CongestionZone getCongestionZone(final int position) {
        for (CongestionZone zone : congestionZones) {
            if (zone.contains(position)) {
                return zone;
            }
        }
        return null;
    }

    /**
     * Checks if a move passed through any congestion zones without landing in them.
     *
     * @param oldPosition the starting position
     * @param newPosition the ending position
     * @return true if passed through (but didn't land in) a congestion zone
     */
    public boolean passedThroughCongestionZone(final int oldPosition, final int newPosition) {
        int current = oldPosition;
        while (current != newPosition) {
            current = (current + 1) % spaces.size();
            if (current != newPosition && getCongestionZone(current) != null) {
                return true;
            }
        }
        return false;
    }

    /**
     * Initializes the board with spaces.
     *
     * @param numberOfSpaces the total number of spaces to create
     */
    private void createBoard(final int numberOfSpaces) {
        // First space is always Home
        spaces.add(new Home("Home"));

        // Rest are roads in Stage 1
        for (int i = 1; i < numberOfSpaces; i++) {
            spaces.add(new Road("Road " + (i + 1)));
        }
    }

    /**
     * Gets the space at the specified position.
     *
     * @param position the position of the space to get
     * @return the Space at the specified position
     * @throws IndexOutOfBoundsException if the position is invalid
     */
    public Space getSpace(final int position) {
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
     * Creates a Court space at the specified position.
     *
     * @param position the position on the board
     * @param name the name of the court
     * @throws IllegalArgumentException if position is invalid
     */
    public void createCourt(final int position, final String name) {
        if (position < 0 || position >= spaces.size()) {
            throw new IllegalArgumentException("Invalid position: " + position);
        }
        if (position == 0) {
            throw new IllegalArgumentException("Cannot create Court at Home position");
        }
        spaces.set(position, new Court(name));
    }

    /**
     * Creates a property space at the specified position.
     *
     * @param position the position on the board
     * @param name the name of the property
     * @param price the purchase price
     * @param rent the rental value
     * @throws IllegalArgumentException if position is invalid or space is Home
     */
    public void createProperty(final int position, final String name,
                               final int price, final int rent) {
        if (position < 0 || position >= spaces.size()) {
            throw new IllegalArgumentException("Invalid position: " + position);
        }
        if (position == 0) {
            throw new IllegalArgumentException("Cannot create property at Home position");
        }
        spaces.set(position, new Property(name, price, rent));
    }

    /**
     * Gets all property spaces on the board.
     *
     * @return list of property spaces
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
}
