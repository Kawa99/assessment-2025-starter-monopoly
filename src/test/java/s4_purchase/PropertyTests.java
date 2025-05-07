package com.cm6123.monopoly.s4_purchase;

import com.cm6123.monopoly.game.Board;
import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.Player;
import com.cm6123.monopoly.game.spaces.Property;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertFalse;

class PropertyTest {
    private Property property;
    private Player player;
    private Game game;
    private static final int VALID_PRICE = 400;
    private static final int VALID_RENT = 40;
    private static final int INITIAL_BALANCE = 1000;

    @BeforeEach
    void setUp() {
        property = new Property("Test Property", VALID_PRICE, VALID_RENT);
        player = new Player("Test Player", INITIAL_BALANCE);
        game = new Game(new Board(10), 20);
        game.addPlayer(player);
    }

    @Test
    void testValidPropertyCreation() {
        Property prop = new Property("Mayfair", 500, 50);
        assertEquals("Mayfair", prop.getName());
        assertEquals(500, prop.getPurchasePrice());
        assertEquals(50, prop.getRentalValue());
        assertNull(prop.getOwner());
    }

    @Test
    void testInvalidPurchasePrice() {
        assertThrows(IllegalArgumentException.class,
                () -> new Property("Invalid", 501, 50),
                "Should not allow price over 500");

        assertThrows(IllegalArgumentException.class,
                () -> new Property("Invalid", 0, 50),
                "Should not allow price of 0");

        assertThrows(IllegalArgumentException.class,
                () -> new Property("Invalid", -100, 50),
                "Should not allow negative price");
    }

    @Test
    void testInvalidRentalValue() {
        // Test rental value > 10% of purchase price
        assertThrows(IllegalArgumentException.class,
                () -> new Property("Invalid", 400, 41),
                "Should not allow rent over 10% of price");

        assertThrows(IllegalArgumentException.class,
                () -> new Property("Invalid", 400, 0),
                "Should not allow rent of 0");

        assertThrows(IllegalArgumentException.class,
                () -> new Property("Invalid", 400, -10),
                "Should not allow negative rent");
    }

    @Test
    void testSetOwner() {
        assertNull(property.getOwner());
        property.setOwner(player);
        assertEquals(player, property.getOwner());
    }

    @Test
    void testBoardPropertyCreation() {
        Board board = new Board(10);
        board.createProperty(1, "Mayfair", 500, 50);
        assertTrue(board.getSpace(1) instanceof Property);
        Property prop = (Property) board.getSpace(1);
        assertEquals("Mayfair", prop.getName());
        assertEquals(500, prop.getPurchasePrice());
        assertEquals(50, prop.getRentalValue());
    }

    @Test
    void testCreatePropertyAtInvalidPosition() {
        Board board = new Board(10);
        assertThrows(IllegalArgumentException.class,
                () -> board.createProperty(-1, "Invalid", 400, 40));
        assertThrows(IllegalArgumentException.class,
                () -> board.createProperty(10, "Invalid", 400, 40));
        assertThrows(IllegalArgumentException.class,
                () -> board.createProperty(0, "Invalid", 400, 40));
    }

    @Test
    void testGetProperties() {
        Board board = new Board(10);
        assertEquals(0, board.getProperties().size());

        board.createProperty(1, "Property 1", 400, 40);
        board.createProperty(2, "Property 2", 300, 30);

        assertEquals(2, board.getProperties().size());
        assertTrue(board.getProperties().stream()
                .allMatch(p -> p instanceof Property));
    }

    @Test
    void testCanBePurchasedBy() {
        // Player has enough money
        Player richPlayer = new Player("Rich", 1000);
        assertTrue(property.canBePurchasedBy(richPlayer));

        // Player doesn't have enough money
        Player poorPlayer = new Player("Poor", 100);
        assertFalse(property.canBePurchasedBy(poorPlayer));

        // Property is already owned
        property.setOwner(richPlayer);
        assertFalse(property.canBePurchasedBy(new Player("Other", 1000)));
    }

    @Test
    void testRentPayment() {
        Player owner = new Player("Owner", 1000);
        Player renter = new Player("Renter", 1000);

        property.setOwner(owner);

        // Initial balances
        int ownerInitialBalance = owner.getBalance();
        int renterInitialBalance = renter.getBalance();

        // Renter lands on property
        property.landOn(renter, game, 0);

        // Check balances updated correctly
        assertEquals(ownerInitialBalance + VALID_RENT, owner.getBalance());
        assertEquals(renterInitialBalance - VALID_RENT, renter.getBalance());
    }

    @Test
    void testLandOnUnownedProperty() {
        Board board = new Board(10);
        Game game = new Game(board, 20);
        Player player = new Player("Test", 1000);
        game.addPlayer(player);

        // Create and land on unowned property
        board.createProperty(1, "Test Property", VALID_PRICE, VALID_RENT);
        Property testProperty = (Property) board.getSpace(1);
        player.setPosition(1);

        // Land on property
        testProperty.landOn(player, game, 0);

        // Verify purchase opportunity was given
        assertTrue(testProperty.canBePurchasedBy(player));
    }

    @Test
    void testLandOnOwnProperty() {
        Player owner = new Player("Owner", 1000);
        property.setOwner(owner);

        // Initial balance
        int initialBalance = owner.getBalance();

        // Owner lands on their own property
        property.landOn(owner, game, 0);

        // Balance should not change
        assertEquals(initialBalance, owner.getBalance());
    }

    @Test
    void testLandOnUnownedPropertyInsufficientFunds() {
        Player poorPlayer = new Player("Poor", VALID_PRICE - 1);

        // Initial balance
        int initialBalance = poorPlayer.getBalance();

        // Player lands on unowned property they can't afford
        property.landOn(poorPlayer, game, 0);

        // Balance should not change
        assertEquals(initialBalance, poorPlayer.getBalance());
        assertNull(property.getOwner());
    }
    @Test
    void testRemoveProperty() {
        Player player = new Player("Test Player", 1000);
        Property property1 = new Property("Property 1", 200, 20);
        Property property2 = new Property("Property 2", 300, 30);

        // Add properties to player
        player.addProperty(property1);
        player.addProperty(property2);
        assertEquals(2, player.getOwnedProperties().size());

        // Test removing a property
        player.removeProperty(property1);
        assertEquals(1, player.getOwnedProperties().size());
        assertFalse(player.getOwnedProperties().contains(property1));
        assertTrue(player.getOwnedProperties().contains(property2));

        // Test removing same property again (should not affect anything)
        player.removeProperty(property1);
        assertEquals(1, player.getOwnedProperties().size());

        // Test removing non-existent property
        Property property3 = new Property("Property 3", 400, 40);
        player.removeProperty(property3);
        assertEquals(1, player.getOwnedProperties().size());

        // Test removing last property
        player.removeProperty(property2);
        assertTrue(player.getOwnedProperties().isEmpty());
    }
}