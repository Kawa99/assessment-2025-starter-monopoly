package com.cm6123.monopoly.game.spaces;

import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.Player;

public class Road extends Space {

    /**
     * Constructs a new Road object with the specified name.
     *
     * @param name the name of the road. Must not be null or empty.
     * @throws IllegalArgumentException if the name is null or contains only whitespace.
     */
    public Road(final String name) {
        super(name);
    }

    /**
     * Defines the action to be taken when a player lands on a Road space.
     * In Stage 2, checks if the road is in a congestion zone and applies fine if necessary.
     *
     * @param player   the player who lands on the Road space.
     * @param game     the current state of the game.
     * @param diceRoll the value of the dice roll that led the player to this space.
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
