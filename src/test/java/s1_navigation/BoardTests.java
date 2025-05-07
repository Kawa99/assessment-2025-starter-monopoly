package com.cm6123.monopoly.game;

import com.cm6123.monopoly.game.spaces.Home;
import com.cm6123.monopoly.game.spaces.Road;
import com.cm6123.monopoly.game.spaces.Space;
import com.cm6123.monopoly.game.spaces.CongestionZone;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashSet;
import java.util.Set;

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

//    @Test
//    void testPassesOrLandsOnHome() {
//        Board board = new Board(10);
//        // Test passing Home
//        assertTrue(board.passesOrLandsOnHome(8, 2));
//        // Test landing on Home
//        assertTrue(board.passesOrLandsOnHome(8, 0));
//        // Test not passing Home
//        assertFalse(board.passesOrLandsOnHome(2, 5));
//    }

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

    @Test
    void testPassesOrLandsOnHome() {
        Board board = new Board(10);

        // Test case 1: Crossing Home (new position < old position)
        assertTrue(board.passesOrLandsOnHome(8, 2),
                "Should return true when crossing Home");

        // Test case 2: Landing exactly on Home (position 0)
        assertTrue(board.passesOrLandsOnHome(8, 0),
                "Should return true when landing on Home");

        // Test case 3: Making full lap (same non-zero position)
        assertTrue(board.passesOrLandsOnHome(5, 5),
                "Should return true when making a full lap");

        // Test case 4: Regular move not crossing Home
        assertFalse(board.passesOrLandsOnHome(2, 5),
                "Should return false for regular move");

        // Test case 5: Starting from Home
        assertFalse(board.passesOrLandsOnHome(0, 3),
                "Should return false when starting from Home");

        // Test case 6: Same position at Home
        assertFalse(board.passesOrLandsOnHome(0, 0),
                "Should return false when staying on Home");
    }

    @Test
    void testCreateCongestionZone() {
        Board board = new Board(10);
        Set<Integer> positions = new HashSet<>();
        positions.add(1);
        positions.add(2);

        // Test valid creation
        CongestionZone zone = board.createCongestionZone("Test Zone", positions);
        assertNotNull(zone);
        assertEquals("Test Zone", zone.getName());
        assertEquals(2, zone.getPositions().size());
        assertTrue(zone.contains(1));
        assertTrue(zone.contains(2));

        // Test null positions
        Exception exception = assertThrows(IllegalArgumentException.class,
                () -> board.createCongestionZone("Test Zone", null));
        assertEquals("Congestion zone must contain at least one position",
                exception.getMessage());

        // Test empty positions
        Set<Integer> emptySet = new HashSet<>();
        exception = assertThrows(IllegalArgumentException.class,
                () -> board.createCongestionZone("Test Zone", emptySet));
        assertEquals("Congestion zone must contain at least one position",
                exception.getMessage());

        // Test invalid position (negative)
        Set<Integer> invalidPos = new HashSet<>();
        invalidPos.add(-1);
        exception = assertThrows(IllegalArgumentException.class,
                () -> board.createCongestionZone("Test Zone", invalidPos));
        assertEquals("Invalid position: -1", exception.getMessage());

        // Test invalid position (too large)
        invalidPos.clear();
        invalidPos.add(10);
        exception = assertThrows(IllegalArgumentException.class,
                () -> board.createCongestionZone("Test Zone", invalidPos));
        assertEquals("Invalid position: 10", exception.getMessage());

        // Test non-road space (Home at position 0)
        Set<Integer> homePos = new HashSet<>();
        homePos.add(0);
        exception = assertThrows(IllegalArgumentException.class,
                () -> board.createCongestionZone("Test Zone", homePos));
        assertEquals("Position 0 is not a road space", exception.getMessage());

        // Test creating zone with court space
        board.createCourt(3, "Test Court");
        Set<Integer> courtPos = new HashSet<>();
        courtPos.add(3);
        exception = assertThrows(IllegalArgumentException.class,
                () -> board.createCongestionZone("Test Zone", courtPos));
        assertEquals("Position 3 is not a road space", exception.getMessage());
    }

    @Test
    void testMultipleCongestionZones() {
        Board board = new Board(10);

        // Create first zone
        Set<Integer> positions1 = new HashSet<>();
        positions1.add(1);
        positions1.add(2);
        CongestionZone zone1 = board.createCongestionZone("Zone 1", positions1);

        // Create second zone
        Set<Integer> positions2 = new HashSet<>();
        positions2.add(4);
        positions2.add(5);
        CongestionZone zone2 = board.createCongestionZone("Zone 2", positions2);

        // Test zone retrieval
        assertEquals(zone1, board.getCongestionZone(1));
        assertEquals(zone1, board.getCongestionZone(2));
        assertEquals(zone2, board.getCongestionZone(4));
        assertEquals(zone2, board.getCongestionZone(5));
        assertNull(board.getCongestionZone(3));
    }
}