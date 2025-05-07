package com.cm6123.monopoly.game.spaces;

import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.Player;

public class Home extends Space {
    /**
     * Fixed amount awarded to a player as a wage (e.g., for landing on Home).
     */
    private static final int WAGE = 200;

    /**
     * Creates a new Home space.
     *
     * @param name the name of the space
     */
    public Home(final String name) {
        super(name);
    }

    /**
     * Handles what happens when a player lands on Home.
     * In Stage 1, they receive £200.
     *
     * @param player the player who landed on Home
     * @param game the current game instance
     * @param diceRoll the total value of the dice roll
     */
    @Override
    public void landOn(final Player player, final Game game, final int diceRoll) {
        // When landing on Home, player receives their wage
        player.passGo();
    }
}
