package com.cm6123.monopoly.game.spaces;

import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.Player;
import com.cm6123.monopoly.game.spaces.types.SpaceType;

/**
 * Base class for all board spaces.
 */
public abstract class Space {
    /**
     * Name of the board space.
     */
    private final String name;

    /**
     * Type of the space (HOME or ROAD).
     */
    private final SpaceType type;

    /**
     * Creates a new space with the specified name and type.
     *
     * @param spaceName the name of the space
     * @param spaceType the type of the space
     * @throws IllegalArgumentException if the name is null or empty
     */
    public Space(final String spaceName, final SpaceType spaceType) {
        if (spaceName == null || spaceName.trim().isEmpty()) {
            throw new IllegalArgumentException("Space name cannot be empty");
        }
        this.name = spaceName;
        this.type = spaceType;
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
     * Gets the type of the space.
     *
     * @return the space type
     */
    public SpaceType getType() {
        return type;
    }

    /**
     * Handles what happens when a player lands on this space.
     * For Stage 1, only Home spaces have an action (giving £200).
     *
     * @param player the player who landed on the space
     * @param game the current game instance
     * @param diceRoll the total value of the dice roll
     */
    public abstract void landOn(Player player, Game game, int diceRoll);
}
