package com.cm6123.monopoly.s3_court;

import com.cm6123.monopoly.game.Board;
import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.Player;
import com.cm6123.monopoly.game.spaces.Court;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CourtTest {
    private Court court;
    private Player player;
    private Game game;
    private static final int INITIAL_BALANCE = 1000;
    private static final int JURY_PAYMENT = 100;

    @BeforeEach
    void setUp() {
        court = new Court("Crown Court");
        player = new Player("Test Player", INITIAL_BALANCE);
        game = new Game(new Board(10), 20);
        game.addPlayer(player);
    }

    @Test
    void testConstructorWithValidName() {
        Court newCourt = new Court("Test Court");
        assertEquals("Test Court", newCourt.getName());
    }

    @Test
    void testConstructorWithInvalidName() {
        assertThrows(IllegalArgumentException.class, () -> new Court(null));
        assertThrows(IllegalArgumentException.class, () -> new Court(""));
        assertThrows(IllegalArgumentException.class, () -> new Court("   "));
    }

    @Test
    void testLandOnCourt() {
        int initialBalance = player.getBalance();
        court.landOn(player, game, 0);
        assertEquals(initialBalance + JURY_PAYMENT, player.getBalance());
        assertEquals(2, player.getTurnsToSkip());
    }

    @Test
    void testSkippedTurnsDecrement() {
        // Add a second player to make round counting more predictable
        game.addPlayer(new Player("Player 2", 1000));

        // Land on court
        court.landOn(player, game, 0);
        assertEquals(2, player.getTurnsToSkip());

        // Play rounds and verify turns are skipped
        game.playRound();
        assertEquals(1, player.getTurnsToSkip());

        game.playRound();
        assertEquals(0, player.getTurnsToSkip());

        // Player should be able to move again
        game.playRound();
        assertTrue(player.getPosition() > 0);
    }

    @Test
    void testPlayerPositionUnchangedDuringSkippedTurns() {
        player.setPosition(5);
        court.landOn(player, game, 0);

        int positionBeforeSkip = player.getPosition();
        game.playRound(); // First skipped turn
        assertEquals(positionBeforeSkip, player.getPosition());

        game.playRound(); // Second skipped turn
        assertEquals(positionBeforeSkip, player.getPosition());
    }
}