package com.cm6123.monopoly.game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {
    private Player player;
    private static final String PLAYER_NAME = "Test Player";
    private static final int INITIAL_BALANCE = 1000;
    private static final int BOARD_SIZE = 10;

    @BeforeEach
    void setUp() {
        player = new Player(PLAYER_NAME, INITIAL_BALANCE);
    }

    @Test
    void testPlayerInitialization() {
        assertEquals(PLAYER_NAME, player.getName());
        assertEquals(INITIAL_BALANCE, player.getBalance());
        assertEquals(0, player.getPosition());
    }

    @Test
    void testSetBalance() {
        int newBalance = 500;
        player.setBalance(newBalance);
        assertEquals(newBalance, player.getBalance());
    }

    @Test
    void testSetPosition() {
        int newPosition = 5;
        player.setPosition(newPosition);
        assertEquals(newPosition, player.getPosition());
    }

    @Test
    void testMove() {
        int spaces = 3;
        boolean passedHome = player.move(spaces, BOARD_SIZE);
        assertEquals(3, player.getPosition());
        assertFalse(passedHome);
    }

    @Test
    void testMovePassingHome() {
        player.setPosition(8);
        boolean passedHome = player.move(4, BOARD_SIZE);
        assertEquals(2, player.getPosition());
        assertTrue(passedHome);
    }

    @Test
    void testPassGo() {
        int initialBalance = player.getBalance();
        player.passGo();
        assertEquals(initialBalance + 200, player.getBalance());
    }

    @Test
    void testBankruptcy() {
        player.setBalance(0);
        assertTrue(player.isBankrupt());
        player.setBalance(-1);
        assertTrue(player.isBankrupt());
        player.setBalance(1);
        assertFalse(player.isBankrupt());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 5, 9})
    void testValidMoves(int spaces) {
        boolean passedHome = player.move(spaces, BOARD_SIZE);
        assertEquals(spaces, player.getPosition());
        assertFalse(passedHome);
    }

    @Test
    void testMoveWithWraparound() {
        int initialPosition = 8;
        player.setPosition(initialPosition);
        boolean passedHome = player.move(4, BOARD_SIZE);
        assertEquals(2, player.getPosition());
        assertTrue(passedHome);
    }

    @Test
    void testMultiplePassGo() {
        int initialBalance = player.getBalance();
        player.passGo();
        player.passGo();
        assertEquals(initialBalance + 400, player.getBalance());
    }

    @Test
    void testPositionWraparound() {
        player.setPosition(BOARD_SIZE - 1);
        player.move(1, BOARD_SIZE);
        assertEquals(0, player.getPosition());
    }

    @Test
    void testLargeMove() {
        player.setPosition(0);
        boolean passedHome = player.move(BOARD_SIZE + 5, BOARD_SIZE);
        assertEquals(5, player.getPosition());
        assertTrue(passedHome);
    }
}