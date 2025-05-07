package com.cm6123.monopoly.game;

import com.cm6123.monopoly.dice.Dice;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.cm6123.monopoly.game.spaces.Property;

import java.util.ArrayList;
import java.util.List;

public class Game {
    /**
     * Logger for recording events and messages in the Game class.
     */
    private static final Logger LOGGER = LogManager.getLogger(Game.class);
    /**
     * The game board containing all spaces and logic for movement and space interactions.
     */
    private final Board board;
    /**
     * List of players in the game. Used to track their turns, actions, and status.
     * The list is mutable, but the reference is final.
     */
    private final List<Player> players = new ArrayList<>();
    /**
     * First six-sided die used for rolling in the game.
     */
    private final Dice dice1 = new Dice(6);
    /**
     * Second six-sided die used for determining player movement and random events.
     */
    private final Dice dice2 = new Dice(6);
    /**
     * Index of the current player in the players list, used to track turn order.
     */
    private int currentPlayerIndex = 0;
    /**
     * Current round number, starting at 1 and incremented each turn.
     */
    private int round = 1;
    /**
     * Maximum number of rounds before the game ends.
     * This is meant to be temporary
     */
    private final int maxRounds;
    /**
     * Tracks whether the game has ended, based on round limit or other conditions.
     */
    private boolean gameEnded = false;

    /**
     * Creates a new game with the specified board and number of rounds.
     *
     * @param gameBoard the board to play on
     * @param numberOfRounds the maximum number of rounds to play
     */
    public Game(final Board gameBoard, final int numberOfRounds) {
        this.board = gameBoard;
        this.maxRounds = numberOfRounds;
    }

    /**
     * Adds a player to the game.
     *
     * @param player the player to add
     * @throws IllegalStateException if more than 10 players are added
     */
    public void addPlayer(final Player player) {
        if (players.size() >= 10) {
            throw new IllegalStateException("Maximum number of players (10) exceeded");
        }
        players.add(player);
        LOGGER.info("Added player: {}", player.getName());
    }

    /**
     * Executes a single round of gameplay.
     *
     * Each player takes a turn in order unless they are required to skip it.
     * A turn consists of rolling two dice, moving the player, triggering any space effects,
     * and passing "Home" if applicable. The game ends if the maximum round limit is reached,
     * only one player remains, or the game has already ended.
     *
     * @return true if the game should continue; false if it has ended
     */
    public boolean playRound() {
        // End the game if it's already over, max rounds reached, or only one player remains
        if (gameEnded || round > maxRounds || players.size() <= 1) {
            endGame();
            return false;
        }

        int remainingPlayers = players.size();

        // Loop through each player for this round
        for (int i = 0; i < remainingPlayers; i++) {
            Player currentPlayer = players.get(currentPlayerIndex);

            // Skip player’s turn if they are penalized
            if (currentPlayer.getTurnsToSkip() > 0) {
                currentPlayer.decrementTurnsToSkip();
                currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
                continue;
            }

            // Roll two dice
            int roll1 = dice1.roll();
            int roll2 = dice2.roll();
            int totalRoll = roll1 + roll2;

            // Move the player and check if they passed the "Home" space
            if (currentPlayer.move(totalRoll, board.getNumberOfSpaces())) {
                currentPlayer.passGo();
            }

            // Trigger the effect of the space the player landed on
            board.getSpace(currentPlayer.getPosition()).landOn(currentPlayer, this, totalRoll);

            // Move to the next player
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        }

        // Advance the round counter
        round++;

        // End the game if max rounds reached
        if (round >= maxRounds) {
            endGame();
            return false;
        }

        return true;
    }

    /**
     * Gets the winners of the game (handles ties).
     *
     * @return list of winning players
     */
    public List<Player> getWinners() {
        List<Player> winners = new ArrayList<>();

        if (players.isEmpty()) {
            return winners;
        }

        // Find highest total assets among all players
        int maxAssets = players.stream()
                .mapToInt(this::calculatePlayerAssets)
                .max()
                .orElse(0);

        // Add all players who have the highest assets
        players.stream()
                .filter(p -> calculatePlayerAssets(p) == maxAssets)
                .forEach(winners::add);

        return winners;
    }
    /**
     * Gets the current round number.
     *
     * @return the current round number
     */
    public int getRound() {
        return round;
    }

    /**
     * Gets the list of players still in the game.
     *
     * @return the list of active players
     */
    public List<Player> getPlayers() {
        return new ArrayList<>(players);
    }

    /**
     * Gets the game board.
     *
     * @return the game board
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Gets whether the game has ended.
     *
     * @return true if the game has ended, false otherwise
     */
    public boolean isGameEnded() {
        return gameEnded;
    }

    /**
     * Ends the game and determines the winner(s).
     */
    private void endGame() {
        gameEnded = true;
        LOGGER.info("Game ended after {} rounds", round);
    }

    /**
     * Handles a player's attempt to purchase a property.
     *
     * @param player the player attempting to purchase
     * @param property the property to purchase
     * @return true if purchase was successful
     */
    public boolean handlePropertyPurchase(final Player player, final Property property) {
        if (property.canBePurchasedBy(player)) {
            // Deduct purchase price
            player.setBalance(player.getBalance() - property.getPurchasePrice());
            // Set ownership
            property.setOwner(player);
            // Add to player's portfolio
            player.addProperty(property);
            return true;
        }
        return false;
    }

    private int calculatePlayerAssets(final Player player) {
        return player.getBalance() + player.calculateTotalPropertyValue();
    }
}
