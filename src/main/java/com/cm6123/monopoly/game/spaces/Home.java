package com.cm6123.monopoly.game.spaces;

import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.Player;

public class Home extends Space {
    /**
     * Represents the fixed amount of money a player receives as a wage upon specific game actions.
     * This value is awarded when players land on certain spaces, such as "Home," during the game.
     * Used to define the consistent monetary reward for this action.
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
