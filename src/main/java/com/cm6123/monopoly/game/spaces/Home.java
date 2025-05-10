package com.cm6123.monopoly.game.spaces;

import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.Player;
import com.cm6123.monopoly.game.spaces.types.SpaceType;

/**
 * Represents the Home space where players start and collect wages.
 */
public class Home extends Space {
    /**
     * Creates a new Home space.
     *
     * @param name the name of the space
     */
    public Home(final String name) {
        super(name, SpaceType.HOME);
    }

    /**
     * Handles what happens when a player lands on Home.
     * For Stage 1, they receive £200.
     *
     * @param player the player who landed on Home
     * @param game the current game instance
     * @param diceRoll not used for Home space
     */
    @Override
    public void landOn(final Player player, final Game game, final int diceRoll) {
        player.passGo();
    }
}
