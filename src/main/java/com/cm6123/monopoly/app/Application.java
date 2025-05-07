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
    // to-do: the game shouldn't end until there is a winner this is ignored for now until later stages
    private static final int DEFAULT_ROUNDS = 20;
    /**
     * Starting balance for each player.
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
     * Displays the round number and each player's name, position, and balance.
     *
     * @param game the current game instance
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
