package com.cm6123.monopoly.s1_navigation;

import com.cm6123.monopoly.game.Board;
import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.Player;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

class GameAdditionalTests {

    @Test
    void testGetWinnersWithEmptyPlayerList() {
        // Create a game with no players
        Board board = new Board(10);
        Game game = new Game(board, 5);

        // Test that getWinners returns empty list when no players
        assertTrue(game.getWinners().isEmpty());
    }

    @Test
    void testGetWinnersWithTiedPlayers() {
        Board board = new Board(10);
        Game game = new Game(board, 5);

        // Add two players with the same balance
        Player player1 = new Player("Player 1", 1000);
        Player player2 = new Player("Player 2", 1000);
        game.addPlayer(player1);
        game.addPlayer(player2);

        // Get winners
        List<Player> winners = game.getWinners();

        // Should have two winners
        assertEquals(2, winners.size());
        assertTrue(winners.contains(player1));
        assertTrue(winners.contains(player2));
    }

    @Test
    void testGetWinnersSingleWinner() {
        Board board = new Board(10);
        Game game = new Game(board, 5);

        // Add two players with different balances
        Player player1 = new Player("Player 1", 1000);
        Player player2 = new Player("Player 2", 500);
        game.addPlayer(player1);
        game.addPlayer(player2);

        // Get winners
        List<Player> winners = game.getWinners();

        // Should have one winner
        assertEquals(1, winners.size());
        assertEquals(player1, winners.get(0));
    }

    @Test
    void testGetBoard() {
        // Create a board with specific size
        Board board = new Board(15);
        Game game = new Game(board, 5);

        // Test that getBoard returns the same board instance
        assertSame(board, game.getBoard());

        // Also verify the board properties
        assertEquals(15, game.getBoard().getNumberOfSpaces());
    }
}