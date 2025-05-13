package com.cm6123.monopoly.game.spaces;

import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.Board;
import com.cm6123.monopoly.game.Player;
import com.cm6123.monopoly.game.spaces.types.SpaceType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CongestionZoneTests {

    private static final int VALID_BOARD_SIZE = 16;
    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board(VALID_BOARD_SIZE);
    }

    @Test
    @DisplayName("Test congestion zone creation and type")
    void testCongestionZoneCreation() {
        CongestionZone zone = new CongestionZone("Test Zone");

        assertNotNull(zone, "Congestion zone should be created");
        assertEquals("Test Zone", zone.getName(), "Zone name should match");
        assertEquals(SpaceType.CONGESTION_ZONE, zone.getType(),
                "Space type should be CONGESTION_ZONE");
    }

    @Test
    @DisplayName("Test congestion charge calculation")
    void testCongestionCharge() {
        CongestionZone zone = new CongestionZone("Test Zone");
        Player player = new Player("TestPlayer", 1000);
        Game game = new Game(new Board(16), 20);
        int diceRoll = 6;
        int expectedFine = diceRoll * 10; // CHARGE_MULTIPLIER is 10
        int initialBalance = player.getBalance();

        zone.landOn(player, game, diceRoll);

        assertEquals(initialBalance - expectedFine, player.getBalance(),
                "Player should be charged correct fine amount");
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 25, 35, 50})
    @DisplayName("Test congestion zone placement for different board sizes")
    void testZonePlacement(int boardSize) {
        List<Space> spaces = new ArrayList<>();
        spaces.add(new Home("H")); // Add Home space
        for (int i = 1; i < boardSize; i++) {
            spaces.add(new Road("Space " + i));
        }

        CongestionZone.placeCongestionZones(spaces, boardSize);

        // Count congestion zones
        long zoneCount = spaces.stream()
                .filter(space -> space.getType() == SpaceType.CONGESTION_ZONE)
                .count();

        assertTrue(zoneCount > 0, "Should have at least one congestion zone");
        assertTrue(spaces.get(0) instanceof Home, "First space should remain Home");

        // Verifies zones are properly grouped
        boolean foundZoneGroup = false;
        int consecutiveZones = 0;
        for (Space space : spaces) {
            if (space.getType() == SpaceType.CONGESTION_ZONE) {
                consecutiveZones++;
                foundZoneGroup = true;
            } else if (foundZoneGroup) {
                assertTrue(consecutiveZones >= 2 && consecutiveZones <= 3,
                        "Zone group should be 2-3 spaces");
                consecutiveZones = 0;
                foundZoneGroup = false;
            }
        }
    }

    @Test
    @DisplayName("Test zone spacing requirements")
    void testZoneSpacing() {
        int boardSize = 30;
        List<Space> spaces = new ArrayList<>();
        spaces.add(new Home("H"));
        for (int i = 1; i < boardSize; i++) {
            spaces.add(new Road("Space " + i));
        }

        CongestionZone.placeCongestionZones(spaces, boardSize);

        List<Integer> zoneStartPositions = new ArrayList<>();
        for (int i = 0; i < spaces.size(); i++) {
            if (spaces.get(i) instanceof CongestionZone &&
                    (i == 0 || !(spaces.get(i-1) instanceof CongestionZone))) {
                zoneStartPositions.add(i);
            }
        }

        // Checks minimum spacing between zones
        for (int i = 1; i < zoneStartPositions.size(); i++) {
            int spacing = zoneStartPositions.get(i) - zoneStartPositions.get(i-1);
            assertTrue(spacing >= 5, "Minimum spacing between zones should be 5 spaces");
        }
    }

    @Test
    @DisplayName("Test congestion zone calculations for minimum board size")
    void testMinimumBoardSize() {
        int minBoardSize = 10;
        List<Space> spaces = new ArrayList<>();
        spaces.add(new Home("H"));
        for (int i = 1; i < minBoardSize; i++) {
            spaces.add(new Road("Space " + i));
        }

        CongestionZone.placeCongestionZones(spaces, minBoardSize);

        // Should have at least one zone
        boolean hasZone = spaces.stream()
                .anyMatch(space -> space.getType() == SpaceType.CONGESTION_ZONE);
        assertTrue(hasZone, "Even minimum board should have congestion zone");
        assertTrue(spaces.get(0) instanceof Home, "First space should still be Home");
    }

    @Test
    @DisplayName("Test zone placement preserves board boundaries")
    void testZonePlacementBoundaries() {
        int boardSize = 16;
        List<Space> spaces = new ArrayList<>();
        spaces.add(new Home("H"));
        for (int i = 1; i < boardSize; i++) {
            spaces.add(new Road("Space " + i));
        }

        CongestionZone.placeCongestionZones(spaces, boardSize);

        assertEquals(boardSize, spaces.size(),
                "Board size should remain unchanged after zone placement");
        assertTrue(spaces.get(0) instanceof Home,
                "First space should remain Home");
        assertTrue(spaces.stream()
                        .filter(space -> space instanceof CongestionZone)
                        .count() >= 2,
                "Should have at least 2 congestion zone spaces");
    }

    @Test
    @DisplayName("Test multiple fine calculations")
    void testMultipleFineCalculations() {
        CongestionZone zone = new CongestionZone("Test Zone");
        Player player = new Player("TestPlayer", 1000);
        Game game = new Game(new Board(16), 20);

        // Tests different dice roll values
        int[] diceRolls = {2, 4, 6, 8, 10, 12};
        int initialBalance = player.getBalance();

        for (int roll : diceRolls) {
            int expectedFine = roll * 10;
            zone.landOn(player, game, roll);
            initialBalance -= expectedFine;
            assertEquals(initialBalance, player.getBalance(),
                    "Fine calculation should be correct for roll " + roll);
        }
    }

    @Test
    @DisplayName("Test zone placement pattern")
    void testZonePlacementPattern() {
        int boardSize = 25;
        List<Space> spaces = new ArrayList<>();
        spaces.add(new Home("H"));
        for (int i = 1; i < boardSize; i++) {
            spaces.add(new Road("Space " + i));
        }

        CongestionZone.placeCongestionZones(spaces, boardSize);

        // Convert to layout string for pattern analysis
        StringBuilder layout = new StringBuilder();
        for (Space space : spaces) {
            layout.append(space.getType().getSymbol());
        }
        String boardLayout = layout.toString();

        assertTrue(boardLayout.startsWith("H"),
                "Board should start with Home");
        assertTrue(boardLayout.contains("ZZZ"),
                "Should contain congestion zone group");
        assertFalse(boardLayout.contains("ZZZZ"),
                "Should not have more than 3 consecutive congestion zones");
    }

    @Test
    @DisplayName("Test congestion zone placement")
    void testCongestionZonePlacement() {
        String layout = board.getBoardLayout();

        // Verify congestion zones exist
        assertTrue(layout.contains("Z"),
                "Board should contain congestion zones");

        // Verify congestion zones are grouped
        assertTrue(layout.contains("ZZZ"),
                "Congestion zones should be placed in groups of three");

        // Verify Home space is not replaced
        assertEquals('H', layout.charAt(0),
                "First space should remain as Home");
    }

    @Test
    @DisplayName("Test player movement scenarios with congestion zones")
    void testPlayerMovementWithCongestionZones() {
        // this identifies congestion zone positions from board layout
        String layout = board.getBoardLayout();
        int zoneStart = layout.indexOf("Z");
        int zoneEnd = zoneStart + layout.substring(zoneStart).indexOf("R");
        if (zoneEnd == -1) {
            zoneEnd = layout.length() - 1;  // If zone extends to end
        }

        // Test 1: Player starts before zone and lands within it
        Game game = new Game(board, 20);
        Player player = new Player("TestPlayer", 1000);
        game.addPlayer(player);
        game.addPlayer(new Player("Player2", 1000));  // Need second player

        // Start before zone
        player.setPosition(zoneStart);  // Set to position just before zone
        int initialBalance = player.getBalance();
        int diceRoll = 1;  // Move one space to land in zone

        if (player.move(diceRoll, VALID_BOARD_SIZE)) {
            player.passGo();
        }
        Space landedSpace = board.getSpace(player.getPosition() - 1);
        landedSpace.landOn(player, game, diceRoll);

        assertEquals(zoneStart + 1, player.getPosition(),
                "Player should land in congestion zone");
        assertEquals(initialBalance - (diceRoll * 10), player.getBalance(),
                "Player should be charged congestion fee");
        assertTrue(landedSpace instanceof CongestionZone,
                "Should land on congestion zone space");
    }

    @Test
    @DisplayName("Test starting in congestion zone and landing within it")
    void testMovementWithinCongestionZone() {
        String layout = board.getBoardLayout();
        int zoneStart = layout.indexOf("Z");

        Game game = new Game(board, 20);
        Player player = new Player("TestPlayer", 1000);
        game.addPlayer(player);
        game.addPlayer(new Player("Player2", 1000));

        // Start in first space of zone
        player.setPosition(zoneStart + 1);  // +1 because player positions are 1-based
        int initialBalance = player.getBalance();
        int diceRoll = 1;  // Move one space within zone

        if (player.move(diceRoll, VALID_BOARD_SIZE)) {
            player.passGo();
        }
        Space landedSpace = board.getSpace(player.getPosition() - 1);
        landedSpace.landOn(player, game, diceRoll);

        assertEquals(zoneStart + 2, player.getPosition(),
                "Player should land within congestion zone");
        assertEquals(initialBalance - (diceRoll * 10), player.getBalance(),
                "Player should be charged congestion fee");
        assertTrue(landedSpace instanceof CongestionZone,
                "Should land on congestion zone space");
    }

    @Test
    @DisplayName("Test passing through congestion zone")
    void testPassingThroughCongestionZone() {
        String layout = board.getBoardLayout();
        int zoneStart = layout.indexOf("Z");

        // counts consecutive Z's to find zone length
        int zoneLength = 0;
        for (int i = zoneStart; i < layout.length() && layout.charAt(i) == 'Z'; i++) {
            zoneLength++;
        }
        int zoneEnd = zoneStart + zoneLength - 1;

        Game game = new Game(board, 20);
        Player player = new Player("TestPlayer", 1000);
        game.addPlayer(player);
        game.addPlayer(new Player("Player2", 1000));

        player.setPosition(zoneStart + 1);
        int initialBalance = player.getBalance();
        int diceRoll = zoneLength + 2;

        if (player.move(diceRoll, VALID_BOARD_SIZE)) {
            player.passGo();
        }
        Space landedSpace = board.getSpace(player.getPosition() - 1);
        landedSpace.landOn(player, game, diceRoll);

        // Checks if a player has landed on Court
        if (landedSpace instanceof Court) {
            assertEquals(initialBalance + 100, player.getBalance(),
                    "Player should receive compensation for landing on Court");
        } else {
            assertEquals(initialBalance, player.getBalance(),
                    "Balance should remain unchanged when not landing on special spaces");
        }
    }

    @Test
    @DisplayName("Test moving from congestion zone to after it")
    void testMovingFromZoneToAfter() {
        String layout = board.getBoardLayout();
        int zoneStart = layout.indexOf("Z");

        Game game = new Game(board, 20);
        Player player = new Player("TestPlayer", 1000);
        Player player2 = new Player("Player2", 1000);
        game.addPlayer(player);
        game.addPlayer(player2);

        // Start in zone
        player.setPosition(zoneStart + 1);
        int initialBalance = player.getBalance();
        int diceRoll = 3;  // Enough to exit zone

        // Pre-checks where the player will land
        int targetPosition = (player.getPosition() - 1 + diceRoll) % VALID_BOARD_SIZE;
        Space targetSpace = board.getSpace(targetPosition);

        // If landing on a property, make player2 own it first
        if (targetSpace instanceof Property) {
            Property property = (Property) targetSpace;
            property.purchase(player2);  // Makes player2 purchase it before test
        }

        if (player.move(diceRoll, VALID_BOARD_SIZE)) {
            player.passGo();
        }
        Space landedSpace = board.getSpace(player.getPosition() - 1);
        landedSpace.landOn(player, game, diceRoll);

        assertFalse(landedSpace instanceof CongestionZone,
                "Should not land on congestion zone space");
    }

    @Test
    @DisplayName("Test passing Home and landing in congestion zone")
    void testPassingHomeToZone() {
        String layout = board.getBoardLayout();
        int zoneStart = layout.indexOf("Z");

        Game game = new Game(board, 20);
        Player player = new Player("TestPlayer", 1000);
        game.addPlayer(player);
        game.addPlayer(new Player("Player2", 1000));

        // it starts near the end of board
        player.setPosition(VALID_BOARD_SIZE - 2);
        int initialBalance = player.getBalance();
        int diceRoll = zoneStart + 3;  // Enough to pass Home and land in zone

        if (player.move(diceRoll, VALID_BOARD_SIZE)) {
            player.passGo();
        }
        Space landedSpace = board.getSpace(player.getPosition() - 1);
        landedSpace.landOn(player, game, diceRoll);

        assertTrue(landedSpace instanceof CongestionZone,
                "Should land on congestion zone space");
        assertEquals(initialBalance + 200 - (diceRoll * 10), player.getBalance(),
                "Should receive Home payment and pay congestion fee");
    }
}