package com.cm6123.monopoly.game.spaces;

import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.Player;

public abstract class Space {
    /**
     * Represents the name of the space on a game board.
     * Each space has a unique name which serves as its identifier.
     * This field is immutable once set and cannot be null or empty.
     */
    private final String name;

    /**
     * Creates a new space with the specified name.
     *
     * @param spaceName the name of the space
     * @throws IllegalArgumentException if the name is null or empty
     */
    public Space(final String spaceName) {
        if (spaceName == null || spaceName.trim().isEmpty()) {
            throw new IllegalArgumentException("Space name cannot be empty");
        }
        this.name = spaceName;
    }

    /**
     * Gets the name of the space.
     *
     * @return the space name
     */
    public String getName() {
        return name;
    }

    /**
     * Handles what happens when a player lands on this space.
     *
     * @param player the player who landed on the space
     * @param game the current game instance
     * @param diceRoll the total value of the dice roll
     */
    public abstract void landOn(Player player, Game game, int diceRoll);
}
