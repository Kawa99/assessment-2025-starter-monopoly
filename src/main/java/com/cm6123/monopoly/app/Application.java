package com.cm6123.monopoly.app;

import com.cm6123.monopoly.game.Board;
import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.Player;
import com.cm6123.monopoly.game.Welcome;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Scanner;

public final class Application {
    /**
     * Logger instance for the {@code Application} class.
     * Useful for logging application-level events, debugging information,
     * warnings, and errors.
     *
     * This logger is initialized using the class's {@link LogManager#getLogger(Class)}
     * method, which ensures proper association of log messages with the {@code Application}
     * class context.
     *
     * The logger follows the configuration defined in the application's logging
     * configuration file (e.g., log4j.properties or log4j2.xml), which determines
     * the output format, logging levels, and appenders used.
     */
    private static final Logger LOGGER = LogManager.getLogger(Application.class);
    /**
     * Represents the default size of the game board.
     * This value is used when a specific board size is not provided
     * or when the user opts for the default configuration.
     * The value must fall within valid board size constraints
     * (typically between 10 and 50 spaces).
     */
    private static final int DEFAULT_BOARD_SIZE = 16;
    /**
     * Represents the default number of rounds for the application.
     * This value is used as a fallback or standard configuration
     * when the number of rounds is not explicitly specified.
     */
    private static final int DEFAULT_ROUNDS = 20;
    /**
     * Represents the starting balance for each player in the game.
     * This is the amount of money each player begins with at the start of the game.
     */
    private static final int STARTING_BALANCE = 1000;

    private Application() {
        // Private constructor to prevent instantiation
    }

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
     * Prompts the user to enter a board size within a specified range or use a default value.
     * Continuously requests input until valid input is provided.
     *
     * @param scanner the scanner object used for reading user input
     * @return the board size entered by the user, or the default board size if no input is provided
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
                if (size >= 10 && size <= 50) {
                    return size;
                }
                System.out.println("Board size must be between 10 and 50.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    /**
     * Prompts the user to enter the number of players for the game, ensuring the input is
     * within the valid range of 2 to 10 players. Re-prompts until a valid input is provided.
     *
     * @param scanner a {@link Scanner} object used to read user input from the console
     * @return the valid number of players entered by the user (an integer between 2 and 10)
     */
    private static int getNumberOfPlayers(final Scanner scanner) {
        while (true) {
            System.out.print("Enter number of players (2-10): ");
            try {
                int numPlayers = Integer.parseInt(scanner.nextLine().trim());
                if (numPlayers >= 2 && numPlayers <= 10) {
                    return numPlayers;
                }
                System.out.println("Number of players must be between 2 and 10.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    /**
     * Displays the current state of the game, including the round number and the
     * details of each player such as their name, position, and balance.
     *
     * @param game the game instance containing information about the current round
     *             and the players participating in the game
     */
    private static void displayGameState(final Game game) {
        System.out.println("\nRound " + game.getRound() + ":");
        for (Player player : game.getPlayers()) {
            System.out.printf("%s - Position: %d, Balance: £%d%n",
                    player.getName(),
                    player.getPosition(),
                    player.getBalance());
        }
    }

    /**
     * Displays the final results of the game, including the overall winner(s) or
     * a tied outcome, as well as the final standings of all players with their balances.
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
            System.out.printf("Winner: %s with balance £%d%n",
                    winner.getName(),
                    winner.getBalance());
        } else {
            System.out.println("Game ended in a tie!");
            for (Player winner : winners) {
                System.out.printf("Tied winner: %s with balance £%d%n",
                        winner.getName(),
                        winner.getBalance());
            }
        }

        System.out.println("\nFinal Standings:");
        for (Player player : game.getPlayers()) {
            System.out.printf("%s - Final Balance: £%d%n",
                    player.getName(),
                    player.getBalance());
        }
    }
}
