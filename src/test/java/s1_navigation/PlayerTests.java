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

    @BeforeEach
    void setUp() {
        player = new Player(TEST_PLAYER_NAME, INITIAL_BALANCE);
    }

    @Test
    @DisplayName("Test player creation with valid parameters")
    void testPlayerCreation() {
        // Assert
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
        // Arrange
        int boardSize = 16;
        int spacesToMove = 5;

        // Act
        boolean passedHome = player.move(spacesToMove, boardSize);

        // Assert
        assertFalse(passedHome, "Player should not have passed Home");
        assertEquals(6, player.getPosition(),
                "Player should be at position 6");
    }

    @Test
    @DisplayName("Test player movement passing Home")
    void testPassingHome() {
        // Arrange
        int boardSize = 16;
        int spacesToMove = 20;  // Moving beyond board size

        // Act
        boolean passedHome = player.move(spacesToMove, boardSize);

        // Assert
        assertTrue(passedHome, "Player should have passed Home");
        assertEquals(5, player.getPosition(),
                "Player should be at position 5 (20 moves on 16-space board)");
    }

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
    @DisplayName("Test getting player position")
    void testGetPosition() {
        // Assert initial position
        assertEquals(1, player.getPosition(),
                "Initial position should be 1 (Home)");

        // Act - move player
        player.move(3, 16);

        // Assert new position
        assertEquals(4, player.getPosition(),
                "Position should be updated after movement");
    }

    @Test
    @DisplayName("Test setting player position")
    void testSetPosition() {
        // Act
        player.setPosition(5);

        // Assert
        assertEquals(5, player.getPosition(),
                "Position should be updated to new value");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -5})
    @DisplayName("Test setting invalid positions")
    void testInvalidPosition(int invalidPosition) {
        // Assert
        assertThrows(IllegalArgumentException.class,
                () -> player.setPosition(invalidPosition),
                "Setting position to " + invalidPosition + " should throw IllegalArgumentException");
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
    @DisplayName("Test movement exactly landing on Home")
    void testLandingOnHome() {
        // Arrange
        int boardSize = 16;
        player.setPosition(13);  // Setting position to 13
        int spacesToMove = 4;    // Moving 4 spaces should land on Home

        // Act
        boolean passedHome = player.move(spacesToMove, boardSize);

        // Assert
        assertTrue(passedHome, "Player should be considered as passing Home when landing on it");
        assertEquals(1, player.getPosition(), "Player should be at Home (position 1)");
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

    @Test
    @DisplayName("Test moving exactly one full circuit")
    void testFullCircuitMovement() {
        // Arrange
        int boardSize = 16;

        // Act
        boolean passedHome = player.move(boardSize, boardSize);

        // Assert
        assertTrue(passedHome, "Player should be considered as passing Home after full circuit");
        assertEquals(1, player.getPosition(),
                "Player should be back at starting position after full circuit");
    }
}