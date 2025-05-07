package com.cm6123.monopoly.s6_bankruptcy;

import com.cm6123.monopoly.game.*;
import com.cm6123.monopoly.game.spaces.Property;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BankruptcyTest {
    private Game game;
    private Board board;
    private Player player;
    private static final int INITIAL_BALANCE = 1000;

    @BeforeEach
    void setUp() {
        board = new Board(10);
        game = new Game(board, 20);
        player = new Player("Test Player", INITIAL_BALANCE);
        game.addPlayer(player);

        // Create some properties
        board.createProperty(1, "Property 1", 200, 20);
        board.createProperty(2, "Property 2", 300, 30);
        board.createProperty(3, "Property 3", 400, 40);
    }

    @Test
    void testPropertySaleOrder() {
        Property prop1 = (Property) board.getSpace(1);
        Property prop2 = (Property) board.getSpace(2);
        Property prop3 = (Property) board.getSpace(3);

        // Give player all properties
        game.handlePropertyPurchase(player, prop1);
        game.handlePropertyPurchase(player, prop2);
        game.handlePropertyPurchase(player, prop3);

        // Set negative balance
        player.setBalance(-100);

        // Handle negative balance
        player.handleNegativeBalance();

        // Verify lowest price property was sold first
        assertFalse(player.getOwnedProperties().contains(prop1));
        assertTrue(player.getOwnedProperties().contains(prop2));
        assertTrue(player.getOwnedProperties().contains(prop3));
        assertTrue(player.getBalance() >= 0);
    }

    // In BankruptcyTest.java
    @Test
    void testPartialRentPayment() {
        Player owner = new Player("Owner", INITIAL_BALANCE);
        game.addPlayer(owner);

        Property property = (Property) board.getSpace(1);
        // Set fixed rental value for test consistency
        property = new Property("Test Property", 200, 20); // price: 200, rent: 20
        board.createProperty(1, "Test Property", 200, 20);
        game.handlePropertyPurchase(owner, property);

        // Set player balance lower than rent
        player.setBalance(10);
        int ownerInitialBalance = owner.getBalance();

        // Land on property
        property.landOn(player, game, 0);

        // Verify partial payment
        assertEquals(0, player.getBalance(), "Player should have zero balance after partial payment");
        assertEquals(ownerInitialBalance + 10, owner.getBalance(), "Owner should receive partial payment");
        assertTrue(player.isBankrupt(), "Player should be bankrupt after failing to pay full rent");
    }

    @Test
    void testBankruptcyAfterSellingAll() {
        Board board = new Board(10);
        Game game = new Game(board, 20);

        // Create TWO players for a realistic game scenario
        Player player1 = new Player("Player 1", 1000);
        Player player2 = new Player("Player 2", 1000);
        game.addPlayer(player1);
        game.addPlayer(player2);

        // Create and purchase property
        board.createProperty(1, "Test Property", 200, 20);
        Property property = (Property) board.getSpace(1);
        game.handlePropertyPurchase(player1, property);

        // Set player2 as bankrupt
        player2.setBalance(-1000);
        player2.handleNegativeBalance();
        assertTrue(player2.isBankrupt(), "Player should be bankrupt");

        // Play a round
        game.playRound();

        // Verify player2 was removed
        assertEquals(1, game.getPlayers().size());
        assertTrue(game.getPlayers().contains(player1));
        assertFalse(game.getPlayers().contains(player2));
    }
}