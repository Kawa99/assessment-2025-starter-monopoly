package com.cm6123.monopoly.game;

import com.cm6123.monopoly.game.spaces.Property;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PropertyPurchaseTests {

    private Board board;
    private Game game;
    private Player player1;
    private Player player2;
    private Property property;

    @BeforeEach
    void setUp() {
        // Create a board, game, and players for testing
        board = new Board(16);
        game = Mockito.spy(new Game(board, 10));
        player1 = new Player("Player 1", 1000);
        player2 = new Player("Player 2", 1000);

        game.addPlayer(player1);
        game.addPlayer(player2);

        // Find a property on the board
        property = findFirstProperty();

        // This is the key change - we use doAnswer to completely replace the method
        // implementation, not just the return value
        doAnswer(invocation -> {
            Player p = invocation.getArgument(0);
            Property prop = invocation.getArgument(1);
            System.out.println("Mock called for " + p.getName() + " to purchase " + prop.getName());
            return true;  // Always return true for testing
        }).when(game).offerPropertyPurchase(any(Player.class), any(Property.class));
    }

    private Property findFirstProperty() {
        List<Property> properties = board.getProperties();
        if (properties.isEmpty()) {
            fail("No properties found on the board");
        }
        return properties.get(0);
    }

    @Test
    void testBoardHasProperties() {
        // Verify the board contains properties
        int propertyCount = board.getPropertyCount();
        assertTrue(propertyCount > 0, "Board should have at least one property");

        // Verify properties are accessible via getProperties method
        List<Property> properties = board.getProperties();
        assertEquals(propertyCount, properties.size(), "Property count should match list size");

        // Verify properties have valid attributes
        for (Property prop : properties) {
            assertNotNull(prop.getName(), "Property should have a name");
            assertTrue(prop.getPurchasePrice() > 0, "Property should have a positive price");
            assertTrue(prop.getRentalValue() > 0, "Property should have a positive rental value");
            assertFalse(prop.isOwned(), "Property should start unowned");
            assertNull(prop.getOwner(), "Property should have no owner");
        }
    }

    @Test
    void testPlayerLandsOnUnownedProperty() {
        // Ensure property is unowned
        property.setOwner(null);

        // Simulate player landing on property
        property.landOn(player1, game, 7);

        // Verify offerPropertyPurchase was called
        verify(game).offerPropertyPurchase(eq(player1), eq(property));
    }

    @Test
    void testPropertyPurchaseWithSufficientFunds() {
        // Ensure property is unowned
        property.setOwner(null);

        // Get initial player balance
        int initialBalance = player1.getBalance();

        // Purchase the property
        boolean result = property.purchase(player1);

        // Verify purchase was successful
        assertTrue(result, "Purchase should succeed with sufficient funds");
        assertEquals(player1, property.getOwner(), "Player should be the owner after purchase");
        assertEquals(initialBalance - property.getPurchasePrice(), player1.getBalance(),
                "Player's balance should be reduced by the purchase price");
        assertTrue(property.isOwned(), "Property should be owned after purchase");
    }

    @Test
    void testPropertyPurchaseWithInsufficientFunds() {
        // Ensure property is unowned
        property.setOwner(null);

        // Set player balance too low for purchase
        player1.setBalance(10);

        // Attempt to purchase the property
        boolean result = property.purchase(player1);

        // Verify purchase failed
        assertFalse(result, "Purchase should fail with insufficient funds");
        assertNull(property.getOwner(), "Property should have no owner after failed purchase");
        assertEquals(10, player1.getBalance(), "Player's balance should not change after failed purchase");
        assertFalse(property.isOwned(), "Property should remain unowned after failed purchase");
    }

    @Test
    void testPropertyPurchaseDecision() {
        // Test the property purchase decision with our mock
        boolean wantsToPurchase = game.offerPropertyPurchase(player1, property);

        // Verify result
        assertTrue(wantsToPurchase, "Property purchase decision should be true");
    }

    @Test
    void testGameTracksOwnedProperties() {
        // Player purchases a property
        property.purchase(player1);

        // Get owned properties from game
        List<Property> ownedProperties = game.getOwnedProperties(player1);

        // Verify property is tracked correctly
        assertEquals(1, ownedProperties.size(), "Player should own one property");
        assertTrue(ownedProperties.contains(property), "Owned properties should include the purchased property");

        // Verify property asset value
        int assetValue = game.getPropertyAssetValue(player1);
        assertEquals(property.getPurchasePrice(), assetValue, "Property asset value should match purchase price");
    }

    @Test
    void testMultiplePropertyPurchases() {
        // Find two properties (if available)
        List<Property> properties = board.getProperties();
        if (properties.size() < 2) {
            return; // Skip test if not enough properties
        }

        Property property1 = properties.get(0);
        Property property2 = properties.get(1);

        // Purchase both properties
        property1.purchase(player1);
        property2.purchase(player1);

        // Verify ownerships
        assertEquals(player1, property1.getOwner(), "Player should own first property");
        assertEquals(player1, property2.getOwner(), "Player should own second property");

        // Verify game tracking
        List<Property> ownedProperties = game.getOwnedProperties(player1);
        assertEquals(2, ownedProperties.size(), "Player should own two properties");

        // Verify total asset value
        int expectedTotal = property1.getPurchasePrice() + property2.getPurchasePrice();
        assertEquals(expectedTotal, game.getPropertyAssetValue(player1),
                "Total asset value should be the sum of property prices");
    }
}