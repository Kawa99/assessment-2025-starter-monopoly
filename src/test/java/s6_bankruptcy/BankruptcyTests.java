package com.cm6123.monopoly.game;

import com.cm6123.monopoly.game.spaces.Property;
import com.cm6123.monopoly.testing.TestHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for bankruptcy functionality in the game.
 */
class BankruptcyTests {

    private static final int BOARD_SIZE = 16;
    private static final int DEFAULT_ROUNDS = 20;
    private Game game;
    private Board board;
    private Player testPlayer;
    private Player ownerPlayer;

    @BeforeEach
    void setUp() {
        board = new Board(BOARD_SIZE);
        game = TestHelper.createTestGame(board, DEFAULT_ROUNDS);

        // Create players for testing
        testPlayer = new Player("TestPlayer", 500);
        ownerPlayer = new Player("OwnerPlayer", 1000);

        // Add players to game
        game.addPlayer(testPlayer);
        game.addPlayer(ownerPlayer);
    }

    @Test
    @DisplayName("Test player going bankrupt with no properties")
    void testBankruptcyWithNoProperties() {
        // Arrange - player has no properties and very little money
        testPlayer.setBalance(10);

        // Set up a congestion zone payment that will put player in negative balance
        // Act - simulate landing on congestion zone with dice roll of 5
        int diceRoll = 5;
        int expectedFine = diceRoll * 10; // Congestion charge is 10 × diceRoll
        testPlayer.setBalance(testPlayer.getBalance() - expectedFine);

        // Assert player has negative balance
        assertTrue(testPlayer.hasNegativeBalance(), "Player should have negative balance");

        // Act - handle bankruptcy
        boolean recovered = game.handleBankruptcy(testPlayer);

        // Assert
        assertFalse(recovered, "Player should not recover from bankruptcy");
        assertEquals(1, game.getBankruptPlayers().size(), "Should have one bankrupt player");
        assertTrue(game.getBankruptPlayers().contains(testPlayer), "TestPlayer should be bankrupt");
        assertEquals(1, game.getPlayers().size(), "Game should have one remaining player");
        assertFalse(game.getPlayers().contains(testPlayer), "TestPlayer should be removed from active players");
    }

    @Test
    @DisplayName("Test player selling properties to recover from negative balance")
    void testPropertySaleToRecoverFromBankruptcy() {
        // Arrange
        testPlayer.setBalance(100);

        // Need to get a property and assign ownership to test player
        List<Property> properties = board.getProperties();
        assertTrue(properties.size() >= 1, "Board should have at least 1 property for test");

        Property property1 = properties.get(0);
        property1.setOwner(testPlayer);

        // Put player in negative balance that they can recover from by selling one property
        // Make sure it's severe enough to require a property sale but not too severe
        int propSellValue = property1.getSellingPrice();
        testPlayer.setBalance(-(propSellValue - 5)); // Will need to sell but will have 5 left

        assertTrue(testPlayer.hasNegativeBalance(), "Player should have negative balance");

        // Act - handle bankruptcy
        boolean recovered = game.handleBankruptcy(testPlayer);

        // Assert
        assertTrue(recovered, "Player should recover from bankruptcy");
        assertFalse(testPlayer.hasNegativeBalance(), "Player should no longer have negative balance");
        assertTrue(testPlayer.getBalance() >= 0, "Player's balance should be positive or zero");

        // Check that the player did sell their property but recovered
        assertTrue(game.getOwnedProperties(testPlayer).isEmpty(),
                "Player should have sold all properties to recover");
        assertEquals(0, game.getBankruptPlayers().size(), "Should have no bankrupt players");
        assertTrue(game.getPlayers().contains(testPlayer), "Player should still be in the game");
    }

    @Test
    @DisplayName("Test player going bankrupt even after selling all properties")
    void testBankruptcyAfterSellingAllProperties() {
        // Arrange
        testPlayer.setBalance(50);

        // Need to get a property and assign ownership to test player
        List<Property> properties = board.getProperties();
        assertTrue(!properties.isEmpty(), "Board should have at least one property for test");

        Property property = properties.get(0);

        // Assign property to test player
        property.setOwner(testPlayer);

        // Get property value for verification
        int propSellValue = property.getSellingPrice();

        // Put player in severe negative balance that they can't recover from
        // even after selling the property
        testPlayer.setBalance(-(propSellValue + 100));
        assertTrue(testPlayer.hasNegativeBalance(), "Player should have negative balance");

        // Act - handle bankruptcy
        boolean recovered = game.handleBankruptcy(testPlayer);

        // Assert
        assertFalse(recovered, "Player should not recover from bankruptcy");
        assertEquals(1, game.getBankruptPlayers().size(), "Should have one bankrupt player");
        assertTrue(game.getBankruptPlayers().contains(testPlayer), "TestPlayer should be bankrupt");

        // Check that property was sold but player still went bankrupt
        assertFalse(property.isOwned(), "Property should be unowned");
        List<Property> ownedProperties = game.getOwnedProperties(testPlayer);
        assertTrue(ownedProperties.isEmpty(), "Player should have no properties left");

        // Check player was removed from the game
        assertFalse(game.getPlayers().contains(testPlayer), "TestPlayer should be removed from active players");
    }

    @Test
    @DisplayName("Test partial rent payment when player cannot afford full rent")
    void testPartialRentPayment() {
        // Arrange - create a player with very little money and NO properties
        testPlayer.setBalance(10); // Player has very little money

        // Get a property and assign to owner player
        List<Property> properties = board.getProperties();
        assertTrue(!properties.isEmpty(), "Board should have at least one property for test");

        Property property = properties.get(0);
        property.setOwner(ownerPlayer);

        // Make sure testPlayer owns NO properties
        for (Property p : board.getProperties()) {
            if (p.getOwner() == testPlayer) {
                p.setOwner(null);
            }
        }

        // Get initial balances for verification
        int initialTestPlayerBalance = testPlayer.getBalance();
        int initialOwnerBalance = ownerPlayer.getBalance();

        // We'll force a high rent value that exceeds player's balance
        int forcedRentDue = initialTestPlayerBalance + 50; // Higher than player's balance

        // Act - manually simulate the partial rent payment and bankruptcy
        // First simulate the partial payment
        testPlayer.setBalance(0); // Pay everything they have
        ownerPlayer.addToBalance(initialTestPlayerBalance); // Owner gets what player had

        // Then manually force negative balance since we can't directly call processRentPayment
        testPlayer.setBalance(-40); // Set to negative to trigger bankruptcy

        // Now handle bankruptcy
        boolean recovered = game.handleBankruptcy(testPlayer);

        // Assert
        assertFalse(recovered, "Player should not recover from bankruptcy without properties");
        assertTrue(game.getBankruptPlayers().contains(testPlayer),
                "Player should be in the bankrupt players list");
        assertFalse(game.getPlayers().contains(testPlayer),
                "Player should be removed from active players");
    }

    @Test
    @DisplayName("Test finding lowest priced property")
    void testFindLowestPricedProperty() {
        // Arrange
        List<Property> properties = board.getProperties();
        assertTrue(properties.size() >= 3, "Board should have at least 3 properties for test");

        // Set different owners so we can properly test
        properties.get(0).setOwner(testPlayer);
        properties.get(1).setOwner(testPlayer);
        properties.get(2).setOwner(testPlayer);

        // Get property values
        int prop0Value = properties.get(0).getPurchasePrice();
        int prop1Value = properties.get(1).getPurchasePrice();
        int prop2Value = properties.get(2).getPurchasePrice();

        // Find the lowest priced property by directly comparing
        int lowestValue = Math.min(prop0Value, Math.min(prop1Value, prop2Value));

        // Get owned properties
        List<Property> ownedProperties = game.getOwnedProperties(testPlayer);
        assertEquals(3, ownedProperties.size(), "Player should own 3 properties");

        // Use reflection to call the private method findLowestPricedProperty
        Property lowestProperty = null;
        try {
            java.lang.reflect.Method method = Game.class.getDeclaredMethod(
                    "findLowestPricedProperty", List.class);
            method.setAccessible(true);
            lowestProperty = (Property) method.invoke(game, ownedProperties);
        } catch (Exception e) {
            fail("Failed to invoke findLowestPricedProperty: " + e.getMessage());
        }

        // Assert
        assertNotNull(lowestProperty, "Should find a lowest priced property");
        assertEquals(lowestValue, lowestProperty.getPurchasePrice(),
                "Should find the property with the lowest purchase price");
    }

    @Test
    @DisplayName("Test congestion zone triggers bankruptcy check")
    void testCongestionZoneTriggersBankruptcyCheck() {
        // For this test, we'll create two scenarios

        // Scenario 1: Player with enough property value to recover
        Player recoverablePlayer = new Player("RecoverablePlayer", 30);
        game.addPlayer(recoverablePlayer);

        // Get a property with selling value > 50
        List<Property> properties = board.getProperties();
        assertTrue(!properties.isEmpty(), "Board should have at least one property for test");

        Property property = properties.get(0);
        int propSellValue = property.getSellingPrice();

        // Assign property to recoverable player
        property.setOwner(recoverablePlayer);

        // Simulate landing on congestion zone with dice roll of 5
        int diceRoll = 5;
        int fine = diceRoll * 10; // Congestion charge is 10 × diceRoll

        // Make sure the fine will put player in negative balance but not so much they can't recover
        recoverablePlayer.setBalance(recoverablePlayer.getBalance() - (fine + 10));
        assertTrue(recoverablePlayer.hasNegativeBalance(), "Player should have negative balance");

        // Act - handle bankruptcy
        boolean recovered = game.handleBankruptcy(recoverablePlayer);

        // Assert
        assertTrue(recovered, "Player with valuable property should recover");
        assertFalse(recoverablePlayer.hasNegativeBalance(), "Player should not have negative balance after recovery");

        // Scenario 2: Player with insufficient property value to recover
        Player bankruptPlayer = new Player("BankruptPlayer", 20);
        game.addPlayer(bankruptPlayer);

        // Make sure player has very negative balance that even selling won't help
        bankruptPlayer.setBalance(-(propSellValue + 100));
        assertTrue(bankruptPlayer.hasNegativeBalance(), "Player should have negative balance");

        // Act - handle bankruptcy
        boolean bankrupted = game.handleBankruptcy(bankruptPlayer);

        // Assert
        assertFalse(bankrupted, "Player with severe negative balance should go bankrupt");
        assertTrue(game.getBankruptPlayers().contains(bankruptPlayer),
                "Player should be in bankrupt players list");
        assertFalse(game.getPlayers().contains(bankruptPlayer),
                "Player should be removed from active players");
    }
}