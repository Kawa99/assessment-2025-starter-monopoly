package com.cm6123.monopoly.game;

import com.cm6123.monopoly.game.spaces.Court;
import com.cm6123.monopoly.game.spaces.Property;
import com.cm6123.monopoly.game.spaces.Road;
import com.cm6123.monopoly.game.spaces.Space;
import com.cm6123.monopoly.game.spaces.types.SpaceType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doNothing;

class CourtTests {

    @Nested
    @DisplayName("Court Space Tests")
    class CourtSpaceTests {
        private Court courtSpace;
        private Player player;
        private Game game;
        private Board board;

        @BeforeEach
        void setup() {
            courtSpace = new Court("Test Court");
            board = new Board(16);
            game = new Game(board, 20);
            player = new Player("TestPlayer", 1000);
            game.addPlayer(player);
            game.addPlayer(new Player("Player2", 1000)); // Need 2 players minimum
        }

        @Test
        @DisplayName("Court space should have correct type")
        void courtSpaceHasCorrectType() {
            assertEquals(SpaceType.COURT, courtSpace.getType());
        }

        @Test
        @DisplayName("Court space should have correct name")
        void courtSpaceHasCorrectName() {
            assertEquals("Test Court", courtSpace.getName());
        }

        @Test
        @DisplayName("Landing on court gives compensation and starts jury service")
        void landingOnCourtGivesCompensationAndStartsJuryService() {
            int initialBalance = player.getBalance();
            courtSpace.landOn(player, game, 0);

            assertEquals(initialBalance + 100, player.getBalance());
            assertTrue(game.isInJuryService(player));
            assertEquals(2, game.getJuryServiceTurnsRemaining(player));
        }
    }

    @Nested
    @DisplayName("Court Placement Tests")
    class CourtPlacementTests {
        @Test
        @DisplayName("Small board (10 spaces) should have one court")
        void smallBoardHasOneCourt() {
            List<Space> spaces = new ArrayList<>();
            // Initialize spaces with roads
            for (int i = 0; i < 10; i++) {
                spaces.add(new Road("Road " + i));
            }

            Court.placeCourtSpaces(spaces, 10);

            long courtCount = spaces.stream()
                    .filter(space -> space.getType() == SpaceType.COURT)
                    .count();

            assertEquals(1, courtCount);
        }

        @Test
        @DisplayName("Large board (25+ spaces) should have two courts")
        void largeBoardHasTwoCourts() {
            List<Space> spaces = new ArrayList<>();
            // Initialize spaces with roads
            for (int i = 0; i < 25; i++) {
                spaces.add(new Road("Road " + i));
            }

            Court.placeCourtSpaces(spaces, 25);

            long courtCount = spaces.stream()
                    .filter(space -> space.getType() == SpaceType.COURT)
                    .count();

            assertEquals(2, courtCount);
        }

        @Test
        @DisplayName("Courts should maintain minimum spacing")
        void courtsMaintenanceMinimumSpacing() {
            Board board = new Board(25);
            List<Space> spaces = board.getSpaces();

            // Find all court positions
            List<Integer> courtPositions = new ArrayList<>();
            for (int i = 0; i < spaces.size(); i++) {
                if (spaces.get(i).getType() == SpaceType.COURT) {
                    courtPositions.add(i);
                }
            }

            // Check minimum spacing between courts
            if (courtPositions.size() > 1) {
                for (int i = 0; i < courtPositions.size() - 1; i++) {
                    int spacing = courtPositions.get(i + 1) - courtPositions.get(i);
                    assertTrue(spacing >= 5);
                }
            }
        }
    }

    @Nested
    @DisplayName("Jury Service Tests")
    class JuryServiceTests {
        private Game game;
        private Player player;
        private Board board;

        @BeforeEach
        void setup() {
            board = new Board(16);
            game = new Game(board, 20);
            player = new Player("TestPlayer", 1000);
            game.addPlayer(player);
            game.addPlayer(new Player("Player2", 1000));

            // Mock all property spaces to avoid scanner input
            mockPropertySpaces(board);
        }

        /**
         * Mocks all property spaces on the board to prevent them from
         * calling offerPropertyPurchase during tests.
         */
        private void mockPropertySpaces(Board board) {
            List<Space> spaces = board.getSpaces();
            for (int i = 0; i < spaces.size(); i++) {
                Space space = spaces.get(i);
                if (space instanceof Property) {
                    Property property = (Property) space;

                    // Creates a spy for the property
                    Property propertySpy = Mockito.spy(property);

                    // Make landOn do nothing
                    doNothing().when(propertySpy).landOn(any(Player.class), any(Game.class), anyInt());

                    // Replace the original property with our spy
                    try {
                        java.lang.reflect.Field spacesField = Board.class.getDeclaredField("spaces");
                        spacesField.setAccessible(true);
                        List<Space> boardSpaces = (List<Space>) spacesField.get(board);
                        boardSpaces.set(i, propertySpy);
                    } catch (Exception e) {
                        System.err.println("Failed to replace property: " + e.getMessage());
                    }
                }
            }
        }

        @Test
        @DisplayName("Complete court landing and jury service cycle")
        void completeCourtCycle() {
            Board board = new Board(16);
            Game game = new Game(board, 20);
            Player player1 = new Player("Player1", 1000);
            Player player2 = new Player("Player2", 1000);
            game.addPlayer(player1);
            game.addPlayer(player2);

            // Mock all property spaces to avoid scanner input
            mockPropertySpaces(board);

            // Find a court space
            List<Space> spaces = board.getSpaces();
            int courtPosition = -1;
            for (int i = 0; i < spaces.size(); i++) {
                if (spaces.get(i).getType() == SpaceType.COURT) {
                    courtPosition = i;
                    break;
                }
            }

            assertTrue(courtPosition >= 0, "Court space should exist on board");

            // Place player on court space
            player1.setPosition(courtPosition + 1); // +1 because positions are 1-based
            int initialBalance = player1.getBalance();

            // Trigger court space action
            spaces.get(courtPosition).landOn(player1, game, 0);

            // Verify immediate effects
            assertEquals(initialBalance + 100, player1.getBalance());
            assertTrue(game.isInJuryService(player1));
            assertEquals(2, game.getJuryServiceTurnsRemaining(player1));

            // Verify position remains unchanged during service
            int positionInCourt = player1.getPosition();
            game.playRound();
            assertEquals(positionInCourt, player1.getPosition());
            game.playRound();
            assertEquals(positionInCourt, player1.getPosition());

            // Verify player can move after service
            game.playRound();
            assertTrue(player1.getPosition() >= 0 && player1.getPosition() <= board.getBoardSize());
        }

        @Test
        @DisplayName("Player cannot start jury service while already serving")
        void cannotStartJuryServiceWhileServing() {
            game.startJuryService(player);
            int initialTurnsRemaining = game.getJuryServiceTurnsRemaining(player);

            // Try to start jury service again
            game.startJuryService(player);

            assertEquals(initialTurnsRemaining, game.getJuryServiceTurnsRemaining(player));
        }

        @Test
        @DisplayName("Jury service status message is correct")
        void juryServiceStatusMessageIsCorrect() {
            game.startJuryService(player);

            assertEquals(" (In Jury Service: 2 turns remaining)",
                    game.getJuryServiceStatus(player));

            // Simulate a turn
            game.playRound();
            assertEquals(" (In Jury Service: 1 turn remaining)",
                    game.getJuryServiceStatus(player));

            // Complete jury service
            game.playRound();
            assertEquals("", game.getJuryServiceStatus(player));
        }

        @Test
        @DisplayName("Player position should not change during jury service")
        void positionUnchangedDuringJuryService() {
            int initialPosition = player.getPosition();
            game.startJuryService(player);

            game.playRound();
            assertEquals(initialPosition, player.getPosition());

            game.playRound();
            assertEquals(initialPosition, player.getPosition());
        }

        @Test
        @DisplayName("Jury service should properly clean up after completion")
        void juryServiceCleanup() {
            game.startJuryService(player);

            // Verify initial state
            assertTrue(game.isInJuryService(player));
            assertEquals(2, game.getJuryServiceTurnsRemaining(player));

            // Complete the jury service
            game.playRound(); // First turn
            game.playRound(); // Second turn

            // Verify the cleanup
            assertFalse(game.isInJuryService(player));
            assertEquals(0, game.getJuryServiceTurnsRemaining(player));
            assertEquals("", game.getJuryServiceStatus(player));

            // Verify the player can move on next turn
            int initialPosition = player.getPosition();
            game.playRound();
            assertNotEquals(initialPosition, player.getPosition(),
                    "Player should be able to move after jury service completion");
        }

        @Test
        @DisplayName("Jury service should last exactly two turns")
        void juryServiceLastsTwoTurns() {
            game.startJuryService(player);

            assertEquals(2, game.getJuryServiceTurnsRemaining(player));
            assertTrue(game.isInJuryService(player));

            // Simulate first turn
            game.playRound();
            assertEquals(1, game.getJuryServiceTurnsRemaining(player));
            assertTrue(game.isInJuryService(player));

            // Simulate second turn
            game.playRound();
            assertEquals(0, game.getJuryServiceTurnsRemaining(player));
            assertFalse(game.isInJuryService(player));
        }
    }
}