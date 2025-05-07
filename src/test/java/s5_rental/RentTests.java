package com.cm6123.monopoly.s5_rental;

import com.cm6123.monopoly.game.Board;
import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.Player;
import com.cm6123.monopoly.game.spaces.Property;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RentalTest {
    private Game game;
    private Board board;
    private Player owner;
    private Player renter;
    private Property property;
    private static final int INITIAL_BALANCE = 1000;
    private static final int PROPERTY_PRICE = 200;
    private static final int PROPERTY_RENT = 20;

    @BeforeEach
    void setUp() {
        board = new Board(10);
        game = new Game(board, 20);
        owner = new Player("Owner", INITIAL_BALANCE);
        renter = new Player("Renter", INITIAL_BALANCE);

        game.addPlayer(owner);
        game.addPlayer(renter);

        board.createProperty(1, "Test Property", PROPERTY_PRICE, PROPERTY_RENT);
        property = (Property) board.getSpace(1);
    }

    @Test
    void testRentalTransaction() {
        game.handlePropertyPurchase(owner, property);
        int ownerInitialBalance = owner.getBalance();
        int renterInitialBalance = renter.getBalance();

        property.landOn(renter, game, 6);

        assertEquals(ownerInitialBalance + PROPERTY_RENT, owner.getBalance());
        assertEquals(renterInitialBalance - PROPERTY_RENT, renter.getBalance());
    }

    @Test
    void testPartialRentPayment() {
        game.handlePropertyPurchase(owner, property);
        renter.setBalance(PROPERTY_RENT / 2);
        int availableFunds = renter.getBalance();
        int ownerInitialBalance = owner.getBalance();

        property.landOn(renter, game, 6);

        assertEquals(0, renter.getBalance());
        assertEquals(ownerInitialBalance + availableFunds, owner.getBalance());
    }

    @Test
    void testPassGoRentalBonus() {
        board.createProperty(2, "Property 2", PROPERTY_PRICE, PROPERTY_RENT);
        Property property2 = (Property) board.getSpace(2);

        game.handlePropertyPurchase(owner, property);
        game.handlePropertyPurchase(owner, property2);

        int initialBalance = owner.getBalance();
        owner.passGo();

        int expectedRentalBonus = (int) (PROPERTY_RENT * 2 * 0.01);
        assertEquals(initialBalance + 200 + expectedRentalBonus, owner.getBalance());
    }

    @Test
    void testWinnerCalculationIncludesPropertyValues() {
        game.handlePropertyPurchase(owner, property);
        renter.setBalance(owner.getBalance() + 100);

        List<Player> winners = game.getWinners();
        assertEquals(1, winners.size());
        assertEquals(owner, winners.get(0));
    }

    @Test
    void testPropertyManagement() {
        game.handlePropertyPurchase(owner, property);

        assertEquals(1, owner.getOwnedProperties().size());
        assertTrue(owner.getOwnedProperties().contains(property));
        assertEquals(PROPERTY_RENT, owner.calculateTotalRentalIncome());
        assertEquals(PROPERTY_PRICE, owner.calculateTotalPropertyValue());
    }
}