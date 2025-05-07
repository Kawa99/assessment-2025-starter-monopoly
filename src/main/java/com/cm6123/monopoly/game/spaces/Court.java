package com.cm6123.monopoly.game.spaces;

import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.Player;

public class Court extends Space {
    /**
     * The payment received for jury service.
     */
    private static final int JURY_PAYMENT = 100;

    /**
     * The number of turns to skip for jury service.
     */
    private static final int TURNS_TO_SKIP = 2;

    /**
     * Creates a new Court space.
     *
     * @param name the name of the space
     */
    public Court(final String name) {
        super(name);
    }

    /**
     * Applies Court effects: gives the player a jury payment and sets turns to skip.
     *
     * @param player the player who landed on the Court space
     * @param game the current game context
     * @param diceRoll the roll that brought the player here
     */
    @Override
    public void landOn(final Player player, final Game game, final int diceRoll) {
        // Pay jury service fee
        player.setBalance(player.getBalance() + JURY_PAYMENT);
        // Set turns to skip
        player.setTurnsToSkip(TURNS_TO_SKIP);
    }
}
