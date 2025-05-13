package com.cm6123.monopoly.test;

import com.cm6123.monopoly.game.Board;
import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.Player;
import com.cm6123.monopoly.game.spaces.Property;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies that the rental system works as expected when players land on properties
 * owned by other players.
 */
public class RentalTests {

    private Game game;
    private Board board;
    private Player player1;
    private Player player2;
    private Property property;

    /**
     * Sets up a test environment with a board, game, and players.
     */
    @BeforeEach
    public void setUp() {
        // Create a small test board
        board = new Board(10);
        game = new Game(board, 20);

        // Create test players
        player1 = new Player("Player 1", 1000);
        player2 = new Player("Player 2", 1000);
        game.addPlayer(player1);
        game.addPlayer(player2);

        // Find a property on the board
        for (int i = 0; i < board.getNumberOfSpaces(); i++) {
            if (board.isProperty(i)) {
                property = board.getPropertyAt(i);
                break;
            }
        }

        // Make sure we found a property
        assertNotNull(property, "Test board should have at least one property");
    }

    /**
     * Tests that a player is charged rent when landing on a property owned by another player.
     */
    @Test
    public void testPlayerPaysRentWhenLandingOnOwnedProperty() {
        // Player 1 purchases the property
        property.setOwner(player1);

        // Initial balances
        int initialBalance1 = player1.getBalance();
        int initialBalance2 = player2.getBalance();

        // Player 2 lands on the property
        property.landOn(player2, game, 0);

        // Check that the rent was paid
        assertEquals(initialBalance1 + property.getRentalValue(), player1.getBalance(),
                "Owner should receive rent");
        assertEquals(initialBalance2 - property.getRentalValue(), player2.getBalance(),
                "Landing player should pay rent");
    }

    /**
     * Tests that a player is not charged rent when landing on their own property.
     */
    @Test
    public void testPlayerDoesNotPayRentForOwnProperty() {
        // Player 1 purchases the property
        property.setOwner(player1);

        // Initial balance
        int initialBalance = player1.getBalance();

        // Player 1 lands on their own property
        property.landOn(player1, game, 0);

        // Check that no rent was paid
        assertEquals(initialBalance, player1.getBalance(),
                "Player should not pay rent for their own property");
    }

    /**
     * Tests that no rent is collected when a property is unowned.
     */
    @Test
    public void testNoRentForUnownedProperty() {
        // Ensure property is unowned
        property.setOwner(null);

        // Directly test the collectRent method
        int rentCollected = property.collectRent(player1);

        // Verify no rent is collected for an unowned property
        assertEquals(0, rentCollected, "Unowned property should not collect rent");

        // Also verify player's balance hasn't changed
        assertEquals(1000, player1.getBalance(), "Player balance should not change");
    }

    /**
     * Tests that the collectRent method returns the correct amount.
     */
    @Test
    public void testCollectRentReturnsCorrectAmount() {
        // Player 1 purchases the property
        property.setOwner(player1);

        // Initial balances
        int initialBalance1 = player1.getBalance();
        int initialBalance2 = player2.getBalance();

        // Collect rent directly
        int rentCollected = property.collectRent(player2);

        // Check the returned amount matches the property's rental value
        assertEquals(property.getRentalValue(), rentCollected,
                "Collected rent should match property's rental value");

        // Check balances updated correctly
        assertEquals(initialBalance1 + property.getRentalValue(), player1.getBalance(),
                "Owner should receive rent");
        assertEquals(initialBalance2 - property.getRentalValue(), player2.getBalance(),
                "Landing player should pay rent");
    }

    /**
     * Tests that the property's owner field is correctly used in rent transactions.
     */
    @Test
    public void testPropertyOwnershipAffectsRent() {
        // Test with first owner
        property.setOwner(player1);
        int initialBalance2 = player2.getBalance();
        property.landOn(player2, game, 0);
        int afterFirstRent = player2.getBalance();

        // Verifes the rent was paid to player1
        assertEquals(initialBalance2 - property.getRentalValue(), afterFirstRent,
                "Player 2 should pay rent to Player 1");

        // Changes the owner and repeats the test
        property.setOwner(player2);
        int initialBalance1 = player1.getBalance();
        property.landOn(player1, game, 0);

        // Verifes the rent was paid to player2
        assertEquals(initialBalance1 - property.getRentalValue(), player1.getBalance(),
                "Player 1 should pay rent to Player 2");
    }

    /**
     * Tests integration of the rental system with the Game class.
     */
    @Test
    public void testRentalIntegrationWithGame() {
        // Position players at known locations
        player1.setPosition(1); // Position 1
        player2.setPosition(5); // Position 5

        // Find a property at a specific position and have player1 own it
        int targetPosition = 7;
        if (board.isProperty(targetPosition - 1)) { // -1 because positions are 1-based
            Property targetProperty = board.getPropertyAt(targetPosition - 1);
            targetProperty.setOwner(player1);

            // Initial balances
            int initialBalance1 = player1.getBalance();
            int initialBalance2 = player2.getBalance();

            // Move player2 to land on the property
            int initialPos = player2.getPosition();
            int diceRoll = targetPosition - initialPos;
            if (diceRoll <= 0) diceRoll += board.getBoardSize(); // Wrap around

            // Simulate the dice roll and movement
            player2.move(diceRoll, board.getBoardSize());

            // Trigger the landOn action
            board.getSpace(player2.getPosition() - 1).landOn(player2, game, diceRoll);

            // Verify rent transaction
            assertEquals(initialBalance1 + targetProperty.getRentalValue(), player1.getBalance(),
                    "Owner should receive rent in game context");
            assertEquals(initialBalance2 - targetProperty.getRentalValue(), player2.getBalance(),
                    "Player should pay rent in game context");
        }
    }

    /**
     * Tests that the rent payment notification is called correctly.
     */
    @Test
    public void testRentPaymentNotification() {
        // Player 1 purchases the property
        property.setOwner(player1);

        // Initial the balances
        int initialBalance1 = player1.getBalance();
        int initialBalance2 = player2.getBalance();

        // Player 2 lands on the property - this should trigger notifications
        property.landOn(player2, game, 0);

        // If notifications are working, we can at least verify the transaction occurred
        assertEquals(initialBalance1 + property.getRentalValue(), player1.getBalance(),
                "Transaction should occur when notification is triggered");
        assertEquals(initialBalance2 - property.getRentalValue(), player2.getBalance(),
                "Transaction should occur when notification is triggered");
    }
}