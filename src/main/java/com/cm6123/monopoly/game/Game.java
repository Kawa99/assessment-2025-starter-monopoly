package com.cm6123.monopoly.game;

import com.cm6123.monopoly.dice.Dice;
import com.cm6123.monopoly.game.spaces.Property;
import com.cm6123.monopoly.game.spaces.Space;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;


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
    private int round = 0;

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
     * Maps players to their most recent roll of the first die.
     */
    private final Map<Player, Integer> lastRoll1Map = new HashMap<>();

    /**
     * Maps the players to their most recent roll of the second die.
     */
    private final Map<Player, Integer> lastRoll2Map = new HashMap<>();

    /**
     * Maps the players to their remaining Jury Service turns.
     * Not in service = 0, In service = 1 or 2 turns remaining.
     */
    private final Map<Player, Integer> juryServiceTurns = new HashMap<>();

    private boolean shouldEndGame() {
        return gameEnded || round > maxRounds || players.size() <= 1;
    }

    /**
     * Rolls both dice for a player and records the results.
     *
     * @param player the player whose turn it is
     * @return the sum of both dice rolls
     */
    private int rollDice(final Player player) {
        int roll1 = dice1.roll();
        int roll2 = dice2.roll();
        lastRoll1Map.put(player, roll1);
        lastRoll2Map.put(player, roll2);
        return roll1 + roll2;
    }

    /**
     * Gets the value of the first die from the player's most recent roll.
     *
     * @param player the player whose roll to retrieve
     * @return the value of the first die, or 0 if the player hasn't rolled
     */
    public int getLastRoll1(final Player player) {
        return lastRoll1Map.getOrDefault(player, 0);
    }

    /**
     * Gets the value of the second die from the player's most recent roll.
     *
     * @param player the player whose roll to retrieve
     * @return the value of the second die, or 0 if the player hasn't rolled
     */
    public int getLastRoll2(final Player player) {
        return lastRoll2Map.getOrDefault(player, 0);
    }

    /**
     * Executes a single round of the game where each player takes their turn.
     * A turn consists of rolling dice, moving, and potentially collecting wages
     * when passing Home.
     *
     * @return true if the game should continue, false if the game has ended
     */
    public boolean playRound() {

        if (players.size() < 2) {
            throw new IllegalStateException("Game requires at least 2 players to start");
        }

        for (int i = 0; i < players.size(); i++) {
            Player currentPlayer = players.get(currentPlayerIndex);

            if (isInJuryService(currentPlayer)) {
                int turnsRemaining = getJuryServiceTurnsRemaining(currentPlayer);
                if (turnsRemaining > 0) {
                    juryServiceTurns.put(currentPlayer, turnsRemaining - 1);
                    if (turnsRemaining == 1) {  // This was their last turn in service
                        clearJuryService(currentPlayer);
                    }
                    LOGGER.info("Player {} missed turn (Jury Service)", currentPlayer.getName());
                    currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
                    continue;  // Skip to next the player
                }
            }

            // Roll dice and move player
            int totalRoll = rollDice(currentPlayer);  // Pass the player

            if (currentPlayer.move(totalRoll, board.getBoardSize())) {
                currentPlayer.passGo();
            } else if (currentPlayer.getPosition() == 1) {
                currentPlayer.passGo();
            }

            int spaceIndex = currentPlayer.getPosition() - 1;
            Space landedSpace = board.getSpace(spaceIndex);
            landedSpace.landOn(currentPlayer, this, totalRoll);

            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        }

        round++;

        if (shouldEndGame()) {
            endGame();
            return false;
        }

        return true;
    }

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
     * Gets the winners of the game (handles ties).
     * For Stage 1, winners are determined solely by their cash balance,
     * as there are no properties or other assets to consider.
     *
     * @return list of winning players (multiple in case of a tie)
     */
    public List<Player> getWinners() {
        List<Player> winners = new ArrayList<>();

        // If no players, return empty list
        if (players.isEmpty()) {
            return winners;
        }

        // Find highest balance among all players
        int maxBalance = players.stream()
                .mapToInt(Player::getBalance)
                .max()
                .orElse(0);

        // Add all players with the highest balance (handles ties)
        for (Player player : players) {
            if (player.getBalance() == maxBalance) {
                winners.add(player);
            }
        }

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
     * Checks if a player is currently in Jury Service.
     *
     * @param player the player to check
     * @return true if the player is in Jury Service
     */
    public boolean isInJuryService(final Player player) {
        return juryServiceTurns.getOrDefault(player, 0) > 0;
    }

    /**
     * Cleans up Jury Service state when it's no longer needed.
     * This should be called when turns remaining reaches 0.
     *
     * @param player the player to clear Jury Service for
     */
    private void clearJuryService(final Player player) {
        juryServiceTurns.remove(player);
        LOGGER.info("Player {} completed Jury Service", player.getName());
    }

    /**
     * Gets the number of turns remaining in the Jury Service.
     *
     * @param player the player to check
     * @return number of turns remaining (0 if not in service)
     */
    public int getJuryServiceTurnsRemaining(final Player player) {
        return juryServiceTurns.getOrDefault(player, 0);
    }

    /**
     * Gets a string describing a player's Jury Service status.
     *
     * @param player the player to check
     * @return status message or empty string if not in service
     */
    public String getJuryServiceStatus(final Player player) {
        int remaining = getJuryServiceTurnsRemaining(player);
        if (remaining > 0) {
            return String.format(" (In Jury Service: %d turn%s remaining)",
                    remaining, remaining == 1 ? "" : "s");
        }
        return "";
    }

    /**
     * Puts a player into Jury Service for 2 turns.
     * it also checks if a player is already in Court.
     *
     * @param player the player to put in Jury Service
     */
    public void startJuryService(final Player player) {
        // Don't restart Jury Service if already serving
        if (!isInJuryService(player)) {
            juryServiceTurns.put(player, 2);
            LOGGER.info("Player {} started Jury Service", player.getName());
        } else {
            LOGGER.info("Player {} already in Jury Service", player.getName());
        }
    }

    /**
     * Handles property purchase decisions and displays relevant information.
     *
     * @param player the player who landed on the property
     * @param property the property that can be purchased
     * @return true if the player wants to purchase, false otherwise
     */
    public boolean offerPropertyPurchase(final Player player, final Property property) {
        System.out.printf("%s landed on an unowned property: %s%n",
                player.getName(), property.getName());
        System.out.printf("Purchase price: £%d, Rental value: £%d%n",
                property.getPurchasePrice(), property.getRentalValue());
        System.out.printf("%s's balance: £%d%n",
                player.getName(), player.getBalance());

        Scanner scanner = new Scanner(System.in);
        System.out.printf("Would %s like to purchase %s for £%d? (Y/N): ",
                player.getName(), property.getName(), property.getPurchasePrice());
        String input = scanner.nextLine().trim().toUpperCase();

        return input.equals("Y") || input.equals("YES");
    }

    /**
     * Displays a message when a player lands on their own property.
     *
     * @param player the player who landed on their property
     * @param property the property landed on
     */
    public void notifyLandedOnOwnProperty(final Player player, final Property property) {
        System.out.printf("%s landed on their own property: %s (Price: £%d, Rent: £%d)%n",
                player.getName(), property.getName(),
                property.getPurchasePrice(), property.getRentalValue());
    }

    /**
     * Displays a message when a player doesn't have enough money to purchase a property.
     *
     * @param player the player who wanted to purchase
     * @param property the property they tried to purchase
     */
    public void notifyInsufficientFunds(final Player player, final Property property) {
        System.out.printf("%s cannot afford to purchase %s (Balance: £%d, Price: £%d)%n",
                player.getName(), property.getName(),
                player.getBalance(), property.getPurchasePrice());
    }

    /**
     * Gets a list of properties owned by a player.
     *
     * @param player the player to check
     * @return list of properties owned by the player
     */
    public List<Property> getOwnedProperties(final Player player) {
        List<Property> ownedProperties = new ArrayList<>();

        for (Property property : board.getProperties()) {
            if (property.getOwner() == player) {
                ownedProperties.add(property);
            }
        }

        return ownedProperties;
    }

    /**
     * Gets the total value of properties owned by a player.
     *
     * @param player the player to check
     * @return total purchase value of all owned properties
     */
    public int getPropertyAssetValue(final Player player) {
        int totalValue = 0;

        for (Property property : getOwnedProperties(player)) {
            totalValue += property.getPurchasePrice();
        }

        return totalValue;
    }

    /**
     * Displays a message when rent is paid.
     * Shows feedback about the rental transaction between players.
     *
     * @param tenant the player who paid rent
     * @param owner the player who received rent
     * @param property the property rent was paid for
     * @param amount the amount of rent paid
     */
    public void notifyRentPaid(final Player tenant, final Player owner,
                               final Property property, final int amount) {
        System.out.printf("%s landed on %s owned by %s%n",
                tenant.getName(), property.getName(), owner.getName());
        System.out.printf("%s paid £%d rent to %s%n",
                tenant.getName(), amount, owner.getName());

        // Log the transaction
        LOGGER.info("Rent transaction: {} paid £{} to {} for {}",
                tenant.getName(), amount, owner.getName(), property.getName());
    }
}
