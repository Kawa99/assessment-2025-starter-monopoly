package com.cm6123.monopoly.game;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlayerMovementTest {

    @Test
    void testBasicMovement() {
        Player player = new Player("TestPlayer", 1000);
        int boardSize = 16;

        // Test case 1: Simple forward movement
        boolean passedGo = player.move(3, boardSize);
        assertEquals(3, player.getPosition(),
                "Moving 3 spaces from start should land on position 3");
        assertFalse(passedGo, "Should not pass GO on simple forward movement");

        // Test case 2: Movement from non-zero position
        passedGo = player.move(4, boardSize);
        assertEquals(7, player.getPosition(),
                "Moving 4 spaces from position 3 should land on position 7");
        assertFalse(passedGo, "Should not pass GO on simple forward movement");
    }

    @Test
    void testWrappingMovement() {
        Player player = new Player("TestPlayer", 1000);
        int boardSize = 16;

        // Test case 3: Movement that wraps around board
        player.setPosition(14);  // Start near end
        boolean passedGo = player.move(4, boardSize);
        assertEquals(2, player.getPosition(),
                "Moving 4 spaces from position 14 should wrap to position 2");
        assertTrue(passedGo, "Should pass GO when wrapping around board");
    }

    @Test
    void testExactLanding() {
        Player player = new Player("TestPlayer", 1000);
        int boardSize = 16;

        // Test case 4: Landing exactly on position 0 (GO)
        player.setPosition(14);
        boolean passedGo = player.move(2, boardSize);
        assertEquals(0, player.getPosition(),
                "Moving 2 spaces from position 14 should land exactly on GO");
        assertTrue(passedGo, "Should count as passing GO when landing on GO");
    }

    @Test
    void testLargeMovement() {
        Player player = new Player("TestPlayer", 1000);
        int boardSize = 16;

        // Test case 5: Movement larger than board size
        boolean passedGo = player.move(18, boardSize);
        assertEquals(2, player.getPosition(),
                "Moving 18 spaces should wrap around to position 2");
        assertTrue(passedGo, "Should pass GO when moving more than board size");
    }

    @Test
    void testConsecutiveMovements() {
        Player player = new Player("TestPlayer", 1000);
        int boardSize = 16;

        // Test case 6: Series of movements
        player.move(9, boardSize);  // Should go to position 9
        assertEquals(9, player.getPosition(), "First move should end at position 9");

        player.move(4, boardSize);  // Should go to position 13
        assertEquals(13, player.getPosition(),
                "Second move should end at position 13");

        player.move(6, boardSize);  // Should wrap to position 3
        assertEquals(3, player.getPosition(),
                "Third move should wrap around to position 3");
    }

    @Test
    void testZeroPositionMovement() {
        Player player = new Player("TestPlayer", 1000);
        int boardSize = 16;

        // Test case 7: Multiple movements starting from position 0
        assertEquals(0, player.getPosition(), "Should start at position 0");

        player.move(3, boardSize);
        assertEquals(3, player.getPosition(),
                "First move from 0 should end at position 3");

        player.setPosition(0);  // Reset to 0
        player.move(7, boardSize);
        assertEquals(7, player.getPosition(),
                "Second move from 0 should end at position 7");
    }
}