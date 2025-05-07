package com.cm6123.monopoly.game;

import com.cm6123.monopoly.dice.Dice;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

public class Game {
    /**
     * Logger used for logging messages and events related to the execution of the Game class.
     * This instance provides consistent logging functionality throughout the class's methods,
     * enabling debug, info, warning, and error level messages to be recorded.
     */
    private static final Logger LOGGER = LogManager.getLogger(Game.class);
    /**
     * Represents the game board used in the game.
     * This instance of the {@code Board} defines the structure on which players interact during the game.
     * The board includes a collection of spaces and offers functionalities such as determining whether players
     * pass or land on the "Home" space.
     *
     * Used as the primary reference for game logic related to position tracking and space management.
     */
    private final Board board;
    /**
     * Represents the list of players participating in the game.
     * This list contains Player objects and is initialized as an empty list.
     * Players are added to this list through the addPlayer method.
     * The list is utilized for managing the game’s players, including
     * tracking their actions, turns, and statuses throughout the gameplay.
     *
     * This field is final, indicating that the reference to the list cannot be changed,
     * but the contents of the list can be modified (e.g., players can be added or removed).
     */
    private final List<Player> players = new ArrayList<>();
    /**
     * Represents one of the dice used in the game.
     * This die has six faces and can generate random numbers between 1 and 6, inclusive.
     * It is instantiated as an immutable and final component of the game logic.
     */
    private final Dice dice1 = new Dice(6);
    /**
     * Represents the second dice used in the game. This dice has 6 faces and is a crucial part of the gameplay.
     * It is used to determine random outcomes such as player movement or other game mechanics that rely on randomization.
     */
    private final Dice dice2 = new Dice(6);
    /**
     * Represents the index of the current player in the game.
     * This variable is used to track which player's turn it is during the game.
     *
     * The index corresponds to the position of the player in the list of players.
     * It is initially set to 0 (first player) and updated as the game progresses.
     */
    private int currentPlayerIndex = 0;
    /**
     * Represents the current round of the game.
     *
     * This variable tracks the ongoing round number, starting from 1.
     * It is incremented as the game progresses, up to the configured maximum number of rounds.
     */
    private int round = 1;
    /**
     * Represents the maximum number of rounds that the game will play.
     * This variable is used to limit the game's duration and determine
     * when the game should end.
     */
    private final int maxRounds;
    /**
     * Indicates whether the game has ended.
     *
     * This variable is set to {@code true} when the game concludes, either by reaching the maximum number of
     * rounds or satisfying any other ending condition defined in the game rules. It is initially set to {@code false}.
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
     * Plays a single round of the game.
     *
     * @return true if the game should continue, false if it should end
     */
    public boolean playRound() {
        if (gameEnded || round > maxRounds || players.size() <= 1) {
            endGame();  // Make sure game ends
            return false;
        }

        int remainingPlayers = players.size();
        for (int i = 0; i < remainingPlayers; i++) {
            Player currentPlayer = players.get(currentPlayerIndex);
            int roll1 = dice1.roll();
            int roll2 = dice2.roll();
            int totalRoll = roll1 + roll2;

            if (currentPlayer.move(totalRoll, board.getNumberOfSpaces())) {
                currentPlayer.passGo();
            }

            board.getSpace(currentPlayer.getPosition()).landOn(currentPlayer, this, totalRoll);
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        }

        round++;

        if (round >= maxRounds) {  // Changed from > to >=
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

        // Find maximum balance
        int maxBalance = players.stream()
                .mapToInt(Player::getBalance)
                .max()
                .orElse(0);

        // Add all players with maximum balance
        players.stream()
                .filter(p -> p.getBalance() == maxBalance)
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
}
