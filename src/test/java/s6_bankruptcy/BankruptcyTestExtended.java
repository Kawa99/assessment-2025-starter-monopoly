package com.cm6123.monopoly.s6_bankruptcy;

import com.cm6123.monopoly.game.*;
import com.cm6123.monopoly.game.spaces.Property;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BankruptcyTestExtended {
    private Game game;
    private Board board;
    private Player player;

    @BeforeEach
    void setUp() {
        board = new Board(10);
        game = new Game(board, 20);
        player = new Player("Test Player", 1000);
    }

    @Test
    void testCurrentPlayerIndexReset() {
        // Setup: Add two players
        Player player1 = new Player("Player 1", 1000);
        Player player2 = new Player("Player 2", 1000);
        game.addPlayer(player1);
        game.addPlayer(player2);

        // Set the currentPlayerIndex to an invalid value using reflection
        try {
            java.lang.reflect.Field field = Game.class.getDeclaredField("currentPlayerIndex");
            field.setAccessible(true);
            field.set(game, 5); // Set to value higher than player count

            // Play round - this should adjust the currentPlayerIndex
            game.playRound();

            // Get the currentPlayerIndex value after adjustment
            int adjustedIndex = field.getInt(game);

            // Assert index was reset to valid value
            assertTrue(adjustedIndex < game.getPlayers().size(),
                    "currentPlayerIndex should be reset to a valid value");
        } catch (Exception e) {
            fail("Failed to set or get currentPlayerIndex via reflection: " + e.getMessage());
        }
    }

    @Test
    void testGameEndsWhenReachingMaxRounds() {
        // Add players
        game.addPlayer(new Player("Player 1", 1000));
        game.addPlayer(new Player("Player 2", 1000));

        // Set round to max
        try {
            java.lang.reflect.Field field = Game.class.getDeclaredField("round");
            field.setAccessible(true);
            field.set(game, 20); // Set to max rounds

            // Play round
            boolean gameRunning = game.playRound();

            // Assert game ends
            assertFalse(gameRunning, "Game should end when reaching max rounds");
            assertTrue(game.isGameEnded(), "Game should be marked as ended");
        } catch (Exception e) {
            fail("Failed to set round count via reflection: " + e.getMessage());
        }
    }

    @Test
    void testGameEndsWhenOnlyOnePlayerRemains() {
        // Add two players
        Player player1 = new Player("Player 1", 1000);
        Player player2 = new Player("Player 2", -100);
        game.addPlayer(player1);
        game.addPlayer(player2);

        // Make second player bankrupt
        player2.setBankrupt(true);

        // Play round - should remove bankrupt player and end game
        boolean gameRunning = game.playRound();

        // Assert game ends with one player
        assertFalse(gameRunning, "Game should end when only one player remains");
        assertTrue(game.isGameEnded(), "Game should be marked as ended");
        assertEquals(1, game.getWinners().size(), "There should be one winner");
        assertEquals(player1, game.getWinners().get(0), "Player 1 should be the winner");
    }

    @Test
    void testSkippedTurnsAreHandledCorrectly() {
        // Add minimum required players (2)
        Player player1 = new Player("Player 1", 1000);
        Player player2 = new Player("Player 2", 1000); // Need second player
        game.addPlayer(player1);
        game.addPlayer(player2);

        // Set turns to skip for player1
        player1.setTurnsToSkip(2);

        // Record initial positions
        int player1InitialPosition = player1.getPosition();
        int player2InitialPosition = player2.getPosition();

        // Play a round - player1 should skip, player2 should move
        game.playRound();

        // Check player1's turns to skip was decremented
        assertEquals(1, player1.getTurnsToSkip(), "Player1's turns to skip should be decremented");

        // Player1 should not have moved (position unchanged)
        assertEquals(player1InitialPosition, player1.getPosition(),
                "Player1 shouldn't move while skipping turns");

        // Player2 should have moved (position changed)
        assertNotEquals(player2InitialPosition, player2.getPosition(),
                "Player2 should have moved during their turn");

        // Play another round
        player2InitialPosition = player2.getPosition(); // Update for next comparison
        game.playRound();

        // Player1's skip counter should now be zero
        assertEquals(0, player1.getTurnsToSkip(), "Player1's turns to skip should be zero now");

        // Player1 still shouldn't have moved
        assertEquals(player1InitialPosition, player1.getPosition(),
                "Player1 shouldn't move while skipping turns");

        // Player2 should have moved again
        assertNotEquals(player2InitialPosition, player2.getPosition(),
                "Player2 should have moved again");

        // Play one more round - both players should move now
        player1InitialPosition = player1.getPosition(); // Update for next comparison
        player2InitialPosition = player2.getPosition();
        game.playRound();

        // Both players' positions should have changed
        assertNotEquals(player1InitialPosition, player1.getPosition(),
                "Player1 should have moved after skip turns ended");
        assertNotEquals(player2InitialPosition, player2.getPosition(),
                "Player2 should have moved again");
    }
}