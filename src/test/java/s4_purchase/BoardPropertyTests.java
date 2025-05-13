package com.cm6123.monopoly.game;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.cm6123.monopoly.game.spaces.Property;
import com.cm6123.monopoly.game.spaces.types.SpaceType;

class BoardPropertyTests {

    @Test
    void testPropertyPlacement() {
        // Create boards of different sizes
        testBoardWithProperties(10);  // Small board
        testBoardWithProperties(20);  // Medium board
        testBoardWithProperties(40);  // Large board
    }

    private void testBoardWithProperties(int boardSize) {
        Board board = new Board(boardSize);

        // Verify board has properties
        int propertyCount = board.getPropertyCount();
        assertTrue(propertyCount > 0, "Board should have at least one property");

        // Verify approximately half of road spaces are properties
        int expectedApproxProperties = countRoadSpacesBeforePropertyPlacement(boardSize) / 2;
        // Allow some flexibility due to rounding and other special spaces
        assertTrue(Math.abs(propertyCount - expectedApproxProperties) <= 2,
                "Property count should be approximately half of road spaces");

        // Verify property distribution
        verifyPropertyDistribution(board);

        // Verify getProperties method
        assertEquals(propertyCount, board.getProperties().size());

        // Verify properties have valid values
        for (Property property : board.getProperties()) {
            assertTrue(property.getPurchasePrice() > 0);
            assertTrue(property.getPurchasePrice() <= 500);
            assertTrue(property.getRentalValue() > 0);
            assertTrue(property.getRentalValue() <= property.getPurchasePrice() * 0.1);
            assertEquals(SpaceType.PROPERTY, property.getType());
            assertEquals('P', property.getType().getSymbol());
        }
    }

    private int countRoadSpacesBeforePropertyPlacement(int boardSize) {
        // Approximate road spaces before property placement
        // This is an estimate based on the known placement algorithm
        int home = 1;
        int congestionZones = estimateCongestionZones(boardSize);
        int courts = estimateCourts(boardSize);

        return boardSize - home - congestionZones - courts;
    }

    private int estimateCongestionZones(int boardSize) {
        // Approximate number of congestion zone spaces based on placement logic
        if (boardSize <= 13) {
            return 2; // Small boards typically have 1 zone with 2 spaces
        } else if (boardSize < 25) {
            return 3; // Medium boards typically have 1 zone with 3 spaces
        } else {
            return 6; // Large boards typically have 2 zones with 3 spaces each
        }
    }

    private int estimateCourts(int boardSize) {
        // Approximate number of court spaces based on placement logic
        return boardSize < 25 ? 1 : 2;
    }

    private void verifyPropertyDistribution(Board board) {
        // Verify properties are distributed around the board
        boolean[] hasPropertyNearby = new boolean[4]; // Check for properties in each quarter

        for (int i = 0; i < board.getNumberOfSpaces(); i++) {
            if (board.isProperty(i)) {
                int quarter = (i * 4) / board.getNumberOfSpaces();
                hasPropertyNearby[quarter] = true;
            }
        }

        // At least 2 quarters should have properties
        int quartersWithProperties = 0;
        for (boolean hasProperty : hasPropertyNearby) {
            if (hasProperty) {
                quartersWithProperties++;
            }
        }

        assertTrue(quartersWithProperties >= 2,
                "Properties should be distributed across at least half of the board");
    }

    @Test
    void testBoardVisualization() {
        Board board = new Board(20);

        String layout = board.getBoardLayout();

        // Layout should have the correct length
        assertEquals(20, layout.length());

        // Layout should contain property symbols
        assertTrue(layout.contains("P"), "Board layout should include property symbols");

        // Count properties in layout
        int propertiesInLayout = 0;
        for (char c : layout.toCharArray()) {
            if (c == 'P') {
                propertiesInLayout++;
            }
        }

        // Verify count matches actual properties
        assertEquals(board.getPropertyCount(), propertiesInLayout,
                "Property count in layout should match actual properties");
    }

    @Test
    void testIsPropertyMethod() {
        Board board = new Board(16);

        // Test valid spaces
        for (int i = 0; i < board.getNumberOfSpaces(); i++) {
            // isProperty should return true for property spaces
            if (board.getSpace(i).getType() == SpaceType.PROPERTY) {
                assertTrue(board.isProperty(i));
            } else {
                assertFalse(board.isProperty(i));
            }
        }

        // Test invalid positions
        assertThrows(IllegalArgumentException.class, () -> {
            board.isProperty(-1);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            board.isProperty(board.getNumberOfSpaces());
        });
    }

    @Test
    void testGetPropertyAtMethod() {
        Board board = new Board(16);

        // Find a property space
        int propertyPosition = -1;
        for (int i = 0; i < board.getNumberOfSpaces(); i++) {
            if (board.isProperty(i)) {
                propertyPosition = i;
                break;
            }
        }

        // Skip test if no properties found
        if (propertyPosition == -1) {
            return;
        }

        // Test getting a valid property
        Property property = board.getPropertyAt(propertyPosition);
        assertNotNull(property);
        assertEquals(SpaceType.PROPERTY, property.getType());

        // Find a non-property space
        int nonPropertyPosition = -1;
        for (int i = 0; i < board.getNumberOfSpaces(); i++) {
            if (!board.isProperty(i)) {
                nonPropertyPosition = i;
                break;
            }
        }

        // Test getting a non-property space
        final int nonPropPos = nonPropertyPosition;
        assertThrows(IllegalArgumentException.class, () -> {
            board.getPropertyAt(nonPropPos);
        });
    }
}