package com.cm6123.monopoly.game.spaces;

import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.Player;
import com.cm6123.monopoly.game.spaces.types.SpaceType;

/**
 * Represents a basic road space with no special actions.
 */
public class Road extends Space {
    /**
     * Creates a new Road space.
     *
     * @param name the name of the space
     */
    public Road(final String name) {
        super(name, SpaceType.ROAD);
    }

    /**
     * Handles what happens when a player lands on a Road.
     * For Stage 1, nothing happens on road spaces.
     *
     * @param player the player who landed on the space
     * @param game the current game instance
     * @param diceRoll not used for road spaces
     */
    @Override
    public void landOn(final Player player, final Game game, final int diceRoll) {
        // Do nothing - roads have no effect in Stage 1
    }
}
