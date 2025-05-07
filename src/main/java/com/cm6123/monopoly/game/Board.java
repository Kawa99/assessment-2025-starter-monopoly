package com.cm6123.monopoly.game;

import com.cm6123.monopoly.game.spaces.Home;
import com.cm6123.monopoly.game.spaces.Road;
import com.cm6123.monopoly.game.spaces.Space;

import java.util.ArrayList;
import java.util.List;

public class Board {
    /**
     * List of spaces on the board.
     */
    private final List<Space> spaces = new ArrayList<>();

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
        // If new position is less than old position, we've passed Home
        // Or if we land exactly on Home (newPosition == 0)
        return newPosition < oldPosition || newPosition == 0;
    }
}
