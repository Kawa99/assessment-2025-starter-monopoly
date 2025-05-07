package com.cm6123.monopoly.game;

import com.cm6123.monopoly.dice.Dice;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.cm6123.monopoly.game.spaces.Property;

import java.util.ArrayList;
import java.util.Iterator;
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
     * Executes a single round of the game.
     *
     * Handles turn order, dice rolls, movement, space effects, skipped turns,
     * and checks for bankruptcy before and after each turn.
     * The game ends if the maximum round count is reached,
     * only one player remains, or all players are bankrupt.
     *
     * @return true if the game continues; false if the game has ended
     */
    public boolean playRound() {
        if (gameEnded || round > maxRounds || players.size() <= 1) {
            endGame();
            return false;
        }

        if (players.isEmpty()) {
            endGame();
            return false;
        }

        // Checks bankruptcy at start of round
        checkBankruptcy();

        if (players.isEmpty()) {
            endGame();
            return false;
        }

        int initialPlayerCount = players.size();
        for (int i = 0; i < initialPlayerCount && !players.isEmpty(); i++) {
            if (currentPlayerIndex >= players.size()) {
                currentPlayerIndex = 0;
            }

            Player currentPlayer = players.get(currentPlayerIndex);

            if (currentPlayer.getTurnsToSkip() > 0) {
                currentPlayer.decrementTurnsToSkip();
                currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
                continue;
            }

            int roll1 = dice1.roll();
            int roll2 = dice2.roll();
            int totalRoll = roll1 + roll2;

            if (currentPlayer.move(totalRoll, board.getNumberOfSpaces())) {
                currentPlayer.passGo();
            }

            board.getSpace(currentPlayer.getPosition()).landOn(currentPlayer, this, totalRoll);

            // Checks bankruptcy after each turn
            checkBankruptcy();

            // Only increments if the current player wasn't removed
            if (players.contains(currentPlayer)) {
                currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
            }
        }

        round++;

        if (round >= maxRounds || players.size() <= 1) {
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

    /**
     * Calculates the total assets of a player, including their balance and property value.
     *
     * @param player the player whose assets are being calculated
     * @return the sum of the player's balance and total property value
     */
    private int calculatePlayerAssets(final Player player) {
        return player.getBalance() + player.calculateTotalPropertyValue();
    }

    /**
     * Checks all players for bankruptcy and removes those who are bankrupt.
     *
     * If a player's balance is negative, it attempts to recover by selling properties.
     * If recovery fails and the player is bankrupt:
     * - They are removed from the game if multiple players remain.
     * - If only one player remains and is bankrupt, the game ends with no winner.
     *
     * Also ensures the currentPlayerIndex remains valid after removals.
     */

    private void checkBankruptcy() {
        // Use iterator for safe removal
        Iterator<Player> iterator = players.iterator();

        while (iterator.hasNext()) {
            Player player = iterator.next();

            // First handle negative balance
            if (player.getBalance() < 0) {
                player.handleNegativeBalance();
            }

            // Check for bankruptcy
            if (player.isBankrupt()) {
                // if there are more than one player it removes the bankrupt player
                if (players.size() > 1) {
                    iterator.remove();
                } else {
                    // For single player games, ends the game
                    endGame();
                }
            }
        }

        // Adjust currentPlayerIndex if needed
        if (!players.isEmpty() && currentPlayerIndex >= players.size()) {
            currentPlayerIndex = 0;
        }
    }
}
