package com.cm6123.monopoly.game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {
    private Game game;
    private Board board;
    private Player player1;
    private Player player2;
    private static final int BOARD_SIZE = 10;
    private static final int MAX_ROUNDS = 20;
    private static final int INITIAL_BALANCE = 1000;

    @BeforeEach
    void setUp() {
        board = new Board(BOARD_SIZE);
        game = new Game(board, MAX_ROUNDS);
        player1 = new Player("Player 1", INITIAL_BALANCE);
        player2 = new Player("Player 2", INITIAL_BALANCE);
        game.addPlayer(player1);
        game.addPlayer(player2);
    }

    @Test
    void testInitialGameState() {
        assertEquals(2, game.getPlayers().size());
        assertEquals(0, player1.getPosition());
        assertEquals(0, player2.getPosition());
        assertEquals(INITIAL_BALANCE, player1.getBalance());
        assertEquals(INITIAL_BALANCE, player2.getBalance());
        assertEquals(1, game.getRound());
        assertFalse(game.isGameEnded());
    }

    @Test
    void testMaxPlayersLimit() {
        // Add 8 more players (already have 2)
        for (int i = 3; i <= 10; i++) {
            game.addPlayer(new Player("Player " + i, INITIAL_BALANCE));
        }
        // Try to add one more player
        assertThrows(IllegalStateException.class,
                () -> game.addPlayer(new Player("Player 11", INITIAL_BALANCE)));
    }

    @Test
    void testPassingHomeIncreasesBalance() {
        player1.setPosition(BOARD_SIZE - 2);
        game.playRound(); // This should make player pass Home
        assertTrue(player1.getBalance() > INITIAL_BALANCE);
    }

    @Test
    void testGameEndsAfterMaxRounds() {
        // Play through all rounds
        for (int i = 0; i < MAX_ROUNDS; i++) {
            game.playRound();
        }
        assertTrue(game.isGameEnded());
    }

//    @Test
//    void testTieHandling() {
//        player1.setBalance(2000);
//        player2.setBalance(2000);
//        for (int i = 0; i < MAX_ROUNDS; i++) { // Play all rounds to end game
//            game.playRound();
//        }
//        List<Player> winners = game.getWinners();
//        assertEquals(2, winners.size());
//        assertTrue(winners.contains(player1));
//        assertTrue(winners.contains(player2));
//    }

    @Test
    void testClearWinner() {
        player1.setBalance(2000);
        player2.setBalance(1000);
        for (int i = 0; i < MAX_ROUNDS; i++) { // Play all rounds to end game
            game.playRound();
        }
        List<Player> winners = game.getWinners();
        assertEquals(1, winners.size());
        assertEquals(player1, winners.get(0));
    }

    @Test
    void testPlayRoundUpdatesBothPlayers() {
        int player1StartPos = player1.getPosition();
        int player2StartPos = player2.getPosition();
        game.playRound();
        // At least one player should have moved
        assertTrue(player1.getPosition() != player1StartPos ||
                player2.getPosition() != player2StartPos);
    }

    @Test
    void testRoundIncrement() {
        int initialRound = game.getRound();
        game.playRound();
        assertEquals(initialRound + 1, game.getRound());
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 5, 10})
    void testValidNumberOfPlayers(int numPlayers) {
        Game newGame = new Game(board, MAX_ROUNDS);
        for (int i = 1; i <= numPlayers; i++) {
            newGame.addPlayer(new Player("Player " + i, INITIAL_BALANCE));
        }
        assertEquals(numPlayers, newGame.getPlayers().size());
    }

    @Test
    void testPlayerListImmutability() {
        List<Player> players = game.getPlayers();
        players.clear(); // Try to modify the returned list
        assertEquals(2, game.getPlayers().size()); // Original list should be unchanged
    }
}