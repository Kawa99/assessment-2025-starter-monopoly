package com.cm6123.monopoly.game.spaces;

import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.Player;

public class Road extends Space {

    /**
     * Creates a Road space with the given name.
     *
     * @param name the road's name (must not be null or blank)
     * @throws IllegalArgumentException if the name is invalid
     */
    public Road(final String name) {
        super(name);
    }

    /**
     * Called when a player lands on a Road space.
     * Applies a congestion fine if the space is within a congestion zone.
     *
     * @param player the player landing on the space
     * @param game the current game state
     * @param diceRoll the dice roll that led to this move
     */
    @Override
    public void landOn(final Player player, final Game game, final int diceRoll) {
        CongestionZone zone = game.getBoard().getCongestionZone(player.getPosition());
        if (zone != null) {
            int fine = zone.calculateFine(diceRoll);
            player.setBalance(player.getBalance() - fine);
        }
    }
}
