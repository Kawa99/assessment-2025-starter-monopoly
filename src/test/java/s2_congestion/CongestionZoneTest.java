package com.cm6123.monopoly.game.spaces;

import com.cm6123.monopoly.game.Board;
import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CongestionZoneTest {
    private Board board;
    private Game game;
    private Player player;
    private CongestionZone zone;
    private static final int BOARD_SIZE = 16;
    private static final int INITIAL_BALANCE = 1000;

    @BeforeEach
    void setUp() {
        board = new Board(BOARD_SIZE);
        game = new Game(board, 20);
        player = new Player("Test Player", INITIAL_BALANCE);
        game.addPlayer(player);

        // Create a congestion zone with roads 2, 3, and 4
        Set<Integer> positions = new HashSet<>();
        positions.add(2);
        positions.add(3);
        positions.add(4);
        zone = board.createCongestionZone("Test Zone", positions);
    }

    @Test
    void testCongestionZoneCreation() {
        assertNotNull(zone);
        assertEquals("Test Zone", zone.getName());
        assertEquals(3, zone.getPositions().size());
        assertTrue(zone.contains(2));
        assertTrue(zone.contains(3));
        assertTrue(zone.contains(4));
    }

    @Test
    void testInvalidCongestionZoneName() {
        assertThrows(IllegalArgumentException.class, () -> new CongestionZone(null));
        assertThrows(IllegalArgumentException.class, () -> new CongestionZone(""));
        assertThrows(IllegalArgumentException.class, () -> new CongestionZone("   "));
    }

    @Test
    void testFineCalculation() {
        int diceRoll = 6;
        assertEquals(60, zone.calculateFine(diceRoll)); // £10 * 6 = £60
    }

    @Test
    void testLandingInCongestionZone() {
        player.setPosition(2); // Move to congestion zone
        int initialBalance = player.getBalance();
        int diceRoll = 4;

        board.getSpace(2).landOn(player, game, diceRoll);

        assertEquals(initialBalance - (10 * diceRoll), player.getBalance());
    }

    @Test
    void testPassingThroughCongestionZone() {
        player.setPosition(1);
        assertTrue(board.passedThroughCongestionZone(1, 5));
        assertFalse(board.passedThroughCongestionZone(5, 7));
    }

    @Test
    void testInvalidRoadAddition() {
        Set<Integer> positions = new HashSet<>();
        positions.add(0); // Home space
        assertThrows(IllegalArgumentException.class,
                () -> board.createCongestionZone("Invalid Zone", positions));
    }

    @Test
    void testMultipleCongestionZones() {
        // Create second zone
        Set<Integer> positions2 = new HashSet<>();
        positions2.add(6);
        positions2.add(7);
        CongestionZone zone2 = board.createCongestionZone("Zone 2", positions2);

        // Test both zones work independently
        assertTrue(zone.contains(2));
        assertTrue(zone2.contains(6));
        assertFalse(zone.contains(6));
        assertFalse(zone2.contains(2));
    }

    @Test
    void testCongestionZonePositionBoundaries() {
        Set<Integer> invalidPositions = new HashSet<>();
        invalidPositions.add(BOARD_SIZE); // Invalid position
        assertThrows(IllegalArgumentException.class,
                () -> board.createCongestionZone("Invalid Zone", invalidPositions));
    }

    @Test
    void testGetCongestionZone() {
        assertEquals(zone, board.getCongestionZone(2));
        assertNull(board.getCongestionZone(1));
    }

    @Test
    void testAddPosition() {
        CongestionZone zone = new CongestionZone("Test Zone");
        Road road = new Road("Test Road");

        // Test adding valid road space
        zone.addPosition(1, road);
        assertTrue(zone.contains(1));
        assertEquals(1, zone.getPositions().size());

        // Test adding same position again (should not duplicate)
        zone.addPosition(1, road);
        assertEquals(1, zone.getPositions().size());

        // Test adding multiple valid positions
        zone.addPosition(2, new Road("Road 2"));
        zone.addPosition(3, new Road("Road 3"));
        assertEquals(3, zone.getPositions().size());
        assertTrue(zone.contains(2));
        assertTrue(zone.contains(3));
    }

    @Test
    void testAddInvalidSpace() {
        CongestionZone zone = new CongestionZone("Test Zone");

        // Test adding non-Road space (Property)
        Property property = new Property("Test Property", 200, 20);
        Exception exception = assertThrows(IllegalArgumentException.class,
                () -> zone.addPosition(1, property));
        assertEquals("Only road spaces can be added to congestion zones",
                exception.getMessage());

        // Test adding Home space
        Home home = new Home("Home");
        exception = assertThrows(IllegalArgumentException.class,
                () -> zone.addPosition(0, home));
        assertEquals("Only road spaces can be added to congestion zones",
                exception.getMessage());

        // Test adding Court space
        Court court = new Court("Test Court");
        exception = assertThrows(IllegalArgumentException.class,
                () -> zone.addPosition(2, court));
        assertEquals("Only road spaces can be added to congestion zones",
                exception.getMessage());

        // Verify no positions were added after invalid attempts
        assertTrue(zone.getPositions().isEmpty());
    }
}