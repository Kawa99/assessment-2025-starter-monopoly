package com.cm6123.monopoly.s3_court;

import com.cm6123.monopoly.game.Board;
import com.cm6123.monopoly.game.spaces.Court;
import com.cm6123.monopoly.game.spaces.Road;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BoardAdditionalTests {
    private Board board;
    private static final int BOARD_SIZE = 16;

    @BeforeEach
    void setUp() {
        board = new Board(BOARD_SIZE);
    }

    // Tests for createCourt
    @Test
    void testCreateCourtValid() {
        board.createCourt(7, "Crown Court");
        assertTrue(board.getSpace(7) instanceof Court);
        assertEquals("Crown Court", board.getSpace(7).getName());
    }

    @Test
    void testCreateCourtAtHomePosition() {
        assertThrows(IllegalArgumentException.class,
                () -> board.createCourt(0, "Invalid Court"),
                "Should not allow creating court at Home position");
    }

    @Test
    void testCreateCourtNegativePosition() {
        assertThrows(IllegalArgumentException.class,
                () -> board.createCourt(-1, "Invalid Court"),
                "Should not allow creating court at negative position");
    }

    @Test
    void testCreateCourtBeyondBoardSize() {
        assertThrows(IllegalArgumentException.class,
                () -> board.createCourt(BOARD_SIZE, "Invalid Court"),
                "Should not allow creating court beyond board size");
    }

    // Additional tests for createCongestionZone edge cases
    @Test
    void testCreateCongestionZoneEmptyPositions() {
        Set<Integer> positions = new HashSet<>();
        assertThrows(IllegalArgumentException.class,
                () -> board.createCongestionZone("Empty Zone", positions),
                "Should not allow creating congestion zone with no positions");
    }

    @Test
    void testCreateCongestionZoneWithHomePosition() {
        Set<Integer> positions = new HashSet<>();
        positions.add(0); // Home position
        positions.add(1); // Road position
        assertThrows(IllegalArgumentException.class,
                () -> board.createCongestionZone("Invalid Zone", positions),
                "Should not allow creating congestion zone including Home position");
    }

    @Test
    void testCreateCongestionZoneWithNonRoadSpace() {
        // First create a court
        board.createCourt(7, "Crown Court");

        Set<Integer> positions = new HashSet<>();
        positions.add(7); // Court position
        assertThrows(IllegalArgumentException.class,
                () -> board.createCongestionZone("Invalid Zone", positions),
                "Should not allow creating congestion zone on non-road spaces");
    }

    // Additional tests for passesOrLandsOnHome
    @Test
    void testPassesOrLandsOnHomeExactlyOnHome() {
        assertTrue(board.passesOrLandsOnHome(14, 0),
                "Should return true when landing exactly on Home");
    }

    @Test
    void testPassesOrLandsOnHomePassingHome() {
        assertTrue(board.passesOrLandsOnHome(14, 2),
                "Should return true when passing Home");
    }

    @Test
    void testPassesOrLandsOnHomeNotPassingOrLanding() {
        assertFalse(board.passesOrLandsOnHome(2, 4),
                "Should return false when not passing or landing on Home");
    }

    @Test
    void testPassesOrLandsOnHomeFullBoardLap() {
        assertTrue(board.passesOrLandsOnHome(15, 15),
                "Should return true when making a full lap around the board");
    }

    // Utility test to verify road spaces remain roads after court creation
    @Test
    void testNonCourtSpacesRemainRoads() {
        board.createCourt(7, "Crown Court");
        assertTrue(board.getSpace(6) instanceof Road, "Space before court should remain Road");
        assertTrue(board.getSpace(8) instanceof Road, "Space after court should remain Road");
    }
}