package com.cm6123.monopoly.game;

import com.cm6123.monopoly.game.spaces.Home;
import com.cm6123.monopoly.game.spaces.Property;
import com.cm6123.monopoly.game.spaces.Road;
import com.cm6123.monopoly.game.spaces.Space;
import com.cm6123.monopoly.game.spaces.types.SpaceType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for Board implementation.
 */
class BoardTests {

    private static final int VALID_BOARD_SIZE = 16;
    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board(VALID_BOARD_SIZE);
    }

    @Test
    @DisplayName("Test board creation with valid size")
    void testBoardCreation() {
        // Assert
        assertNotNull(board, "Board should be created successfully");
        assertEquals(VALID_BOARD_SIZE, board.getBoardSize(),
                "Board size should match the specified size");
        assertNotNull(board.getSpace(0),
                "Board should have spaces initialized");
    }

    @Test
    @DisplayName("Test board size matches specified size")
    void testBoardSize() {
        // Arrange
        int[] validSizes = {10, 25, 50};

        // Act & Assert
        for (int size : validSizes) {
            Board testBoard = new Board(size);
            assertEquals(size, testBoard.getBoardSize(),
                    "Board size should match specified size: " + size);
            assertEquals(size, testBoard.getNumberOfSpaces(),
                    "Number of spaces should match board size");
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {9, 51, 0, -1})
    @DisplayName("Test board creation with invalid sizes")
    void testInvalidBoardSize(int invalidSize) {
        // Assert
        assertThrows(IllegalArgumentException.class,
                () -> new Board(invalidSize),
                "Creating board with invalid size " + invalidSize +
                        " should throw IllegalArgumentException");
    }

    @Test
    @DisplayName("Test getting spaces from the board")
    void testGetSpace() {
        // Assert Home space
        Space homeSpace = board.getSpace(0);
        assertTrue(homeSpace instanceof Home,
                "First space should be Home");
        assertEquals("H", homeSpace.getName(),
                "Home space should have correct name");

        // Assert second space can be either Road or Property
        Space secondSpace = board.getSpace(1);
        assertTrue(secondSpace instanceof Road || secondSpace instanceof Property,
                "Second space should be Road or Property");

        // Test invalid index
        assertThrows(IllegalArgumentException.class,
                () -> board.getSpace(VALID_BOARD_SIZE),
                "Getting space beyond board size should throw exception");
    }

    @Test
    @DisplayName("Test home position is always 0")
    void testHomePosition() {
        // Assert
        assertEquals(0, board.getHomePosition(),
                "Home position should always be 0");
        assertTrue(board.getSpace(0) instanceof Home,
                "Space at home position should be Home type");
    }

    @Test
    @DisplayName("Test detection of passing or landing on Home")
    void testPassesOrLandsOnHome() {
        // Test passing Home
        assertTrue(board.passesOrLandsOnHome(14, 2),
                "Should detect passing Home when crossing board end");

        // Test landing on Home
        assertTrue(board.passesOrLandsOnHome(14, 0),
                "Should detect landing on Home");

        // Test not passing Home
        assertFalse(board.passesOrLandsOnHome(2, 5),
                "Should not detect passing Home during normal movement");

        // Test full circuit
        assertTrue(board.passesOrLandsOnHome(5, 5),
                "Should detect passing Home on full circuit");
    }

    @Test
    @DisplayName("Test board layout string representation")
    void testBoardLayout() {
        // Act
        String layout = board.getBoardLayout();

        // Assert
        assertNotNull(layout, "Board layout should not be null");
        assertEquals(VALID_BOARD_SIZE, layout.length(),
                "Layout length should match board size");
        assertTrue(layout.startsWith("H"),
                "Layout should start with Home space");
        assertTrue(layout.matches("H[RPZC]+"),
                "Layout should contain only valid space types (H, R, P, Z, C)");
    }

    @Test
    @DisplayName("Test space types are correctly assigned")
    void testSpaceTypes() {
        // Test Home space
        assertEquals(SpaceType.HOME, board.getSpace(0).getType(),
                "First space should be HOME type");

        // Test space types match the board layout pattern
        String layout = board.getBoardLayout();
        for (int i = 0; i < board.getBoardSize(); i++) {
            SpaceType expectedType = switch (layout.charAt(i)) {
                case 'H' -> SpaceType.HOME;
                case 'R' -> SpaceType.ROAD;
                case 'Z' -> SpaceType.CONGESTION_ZONE;
                case 'C' -> SpaceType.COURT;
                case 'P' -> SpaceType.PROPERTY;
                default -> throw new IllegalStateException("Unexpected space type: " + layout.charAt(i));
            };
            assertEquals(expectedType, board.getSpace(i).getType(),
                    "Space at position " + i + " should match layout type");
        }
    }

    @Test
    @DisplayName("Test board with minimum valid size")
    void testMinimumBoardSize() {
        // Arrange
        Board minBoard = new Board(10);

        // Assert
        assertEquals(10, minBoard.getBoardSize(),
                "Minimum board size should be 10");
        assertTrue(minBoard.getSpace(0) instanceof Home,
                "First space should be Home even on minimum board");
    }

    @Test
    @DisplayName("Test board with maximum valid size")
    void testMaximumBoardSize() {
        // Arrange
        Board maxBoard = new Board(50);

        // Assert
        assertEquals(50, maxBoard.getBoardSize(),
                "Maximum board size should be 50");
        assertTrue(maxBoard.getSpace(49) instanceof Road,
                "Last space should be Road on maximum board");
    }

    @Test
    @DisplayName("Test complex Home passing scenarios")
    void testComplexHomePassingScenarios() {
        // Test multiple rounds
        assertTrue(board.passesOrLandsOnHome(5, 5),
                "Should detect passing Home on exact circuit");

        assertTrue(board.passesOrLandsOnHome(15, 2),
                "Should detect passing Home when crossing boundary");

        assertFalse(board.passesOrLandsOnHome(0, 0),
                "Should not detect passing Home when starting and staying on Home");

        assertTrue(board.passesOrLandsOnHome(14, 0),
                "Should detect passing Home when landing on it from another position");
    }
}