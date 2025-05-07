package com.cm6123.monopoly.game;

import com.cm6123.monopoly.game.spaces.Home;
import com.cm6123.monopoly.game.spaces.Road;
import com.cm6123.monopoly.game.spaces.Space;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {

    @Test
    void testMinimumBoardSize() {
        Board board = new Board(10);
        assertEquals(10, board.getNumberOfSpaces());
    }

    @Test
    void testMaximumBoardSize() {
        Board board = new Board(50);
        assertEquals(50, board.getNumberOfSpaces());
    }

    @Test
    void testInvalidSmallBoardSize() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                () -> new Board(9));
        assertTrue(exception.getMessage().contains("between 10 and 50"));
    }

    @Test
    void testInvalidLargeBoardSize() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                () -> new Board(51));
        assertTrue(exception.getMessage().contains("between 10 and 50"));
    }

    @ParameterizedTest
    @ValueSource(ints = {10, 20, 30, 40, 50})
    void testValidBoardSizes(int size) {
        Board board = new Board(size);
        assertEquals(size, board.getNumberOfSpaces());
        assertTrue(board.getSpace(0) instanceof Home);
        for (int i = 1; i < size; i++) {
            assertTrue(board.getSpace(i) instanceof Road);
        }
    }

    @Test
    void testHomeSpaceIsFirstSpace() {
        Board board = new Board(10);
        Space firstSpace = board.getSpace(0);
        assertTrue(firstSpace instanceof Home);
        assertEquals("Home", firstSpace.getName());
    }

    @Test
    void testRoadSpacesNaming() {
        Board board = new Board(10);
        for (int i = 1; i < board.getNumberOfSpaces(); i++) {
            Space space = board.getSpace(i);
            assertTrue(space instanceof Road);
            assertEquals("Road " + (i + 1), space.getName());
        }
    }

    @Test
    void testPassesOrLandsOnHome() {
        Board board = new Board(10);
        // Test passing Home
        assertTrue(board.passesOrLandsOnHome(8, 2));
        // Test landing on Home
        assertTrue(board.passesOrLandsOnHome(8, 0));
        // Test not passing Home
        assertFalse(board.passesOrLandsOnHome(2, 5));
    }

    @Test
    void testGetHomePosition() {
        Board board = new Board(10);
        assertEquals(0, board.getHomePosition());
    }

    @Test
    void testBoardWraparound() {
        Board board = new Board(10);
        Player player = new Player("Test", 1000);
        // Move beyond board size
        int newPosition = (player.getPosition() + 15) % board.getNumberOfSpaces();
        assertEquals(5, newPosition); // Should wrap around to position 5
    }

    @Test
    void testGetSpaceOutOfBounds() {
        Board board = new Board(10);
        assertThrows(IndexOutOfBoundsException.class, () -> board.getSpace(10));
        assertThrows(IndexOutOfBoundsException.class, () -> board.getSpace(-1));
    }
}