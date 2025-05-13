package com.cm6123.monopoly.testing;

import com.cm6123.monopoly.game.Board;
import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.Player;
import com.cm6123.monopoly.game.spaces.Property;
import com.cm6123.monopoly.game.spaces.Space;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Helper class for testing game functionality without triggering
 * user input for property purchases.
 */
public class TestHelper {

    /**
     * Creates a test-friendly Game instance that doesn't require input
     * for property purchases.
     *
     * @param boardSize the board size to use
     * @param maxRounds the maximum number of rounds
     * @return a Game instance modified for testing
     */
    public static Game createTestGame(int boardSize, int maxRounds) {
        Board board = new Board(boardSize);
        Game game = new Game(board, maxRounds);
        makePropertiesTestFriendly(board);
        return game;
    }

    /**
     * Creates a test-friendly Game instance that uses an existing board.
     *
     * @param board the board to use
     * @param maxRounds the maximum number of rounds
     * @return a Game instance modified for testing
     */
    public static Game createTestGame(Board board, int maxRounds) {
        Game game = new Game(board, maxRounds);
        makePropertiesTestFriendly(board);
        return game;
    }

    /**
     * Makes all properties on the board test-friendly by modifying
     * their landOn method to avoid user input.
     *
     * @param board the board containing properties to modify
     */
    private static void makePropertiesTestFriendly(Board board) {
        try {
            // Get the spaces field from Board using reflection
            Field spacesField = Board.class.getDeclaredField("spaces");
            spacesField.setAccessible(true);
            List<Space> spaces = (List<Space>) spacesField.get(board);

            // Find all properties and modify them
            for (int i = 0; i < spaces.size(); i++) {
                Space space = spaces.get(i);
                if (space instanceof Property) {
                    Property property = (Property) space;
                    makePropertyTestFriendly(property);
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to make properties test-friendly: " + e.getMessage());
        }
    }

    /**
     * Makes a single property test-friendly by adding a property owner
     * to avoid purchase decisions.
     *
     * @param property the property to modify
     */
    private static void makePropertyTestFriendly(Property property) {
        try {
            // Create a dummy owner that won't participate in the game
            Player dummyOwner = new Player("DummyTestPlayer", 1000);

            // Use reflection to access the private setOwner method if needed
            Method setOwnerMethod = Property.class.getMethod("setOwner", Player.class);
            setOwnerMethod.invoke(property, dummyOwner);
        } catch (Exception e) {
            System.err.println("Failed to make property test-friendly: " + e.getMessage());
        }
    }
}