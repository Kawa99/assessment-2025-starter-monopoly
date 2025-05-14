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
    private final Dice dice1 = new Dice(GameConstants.DICE_FACES);

    /**
     * Second six-sided die used for determining player movement and random events.
     */
    private final Dice dice2 = new Dice(GameConstants.DICE_FACES);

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

    /**
     * List of players who have gone bankrupt during the game.
     */
    private final List<Player> bankruptPlayers = new ArrayList<>();

    /**
     * The number of turns a player must miss when serving on a Jury.
     */
    public static final int JURY_SERVICE_DURATION = 2;

    /**
     * Position of the Home space.
     */
    public static final int HOME_SPACE_POSITION = 1;

    /**
     * Determines if the game should end based on rounds played or number of players.
     *
     * @return true if the game should end, false otherwise
     */
    private boolean shouldEndGame() {
        return gameEnded || round > maxRounds || players.size() < GameConstants.MIN_PLAYERS;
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
        if (players.size() < GameConstants.MIN_PLAYERS) {
            throw new IllegalStateException("Game requires at least 2 players to start");
        }

        // Store a list of indices to be processed
        List<Integer> playerIndices = new ArrayList<>();
        for (int i = 0; i < players.size(); i++) {
            playerIndices.add((currentPlayerIndex + i) % players.size());
        }

        for (int index : playerIndices) {
            // Skip player indices that are now out of bounds due to removals
            if (index >= players.size()) {
                continue;
            }

            Player currentPlayer = players.get(index);

            if (isInJuryService(currentPlayer)) {
                int turnsRemaining = getJuryServiceTurnsRemaining(currentPlayer);
                if (turnsRemaining > 0) {
                    juryServiceTurns.put(currentPlayer, turnsRemaining - 1);
                    if (turnsRemaining == 1) {  // This was their last turn in service
                        clearJuryService(currentPlayer);
                    }
                    LOGGER.info("Player {} missed turn (Jury Service)", currentPlayer.getName());
                    continue;  // Skip to next player
                }
            }

            // Roll dice and move player
            int totalRoll = rollDice(currentPlayer);  // Pass the player

            if (currentPlayer.move(totalRoll, board.getBoardSize())) {
                currentPlayer.passGo();
            } else if (currentPlayer.getPosition() == HOME_SPACE_POSITION) {
                currentPlayer.passGo();
            }

            // Gets the index of the player's position by subtracting 1
            // from their position to go fram 1-based board to 0-based
            int spaceIndex = currentPlayer.getPosition()
                    - GameConstants.POSITION_INDEX_DIFFERENCE;
            Space landedSpace = board.getSpace(spaceIndex);
            landedSpace.landOn(currentPlayer, this, totalRoll);

            // Check for bankruptcy after player's actions
            if (currentPlayer.hasNegativeBalance()) {
                // this removes the player if they go bankrupt
                handleBankruptcy(currentPlayer);
            }
        }

        // Update the current player index for the next round
        currentPlayerIndex = (currentPlayerIndex
                + GameConstants.POSITION_INDEX_DIFFERENCE) % players.size();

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
        if (players.size() >= GameConstants.MAX_PLAYERS) {
            throw new IllegalStateException("Maximum number of players (10) exceeded");
        }
        players.add(player);
        LOGGER.info("Added player: {}", player.getName());
    }

    /**
     * Gets the winners of the game (handles ties).
     * For this implementation, winners are determined by their total assets
     * (cash balance + property values).
     *
     * @return list of winning players (multiple in case of a tie)
     */
    public List<Player> getWinners() {
        List<Player> winners = new ArrayList<>();

        // If only one player remains, they're the winner
        if (players.size() == 1) {
            winners.add(players.get(0));
            return winners;
        }

        // If no players, return empty list
        if (players.isEmpty()) {
            return winners;
        }

        // Calculate total assets for each player
        Map<Player, Integer> playerAssets = new HashMap<>();
        for (Player player : players) {
            int propertyValue = getPropertyAssetValue(player);
            int totalAssets = player.calculateTotalAssets(propertyValue);
            playerAssets.put(player, totalAssets);
        }

        // Find highest assets among all players
        int maxAssets = playerAssets.values().stream()
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0);

        // Add all players with the highest assets (handles ties)
        for (Map.Entry<Player, Integer> entry : playerAssets.entrySet()) {
            if (entry.getValue() == maxAssets) {
                winners.add(entry.getKey());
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
            juryServiceTurns.put(player, JURY_SERVICE_DURATION);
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

        // Check for bankruptcy if it was a partial payment
        if (amount < property.getRentalValue()) {
            handleBankruptcy(tenant);
        }
    }

    /**
     * Handles the bankruptcy process for a player with negative balance.
     * Attempts to sell properties to recover, and declares bankruptcy if needed.
     *
     * @param player the player with negative balance
     * @return true if the player recovered (not bankrupt), false if declared bankrupt
     */
    public boolean handleBankruptcy(final Player player) {
        if (player == null || !player.hasNegativeBalance()) {
            return true; // Not bankrupt, no action needed
        }

        LOGGER.info("Handling potential bankruptcy for player: {}", player.getName());

        // Check if player actually has a negative balance
        if (!player.hasNegativeBalance()) {
            return true; // Not bankrupt, no action needed
        }

        // Get all properties owned by the player
        List<Property> ownedProperties = getOwnedProperties(player);

        // If player has no properties and negative balance, they're bankrupt
        if (ownedProperties.isEmpty()) {
            declareBankruptcy(player);
            return false;
        }

        // Try to recover by selling properties
        while (player.hasNegativeBalance() && !ownedProperties.isEmpty()) {
            // Find the property with the lowest purchase price
            Property propertyToSell = findLowestPricedProperty(ownedProperties);

            // Sell the property
            int saleAmount = sellPlayerProperty(player, propertyToSell);

            // Add the proceeds to player's balance
            player.addToBalance(saleAmount);

            // Log the transaction
            LOGGER.info("Player {} sold {} for £{} to avoid bankruptcy",
                    player.getName(), propertyToSell.getName(), saleAmount);

            // Update the list of owned properties
            ownedProperties = getOwnedProperties(player);
        }

        // After selling properties, check if player is still bankrupt
        if (player.hasNegativeBalance()) {
            declareBankruptcy(player);
            return false;
        }

        return true; // Player recovered!
    }

    /**
     * Finds the property with the lowest purchase price from a list of properties.
     *
     * @param properties the list of properties to search
     * @return the property with the lowest purchase price
     * @throws IllegalArgumentException if the properties list is empty
     */
    private Property findLowestPricedProperty(final List<Property> properties) {
        if (properties == null || properties.isEmpty()) {
            throw new IllegalArgumentException("Cannot find lowest priced property in an empty list");
        }

        Property lowestPriced = properties.get(0);

        for (Property property : properties) {
            if (property.getPurchasePrice() < lowestPriced.getPurchasePrice()) {
                lowestPriced = property;
            }
        }

        return lowestPriced;
    }

    /**
     * Handles the forced sale of a player's property.
     * Clears ownership and returns the selling price (50% of purchase price).
     *
     * @param player the player selling the property
     * @param property the property to sell
     * @return the amount received from the sale
     * @throws IllegalArgumentException if the property is not owned by the player
     */
    public int sellPlayerProperty(final Player player, final Property property) {
        if (property.getOwner() != player) {
            throw new IllegalArgumentException(
                    "Property " + property.getName() + " is not owned by " + player.getName());
        }

        // Get the selling price before clearing ownership
        int sellingPrice = property.getSellingPrice();

        // Clear ownership
        property.setOwner(null);

        // Notify about the sale
        System.out.printf(
                "%s had to sell %s for £%d (50%% of purchase price: £%d)%n",
                player.getName(), property.getName(), sellingPrice, property.getPurchasePrice());

        return sellingPrice;
    }

    /**
     * Declares a player bankrupt and removes them from the game.
     *
     * @param player the player to declare bankrupt
     */
    private void declareBankruptcy(final Player player) {
        LOGGER.info("Player {} declared bankrupt", player.getName());

        // Add to bankruptcy record
        bankruptPlayers.add(player);

        // Notify about bankruptcy
        System.out.printf(
                "%s has been declared BANKRUPT and is out of the game!%n",
                player.getName());

        // Remove the player from the active players list
        players.remove(player);

        // If only one player remains, end the game
        if (players.size() < GameConstants.MIN_PLAYERS) {
            endGame();
        }
    }

    /**
     * Gets the list of players who have gone bankrupt.
     * If bankruptcy tracking isn't enabled, returns an empty list.
     *
     * @return list of bankrupt players
     */
    public List<Player> getBankruptPlayers() {
        if (bankruptPlayers == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(bankruptPlayers);
    }

    /**
     * Processes rent payment between players, handling partial payments.
     * If tenant can't pay full rent, they pay what they can and then go through bankruptcy.
     *
     * @param tenant the player who owes rent
     * @param owner the player who owns the property
     * @param property the property being rented
     * @return the amount of rent actually paid
     */
    public int processRentPayment(final Player tenant, final Player owner, final Property property) {
        int rentDue = property.getRentalValue();
        int tenantBalance = tenant.getBalance();

        // Check if tenant can pay in full
        if (tenantBalance >= rentDue) {
            // Full payment
            tenant.setBalance(tenantBalance - rentDue);
            owner.addToBalance(rentDue);
            return rentDue;
        } else {
            // Partial payment (all they have)
            int partialRent = tenantBalance;
            tenant.setBalance(0); // They've paid everything they have
            owner.addToBalance(partialRent);

            // Notify about partial payment
            System.out.printf(
                    "%s could only pay £%d of the £%d rent to %s for %s%n",
                    tenant.getName(), partialRent, rentDue,
                    owner.getName(), property.getName());

            // Handle bankruptcy process since they couldn't pay full rent
            handleBankruptcy(tenant);

            return partialRent;
        }
    }
}
