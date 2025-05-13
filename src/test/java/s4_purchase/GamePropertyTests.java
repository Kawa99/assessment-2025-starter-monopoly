package com.cm6123.monopoly.game;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.cm6123.monopoly.game.spaces.Property;

class GamePropertyTests {

    @Test
    void testBoardProperties() {
        Board board = new Board(16);
        Game game = new Game(board, 10);

        // Verify the board used by the game has properties
        assertTrue(board.getPropertyCount() > 0, "Game board should have properties");
    }

    @Test
    void testBoardLayout() {
        Board board = new Board(16);

        // Get the board layout
        String layout = board.getBoardLayout();
        System.out.println("Board layout: " + layout);

        // Verify layout has properties
        assertTrue(layout.contains("P"), "Board layout should include property symbols");

        // Verify layout is consistent with property count
        int pCount = 0;
        for (char c : layout.toCharArray()) {
            if (c == 'P') {
                pCount++;
            }
        }
        assertEquals(board.getPropertyCount(), pCount);
    }
}