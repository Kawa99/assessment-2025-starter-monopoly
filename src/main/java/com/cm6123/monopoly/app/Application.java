package com.cm6123.monopoly.app;

import com.cm6123.monopoly.game.Player;
import com.cm6123.monopoly.game.Board;
import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.GameConstants;
import com.cm6123.monopoly.game.Welcome;
import com.cm6123.monopoly.game.spaces.Property;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Scanner;

public final class Application {

    /**
     * Logger for the {@code Application} class.
     * Used for logging events, debugging, and errors.
     * Configured via the application's logging settings.
     */
    private static final Logger LOGGER = LogManager.getLogger(Application.class);

    /**
     * Default board size if none is specified (typically 10–50).
     */
    private static final int DEFAULT_BOARD_SIZE = 16;

    /**
     * Default number of rounds if not specified.
     */
    private static final int DEFAULT_ROUNDS = 20;

    /**
     * The starting balance for each player.
     */
    public static final int STARTING_BALANCE = 1000;

    private Application() {
        // Private constructor to prevent instantiation
    }

    /**
     * Displays ASCII art dice based on roll value.
     *
     * @param value the dice roll value (1-6)
     * @return ASCII art representation of the die
     */
    private static String getAsciiDie(final int value) {
        String[] diceArt = {
                "┌─────────┐",
                "│         │",
                "│    ●    │",  // Center dot pattern
                "│ ●       │",  // Left dot pattern
                "│       ● │",  // Right dot pattern
                "│ ●     ● │",  // Diagonal dots pattern
                "│ ●  ●  ● │",  // Three dots pattern
                "└─────────┘"
        };

        StringBuilder dice = new StringBuilder();
        dice.append(diceArt[0]).append("\n");  // Top border

        switch (value) {
            case 1:
                dice.append(diceArt[1]).append("\n")   // Empty line
                        .append(diceArt[2]).append("\n")   // Center dot
                        .append(diceArt[1]).append("\n");  // Empty line
                break;
            case 2:
                dice.append(diceArt[3]).append("\n")   // Top-left dot
                        .append(diceArt[1]).append("\n")   // Empty line
                        .append(diceArt[4]).append("\n");  // Bottom-right dot
                break;
            case 3:
                dice.append(diceArt[3]).append("\n")   // Top-left dot
                        .append(diceArt[2]).append("\n")   // Center dot
                        .append(diceArt[4]).append("\n");  // Bottom-right dot
                break;
            case 4:
                dice.append(diceArt[5]).append("\n")   // Diagonal dots
                        .append(diceArt[1]).append("\n")   // Empty line
                        .append(diceArt[5]).append("\n");  // Diagonal dots
                break;
            case 5:
                dice.append(diceArt[5]).append("\n")   // Diagonal dots
                        .append(diceArt[2]).append("\n")   // Center dot
                        .append(diceArt[5]).append("\n");  // Diagonal dots
                break;
            case 6:
                dice.append(diceArt[6]).append("\n")   // Three dots
                        .append(diceArt[1]).append("\n")   // Empty line
                        .append(diceArt[6]).append("\n");  // Three dots
                break;
            default:
                throw new IllegalArgumentException("Invalid dice value: " + value);
        }

        dice.append(diceArt[7]);  // Bottom border
        return dice.toString();
    }

    /**
     * The index of the line in the ASCII dice art where the total should be displayed.
     * This corresponds to the middle line of the dice representation.
     */
    private static final int DICE_TOTAL_DISPLAY_LINE = 3;

    /**
     * Main entry point for the application.
     *
     * @param args command line arguments
     */
    public static void main(final String[] args) {
        LOGGER.info("Application Started with args:{}", String.join(",", args));

        Welcome welcome = new Welcome();
        System.out.println(welcome.welcomeMessage());

        Scanner scanner = new Scanner(System.in);

        // Get board size
        int boardSize = getBoardSize(scanner);

        // Get number of players
        int numPlayers = getNumberOfPlayers(scanner);

        // Create game
        Board board = new Board(boardSize);
        Game game = new Game(board, DEFAULT_ROUNDS);

        // Add players
        for (int i = 1; i <= numPlayers; i++) {
            System.out.print("Enter name for Player " + i + ": ");
            String playerName = scanner.nextLine().trim();
            Player player = new Player(playerName, STARTING_BALANCE);
            game.addPlayer(player);
        }

        // Play the game
        System.out.println("\nStarting the game...");
        while (game.playRound()) {
            displayGameState(game);
        }

        // Display final results
        displayFinalResults(game);

        scanner.close();
        LOGGER.info("Application closing");
    }

    /**
     * Prompts the user for a board size (10–50) or uses the default.
     *
     * @param scanner Scanner for user input
     * @return valid board size
     */
    private static int getBoardSize(final Scanner scanner) {
        while (true) {
            System.out.print("Enter board size (10-50, or press Enter for default "
                    + DEFAULT_BOARD_SIZE + "): ");
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                return DEFAULT_BOARD_SIZE;
            }

            try {
                int size = Integer.parseInt(input);
                if (size >= GameConstants.MIN_BOARD_SIZE && size <= GameConstants.MAX_BOARD_SIZE) {
                    return size;
                }
                System.out.println("Board size must be between 10 and 50.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    /**
     * Prompts the user for number of players (2–10).
     *
     * @param scanner Scanner for user input
     * @return valid number of players
     */
    private static int getNumberOfPlayers(final Scanner scanner) {
        while (true) {
            System.out.print("Enter number of players (2-10): ");
            try {
                int numPlayers = Integer.parseInt(scanner.nextLine().trim());
                if (numPlayers >= GameConstants.MIN_PLAYERS && numPlayers <= GameConstants.MAX_PLAYERS) {
                    return numPlayers;
                }
                System.out.println("Number of players must be between 2 and 10.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    /**
     * Displays the round number and each player's name, position, and balance.
     * Also shows bankruptcy status if applicable.
     *
     * @param game the current game instance
     */
    private static void displayGameState(final Game game) {
        System.out.println("\nRound " + game.getRound() + ":");

        // Display active players
        for (Player player : game.getPlayers()) {
            // Gets the jury service status
            String juryStatus = game.getJuryServiceStatus(player);

            // this shows the player name and jury status if applicable
            System.out.println("\n" + player.getName() + "'s turn" + juryStatus + ":");

            // Get ASCII art for both dice using player's specific rolls
            String dice1Art = getAsciiDie(game.getLastRoll1(player));
            String dice2Art = getAsciiDie(game.getLastRoll2(player));

            // Split dice art into lines
            String[] dice1Lines = dice1Art.split("\n");
            String[] dice2Lines = dice2Art.split("\n");

            // Add board visualization at the start of each round
            System.out.println("\nBoard Layout:");
            System.out.println(game.getBoard().getBoardLayout());  // Shows H,R,P,C,Z layout
            System.out.println();  // Empty line for spacing

            // Display dice side by side with total
            for (int i = 0; i < dice1Lines.length; i++) {
                System.out.print(dice1Lines[i] + "    ");
                if (i < dice2Lines.length) {
                    System.out.print(dice2Lines[i]);
                    // Show total on the middle line
                    if (i == DICE_TOTAL_DISPLAY_LINE) {
                        System.out.print("    =  "
                                + (game.getLastRoll1(player) + game.getLastRoll2(player)));
                    }
                }
                System.out.println();
            }

            // this displays the player status with position, balance, and any special states
            if (game.isInJuryService(player)) {
                System.out.printf("%s - Position: %d, Balance: £%d (Jury Service - %d turn%s remaining)%n%n",
                        player.getName(),
                        player.getPosition(),
                        player.getBalance(),
                        game.getJuryServiceTurnsRemaining(player),
                        game.getJuryServiceTurnsRemaining(player) == 1 ? "" : "s");
            } else {
                System.out.printf("%s - Position: %d, Balance: £%d%n%n",
                        player.getName(),
                        player.getPosition(),
                        player.getBalance());
            }

            // Display owned properties if the player has any
            List<Property> ownedProperties = game.getOwnedProperties(player);
            if (!ownedProperties.isEmpty()) {
                System.out.println("  Owned Properties:");
                for (Property property : ownedProperties) {
                    System.out.printf("  - %s (Value: £%d, Rent: £%d)%n",
                            property.getName(),
                            property.getPurchasePrice(),
                            property.getRentalValue());
                }
                System.out.println();  // Empty line for spacing
            }
        }

        // Display recently bankrupt players
        List<Player> bankruptPlayers = game.getBankruptPlayers();
        if (!bankruptPlayers.isEmpty()) {
            System.out.println("\nBankrupt Players (out of the game):");
            for (Player player : bankruptPlayers) {
                System.out.printf("  - %s%n", player.getName());
            }
        }
    }

    /**
     * Displays the final winner(s) and player standings.
     *
     * @param game the Game object containing the game state and results, including
     *             the list of players, their balances, and the winner(s)
     */
    private static void displayFinalResults(final Game game) {
        System.out.println("\nGame Over!");
        List<Player> winners = game.getWinners();

        if (winners.isEmpty()) {
            System.out.println("No winners!");
        } else if (winners.size() == 1) {
            Player winner = winners.get(0);
            System.out.printf("Winner: %s with total assets worth £%d%n",
                    winner.getName(),
                    winner.getBalance() + game.getPropertyAssetValue(winner));
        } else {
            System.out.println("Game ended in a tie!");
            for (Player winner : winners) {
                System.out.printf("Tied winner: %s with total assets worth £%d%n",
                        winner.getName(),
                        winner.getBalance() + game.getPropertyAssetValue(winner));
            }
        }

        // Display active players
        System.out.println("\nFinal Standing Players:");
        for (Player player : game.getPlayers()) {
            int propertyValue = game.getPropertyAssetValue(player);
            System.out.printf("%s - Cash: £%d, Property Assets: £%d, Total: £%d%n",
                    player.getName(),
                    player.getBalance(),
                    propertyValue,
                    player.getBalance() + propertyValue);
        }

        try {
            List<Player> bankruptPlayers = game.getBankruptPlayers();
            if (bankruptPlayers != null && !bankruptPlayers.isEmpty()) {
                System.out.println("\nBankrupt Players:");
                for (Player player : bankruptPlayers) {
                    System.out.printf("%s (Bankrupt)%n", player.getName());
                }
            }
        } catch (Exception e) {
        }
    }
}
