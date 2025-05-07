package com.cm6123.monopoly.game.spaces;

import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.Player;
import com.cm6123.monopoly.game.Board;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HomeTest {
    private Home home;
    private Player player;
    private Game game;
    private static final int INITIAL_BALANCE = 1000;
    private static final int WAGE = 200;

    @BeforeEach
    void setUp() {
        home = new Home("Home");
        player = new Player("Test Player", INITIAL_BALANCE);
        game = new Game(new Board(10), 20);
    }

    @Test
    void testConstructorWithValidName() {
        Home newHome = new Home("Test Home");
        assertEquals("Test Home", newHome.getName());
    }

    @Test
    void testConstructorWithNullName() {
        assertThrows(IllegalArgumentException.class, () -> new Home(null));
    }

    @Test
    void testConstructorWithEmptyName() {
        assertThrows(IllegalArgumentException.class, () -> new Home(""));
    }

    @Test
    void testConstructorWithWhitespaceName() {
        assertThrows(IllegalArgumentException.class, () -> new Home("   "));
    }

    @Test
    void testLandOnHome() {
        int initialBalance = player.getBalance();
        home.landOn(player, game, 0);
        assertEquals(initialBalance + WAGE, player.getBalance());
    }

    @Test
    void testMultipleLandingsOnHome() {
        int initialBalance = player.getBalance();
        home.landOn(player, game, 0);
        home.landOn(player, game, 0);
        assertEquals(initialBalance + (WAGE * 2), player.getBalance());
    }

    @Test
    void testHomeIsSpaceSubclass() {
        assertInstanceOf(Space.class, home);
    }
}
