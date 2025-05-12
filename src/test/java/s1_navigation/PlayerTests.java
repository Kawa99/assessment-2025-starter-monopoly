package com.cm6123.monopoly.game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for Player implementation.
 */
class PlayerTests {

    private static final String TEST_PLAYER_NAME = "TestPlayer";
    private static final int INITIAL_BALANCE = 1000;
    private static final int WAGE_AMOUNT = 200;
    private Player player;

    @Test
    @DisplayName("Test wage collection when passing Home")
    void testWageCollection() {
        // Arrange
        int initialBalance = player.getBalance();

        // Act
        player.passGo();

        // Assert
        assertEquals(initialBalance + WAGE_AMOUNT, player.getBalance(),
                "Player should receive wage after passing Home");
    }

    @Test
    @DisplayName("Test initial balance is set correctly")
    void testInitialBalance() {
        // Arrange
        int customBalance = 2000;
        Player wealthyPlayer = new Player("WealthyPlayer", customBalance);

        // Assert
        assertEquals(customBalance, wealthyPlayer.getBalance(),
                "Initial balance should match the provided amount");
    }

    @Test
    @DisplayName("Test setting balance")
    void testSetBalance() {
        // Arrange
        int newBalance = 500;

        // Act
        player.setBalance(newBalance);

        // Assert
        assertEquals(newBalance, player.getBalance(),
                "Balance should be updated to new value");
    }

    @BeforeEach
    void setUp() {
        player = new Player(TEST_PLAYER_NAME, INITIAL_BALANCE);
    }

    @Test
    @DisplayName("Test player creation with valid parameters")
    void testPlayerCreation() {
        assertNotNull(player, "Player should be created successfully");
        assertEquals(TEST_PLAYER_NAME, player.getName(),
                "Player name should match the provided name");
        assertEquals(INITIAL_BALANCE, player.getBalance(),
                "Initial balance should match the provided amount");
        assertEquals(1, player.getPosition(),
                "Initial position should be 1 (Home)");
    }

    @Test
    @DisplayName("Test player movement within board bounds")
    void testPlayerMovement() {
        int boardSize = 16;
        int spacesToMove = 5;

        boolean passedHome = player.move(spacesToMove, boardSize);

        assertFalse(passedHome, "Player should not have passed Home");
        assertEquals(6, player.getPosition(),
                "Player should be at position 6");
    }

    @Test
    @DisplayName("Test player movement passing Home")
    void testPassingHome() {
        int boardSize = 16;
        int spacesToMove = 20;

        boolean passedHome = player.move(spacesToMove, boardSize);

        assertTrue(passedHome, "Player should have passed Home");
        assertEquals(5, player.getPosition(),
                "Player should be at position 5 (20 moves on 16-space board)");
    }

    @Test
    @DisplayName("Test getting player position")
    void testGetPosition() {
        assertEquals(1, player.getPosition(),
                "Initial position should be 1 (Home)");

        player.move(3, 16);

        assertEquals(4, player.getPosition(),
                "Position should be updated after movement");
    }

    @Test
    @DisplayName("Test setting player position")
    void testSetPosition() {
        player.setPosition(5);
        assertEquals(5, player.getPosition(),
                "Position should be updated to new value");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -5})
    @DisplayName("Test setting invalid positions")
    void testInvalidPosition(int invalidPosition) {
        assertThrows(IllegalArgumentException.class,
                () -> player.setPosition(invalidPosition),
                "Setting position to " + invalidPosition + " should throw IllegalArgumentException");
    }

    @Test
    @DisplayName("Test movement exactly landing on Home")
    void testLandingOnHome() {
        int boardSize = 16;
        player.setPosition(13);
        int spacesToMove = 4;    // Moving 4 spaces should land on Home

        boolean passedHome = player.move(spacesToMove, boardSize);

        assertTrue(passedHome, "Player should be considered as passing Home when landing on it");
        assertEquals(1, player.getPosition(), "Player should be at Home (position 1)");
    }

    @Test
    @DisplayName("Test moving exactly one full circuit")
    void testFullCircuitMovement() {
        int boardSize = 16;

        boolean passedHome = player.move(boardSize, boardSize);

        assertTrue(passedHome, "Player should be considered as passing Home after full circuit");
        assertEquals(1, player.getPosition(),
                "Player should be back at starting position after full circuit");
    }

    @Test
    @DisplayName("Test multiple consecutive moves")
    void testMultipleConsecutiveMoves() {
        int boardSize = 16;

        // First move
        player.move(5, boardSize);
        assertEquals(6, player.getPosition(), "First move should land on position 6");

        // Second move
        player.move(7, boardSize);
        assertEquals(13, player.getPosition(), "Second move should land on position 13");

        // Third move crossing Home
        boolean passedHome = player.move(6, boardSize);
        assertTrue(passedHome, "Should pass Home on third move");
        assertEquals(3, player.getPosition(), "Third move should land on position 3");
    }
}