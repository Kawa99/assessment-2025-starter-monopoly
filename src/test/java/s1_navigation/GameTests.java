package com.cm6123.monopoly.game;

import com.cm6123.monopoly.testing.TestHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for Game implementation.
 */
class GameTests {

    private static final int BOARD_SIZE = 16;
    private static final int DEFAULT_ROUNDS = 20;
    private static final int STARTING_BALANCE = 1000;
    private Game game;
    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board(BOARD_SIZE);
        game = TestHelper.createTestGame(board, DEFAULT_ROUNDS);
    }

    @Test
    @DisplayName("Test game creation with valid parameters")
    void testGameCreation() {
        // Assert
        assertNotNull(game, "Game should be created successfully");
        assertEquals(0, game.getPlayers().size(),
                "New game should have no players");
        assertFalse(game.isGameEnded(),
                "New game should not be ended");
        assertEquals(0, game.getRound(),
                "New game should start at round 0");
    }

    @Test
    @DisplayName("Test adding players to the game")
    void testAddPlayer() {
        // Arrange
        Player player1 = new Player("Player1", STARTING_BALANCE);
        Player player2 = new Player("Player2", STARTING_BALANCE);

        // Act
        game.addPlayer(player1);
        game.addPlayer(player2);

        // Assert
        List<Player> players = game.getPlayers();
        assertEquals(2, players.size(),
                "Game should have two players");
        assertTrue(players.contains(player1),
                "Game should contain player1");
        assertTrue(players.contains(player2),
                "Game should contain player2");
    }

    @Test
    @DisplayName("Test maximum players limit")
    void testMaxPlayers() {
        // Arrange
        for (int i = 1; i <= 10; i++) {
            game.addPlayer(new Player("Player" + i, STARTING_BALANCE));
        }

        // Assert
        assertThrows(IllegalStateException.class,
                () -> game.addPlayer(new Player("Player11", STARTING_BALANCE)),
                "Adding more than 10 players should throw IllegalStateException");
    }

    @Test
    @DisplayName("Test playing a single round")
    void testPlayRound() {
        // Arrange
        Player player1 = new Player("Player1", STARTING_BALANCE);
        Player player2 = new Player("Player2", STARTING_BALANCE);
        game.addPlayer(player1);
        game.addPlayer(player2);

        // Act
        boolean roundResult = game.playRound();

        // Assert
        assertTrue(roundResult, "First round should return true");
        assertEquals(1, game.getRound(),
                "Round number should be incremented");

        // Verify dice rolls were recorded
        assertTrue(game.getLastRoll1(player1) >= 1 && game.getLastRoll1(player1) <= 6,
                "Player1's first die roll should be between 1 and 6");
        assertTrue(game.getLastRoll2(player1) >= 1 && game.getLastRoll2(player1) <= 6,
                "Player1's second die roll should be between 1 and 6");
    }

    @Test
    @DisplayName("Test game end conditions")
    void testGameEnd() {
        // Arrange
        Player player1 = new Player("Player1", STARTING_BALANCE);
        Player player2 = new Player("Player2", STARTING_BALANCE);  // Add second player
        game.addPlayer(player1);
        game.addPlayer(player2);  // Required minimum players

        // Act - play all rounds
        for (int i = 0; i < DEFAULT_ROUNDS; i++) {
            game.playRound();
        }
        boolean shouldEnd = game.playRound();

        // Assert
        assertFalse(shouldEnd, "Game should end after maximum rounds");
        assertTrue(game.isGameEnded(), "Game should be marked as ended");
    }

    @Test
    @DisplayName("Test winner determination logic")
    void testWinnerDetermination() {
        // Arrange
        Player player1 = new Player("Player1", STARTING_BALANCE);
        Player player2 = new Player("Player2", STARTING_BALANCE);
        game.addPlayer(player1);
        game.addPlayer(player2);

        // Act - give player1 more money
        player1.setBalance(STARTING_BALANCE + 500);
        List<Player> winners = game.getWinners();

        // Assert
        assertEquals(1, winners.size(),
                "Should have single winner");
        assertEquals(player1, winners.get(0),
                "Player with highest balance should win");
    }

    @Test
    @DisplayName("Test single winner scenario")
    void testSingleWinner() {
        // Arrange
        Player player1 = new Player("Player1", 1500);
        Player player2 = new Player("Player2", 1000);
        Player player3 = new Player("Player3", 800);
        game.addPlayer(player1);
        game.addPlayer(player2);
        game.addPlayer(player3);

        // Act
        List<Player> winners = game.getWinners();

        // Assert
        assertEquals(1, winners.size(),
                "Should have exactly one winner");
        assertEquals(player1, winners.get(0),
                "Player with highest balance should be the winner");
    }

    @Test
    @DisplayName("Test tied winners scenario")
    void testTiedWinners() {
        // Arrange
        Player player1 = new Player("Player1", 1000);
        Player player2 = new Player("Player2", 1000);
        Player player3 = new Player("Player3", 800);
        game.addPlayer(player1);
        game.addPlayer(player2);
        game.addPlayer(player3);

        // Act
        List<Player> winners = game.getWinners();

        // Assert
        assertEquals(2, winners.size(),
                "Should have two winners");
        assertTrue(winners.contains(player1),
                "Player1 should be in winners");
        assertTrue(winners.contains(player2),
                "Player2 should be in winners");
    }

    @Test
    @DisplayName("Test dice rolls are recorded")
    void testDiceRolls() {
        // Arrange
        Player player1 = new Player("Player1", STARTING_BALANCE);
        Player player2 = new Player("Player2", STARTING_BALANCE);  // Add second player
        game.addPlayer(player1);
        game.addPlayer(player2);  // Required minimum players

        // Act
        game.playRound();

        // Assert
        int roll1 = game.getLastRoll1(player1);
        int roll2 = game.getLastRoll2(player1);

        assertTrue(roll1 >= 1 && roll1 <= 6,
                "First die roll should be between 1 and 6");
        assertTrue(roll2 >= 1 && roll2 <= 6,
                "Second die roll should be between 1 and 6");
    }

    @Test
    @DisplayName("Test player turns order")
    void testPlayerTurns() {
        // Arrange
        Player player1 = new Player("Player1", STARTING_BALANCE);
        Player player2 = new Player("Player2", STARTING_BALANCE);
        game.addPlayer(player1);
        game.addPlayer(player2);

        // Act - record initial positions
        int player1InitialPosition = player1.getPosition();
        int player2InitialPosition = player2.getPosition();

        game.playRound();

        // Assert
        assertNotEquals(player1InitialPosition, player1.getPosition(),
                "Player1's position should change after their turn");
        assertNotEquals(player2InitialPosition, player2.getPosition(),
                "Player2's position should change after their turn");
    }

    @Test
    @DisplayName("Test game with minimum required players")
    void testMinimumPlayers() {
        // Arrange
        game.addPlayer(new Player("Player1", STARTING_BALANCE));

        // Assert
        assertThrows(IllegalStateException.class,
                () -> game.playRound(),
                "Game should not start with fewer than 2 players");
    }

    @Test
    @DisplayName("Test passing Home gives correct wage")
    void testPassingHomeWage() {
        // Arrange
        Player player = new Player("Player1", STARTING_BALANCE);
        game.addPlayer(player);
        game.addPlayer(new Player("Player2", STARTING_BALANCE));

        // Position player one space before Home
        player.setPosition(BOARD_SIZE);  // Last space
        int initialBalance = player.getBalance();

        // Act - move enough spaces to pass Home
        boolean passedHome = player.move(1, BOARD_SIZE);
        if (passedHome) {
            player.passGo();
        }

        // Assert
        assertEquals(initialBalance + 200, player.getBalance(),
                "Player should receive £200 for passing Home");
    }

    @Test
    @DisplayName("Test player landing exactly on Home space")
    void testLandingExactlyOnHome() {
        // Arrange
        Player player1 = new Player("Player1", 1000);
        Player player2 = new Player("Player2", 1000);
        game.addPlayer(player1);
        game.addPlayer(player2);

        // Act - directly test the move logic
        player1.setPosition(BOARD_SIZE);  // Last space
        int initialBalance = player1.getBalance();
        boolean passedHome = player1.move(1, BOARD_SIZE);  // Move exactly to Home

        if (passedHome) {
            player1.passGo();
        }

        // Assert
        assertEquals(1, player1.getPosition(), "Player should be on Home space");
        assertEquals(initialBalance + 200, player1.getBalance(),
                "Player should receive wage for landing on Home");
    }

    @Test
    @DisplayName("Test multiple players passing Home in same round")
    void testMultiplePlayersPassingHome() {
        // Arrange
        Player player1 = new Player("Player1", 1000);
        Player player2 = new Player("Player2", 1000);
        game.addPlayer(player1);
        game.addPlayer(player2);
        player1.setPosition(15);  // One space before Home
        player2.setPosition(15);  // One space before Home

        // Act
        int initialBalance1 = player1.getBalance();
        int initialBalance2 = player2.getBalance();
        game.playRound();

        // Assert
        assertTrue(player1.getBalance() > initialBalance1,
                "Player1 should receive wage");
        assertTrue(player2.getBalance() > initialBalance2,
                "Player2 should receive wage");
    }

    @Test
    @DisplayName("Test game ends when maximum rounds reached")
    void testGameEndsAtMaxRounds() {
        // Arrange
        Player player1 = new Player("Player1", 1000);
        Player player2 = new Player("Player2", 1000);
        game.addPlayer(player1);
        game.addPlayer(player2);

        // Act - play all rounds
        for (int i = 0; i < DEFAULT_ROUNDS; i++) {
            assertTrue(game.playRound(), "Game should continue for rounds up to maxRounds");
        }

        // Play one more round - this should end the game
        assertFalse(game.playRound(), "Game should end after maxRounds");
        assertTrue(game.isGameEnded(), "Game should be marked as ended");
        assertEquals(DEFAULT_ROUNDS + 1, game.getRound(), "Round should be maxRounds + 1");
    }

    @Test
    @DisplayName("Test round number increases correctly")
    void testRoundNumberProgression() {
        // Arrange
        Player player1 = new Player("Player1", 1000);
        Player player2 = new Player("Player2", 1000);
        game.addPlayer(player1);
        game.addPlayer(player2);

        // Act & Assert
        assertEquals(0, game.getRound(), "Initial round should be 0");

        game.playRound();
        assertEquals(1, game.getRound(), "Round should be 1 after first round");

        game.playRound();
        assertEquals(2, game.getRound(), "Round should be 2 after second round");
    }

    @Test
    @DisplayName("Test game state after ending")
    void testGameStateAfterEnding() {
        // Arrange
        Player player1 = new Player("Player1", 1000);
        Player player2 = new Player("Player2", 1000);
        game.addPlayer(player1);
        game.addPlayer(player2);

        // Act - play exactly maxRounds
        for (int i = 0; i < DEFAULT_ROUNDS; i++) {
            assertTrue(game.playRound(), "Game should continue for normal rounds");
        }

        // Play one more round to trigger end
        assertFalse(game.playRound(), "Game should end after maxRounds");

        // Assert
        assertTrue(game.isGameEnded(), "Game should be ended");
        assertEquals(DEFAULT_ROUNDS + 1, game.getRound(),
                "Round count should be one more than maximum");
    }

    @Test
    @DisplayName("Test winners with no players")
    void testWinnersNoPlayers() {
        // Act
        List<Player> winners = game.getWinners();

        // Assert
        assertTrue(winners.isEmpty(), "Winners list should be empty with no players");
    }

    @Test
    @DisplayName("Test winners with single player")
    void testWinnersSinglePlayer() {
        // Arrange
        Player player = new Player("Player1", 1000);
        game.addPlayer(player);

        // Act
        List<Player> winners = game.getWinners();

        // Assert
        assertEquals(1, winners.size(), "Should have single winner");
        assertEquals(player, winners.get(0), "Single player should be winner");
    }

    @Test
    @DisplayName("Test multiple winners with tied balances")
    void testMultipleWinnersTie() {
        // Arrange
        Player player1 = new Player("Player1", 1000);
        Player player2 = new Player("Player2", 1000);
        Player player3 = new Player("Player3", 800);
        game.addPlayer(player1);
        game.addPlayer(player2);
        game.addPlayer(player3);

        // Act
        List<Player> winners = game.getWinners();

        // Assert
        assertEquals(2, winners.size(), "Should have two winners");
        assertTrue(winners.contains(player1), "Player1 should be in winners");
        assertTrue(winners.contains(player2), "Player2 should be in winners");
        assertFalse(winners.contains(player3), "Player3 should not be in winners");
    }

    @Test
    @DisplayName("Test getting game board")
    void testGetBoard() {
        // Arrange
        Board board = new Board(16);
        Game testGame = new Game(board, 20);

        // Act & Assert
        assertSame(board, testGame.getBoard(),
                "getBoard should return the same board instance");
        assertEquals(16, testGame.getBoard().getBoardSize(),
                "Board should maintain its size");
    }

    @Test
    @DisplayName("Test game ends when manually ended")
    void testGameEndsWhenGameEndedFlagSet() {
        // Arrange
        Player player1 = new Player("Player1", 1000);
        Player player2 = new Player("Player2", 1000);
        game.addPlayer(player1);
        game.addPlayer(player2);

        // Act - play a round normally
        assertTrue(game.playRound(), "Game should continue normally");

        // Force game to end via private method using reflection
        try {
            java.lang.reflect.Method endGameMethod =
                    Game.class.getDeclaredMethod("endGame");
            endGameMethod.setAccessible(true);
            endGameMethod.invoke(game);
        } catch (Exception e) {
            fail("Failed to invoke endGame method: " + e.getMessage());
        }

        // Assert
        assertTrue(game.isGameEnded(), "Game should be marked as ended");
        assertFalse(game.playRound(), "Game should not continue after being ended");
    }

    @Test
    @DisplayName("Test game ends with multiple end conditions")
    void testGameEndsWithMultipleConditions() {
        // Arrange
        Player player1 = new Player("Player1", 1000);
        Player player2 = new Player("Player2", 1000);
        game.addPlayer(player1);
        game.addPlayer(player2);

        // Act - play until last round
        for (int i = 0; i < DEFAULT_ROUNDS; i++) {
            game.playRound();
        }

        // Remove a player and try to play another round
        game.getPlayers().remove(1);

        // Assert
        assertFalse(game.playRound(), "Game should end with both max rounds and one player");
        assertTrue(game.isGameEnded(), "Game should be marked as ended");
    }

    @Test
    @DisplayName("Test game continues in normal conditions")
    void testGameContinuesNormally() {
        // Arrange
        Player player1 = new Player("Player1", 1000);
        Player player2 = new Player("Player2", 1000);
        Player player3 = new Player("Player3", 1000);
        game.addPlayer(player1);
        game.addPlayer(player2);
        game.addPlayer(player3);

        // Act & Assert
        assertTrue(game.playRound(), "Game should continue with multiple players");
        assertFalse(game.isGameEnded(), "Game should not be ended");
        assertEquals(1, game.getRound(), "Round should be incremented");
        assertEquals(3, game.getPlayers().size(), "All players should remain");
    }

    @Test
    @DisplayName("Test game ends immediately with one initial player")
    void testGameEndsWithOneInitialPlayer() {
        // Arrange
        Player player1 = new Player("Player1", 1000);
        game.addPlayer(player1);

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> game.playRound(),
                "Game should not allow play with only one player");
    }

    @Test
    @DisplayName("Test game ends at exact maximum rounds with multiple players")
    void testGameEndsAtExactMaxRounds() {
        // Arrange
        Player player1 = new Player("Player1", 1000);
        Player player2 = new Player("Player2", 1000);
        Player player3 = new Player("Player3", 1000);
        game.addPlayer(player1);
        game.addPlayer(player2);
        game.addPlayer(player3);

        // Act - play until exactly maxRounds
        for (int i = 0; i < DEFAULT_ROUNDS; i++) {
            assertTrue(game.playRound(),
                    "Game should continue before reaching max rounds");
        }

        // Play one more round
        assertFalse(game.playRound(),
                "Game should end after max rounds even with multiple players");
        assertTrue(game.isGameEnded(), "Game should be marked as ended");
        assertEquals(DEFAULT_ROUNDS + 1, game.getRound(),
                "Round count should be one more than maximum");
    }
}