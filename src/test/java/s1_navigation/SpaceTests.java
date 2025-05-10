package com.cm6123.monopoly.game.spaces;

import com.cm6123.monopoly.game.Board;
import com.cm6123.monopoly.game.Game;
import com.cm6123.monopoly.game.Player;
import com.cm6123.monopoly.game.spaces.types.SpaceType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for Space and its implementations (Home and Road).
 */
class SpaceTests {

    private static final String HOME_NAME = "H";
    private static final String ROAD_NAME = "Space 1";
    private static final int STARTING_BALANCE = 1000;
    private static final int WAGE_AMOUNT = 200;

    private Home homeSpace;
    private Road roadSpace;
    private Player player;
    private Game game;
    private Board board;

    @BeforeEach
    void setUp() {
        homeSpace = new Home(HOME_NAME);
        roadSpace = new Road(ROAD_NAME);
        player = new Player("TestPlayer", STARTING_BALANCE);
        board = new Board(16);
        game = new Game(board, 20);

        // Add minimum required players
        game.addPlayer(player);
        game.addPlayer(new Player("Player2", STARTING_BALANCE));
    }

    @Test
    @DisplayName("Test Home space creation with valid name")
    void testHomeSpaceCreation() {
        // Assert
        assertNotNull(homeSpace, "Home space should be created successfully");
        assertEquals(HOME_NAME, homeSpace.getName(),
                "Home space name should match provided name");
        assertEquals(SpaceType.HOME, homeSpace.getType(),
                "Home space should have HOME type");
    }

    @Test
    @DisplayName("Test Road space creation with valid name")
    void testRoadSpaceCreation() {
        // Assert
        assertNotNull(roadSpace, "Road space should be created successfully");
        assertEquals(ROAD_NAME, roadSpace.getName(),
                "Road space name should match provided name");
        assertEquals(SpaceType.ROAD, roadSpace.getType(),
                "Road space should have ROAD type");
    }

    @Test
    @DisplayName("Test space types are correctly assigned")
    void testSpaceTypes() {
        // Test Home space type
        Space home = new Home("TestHome");
        assertEquals(SpaceType.HOME, home.getType(),
                "Home space should have HOME type");
        assertEquals('H', home.getType().getSymbol(),
                "Home space should have 'H' symbol");

        // Test Road space type
        Space road = new Road("TestRoad");
        assertEquals(SpaceType.ROAD, road.getType(),
                "Road space should have ROAD type");
        assertEquals('R', road.getType().getSymbol(),
                "Road space should have 'R' symbol");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "\n"})
    @DisplayName("Test space creation with invalid names")
    void testInvalidSpaceName(String invalidName) {
        // Assert
        assertThrows(IllegalArgumentException.class,
                () -> new Home(invalidName),
                "Creating Home space with invalid name should throw IllegalArgumentException");

        assertThrows(IllegalArgumentException.class,
                () -> new Road(invalidName),
                "Creating Road space with invalid name should throw IllegalArgumentException");
    }

    @Test
    @DisplayName("Test landing on Home space")
    void testHomeSpaceLanding() {
        // Arrange
        int initialBalance = player.getBalance();

        // Act
        homeSpace.landOn(player, game, 0);  // dice roll doesn't matter for Home space

        // Assert
        assertEquals(initialBalance + WAGE_AMOUNT, player.getBalance(),
                "Player should receive wage when landing on Home");
    }

    @Test
    @DisplayName("Test landing on Road space")
    void testRoadSpaceLanding() {
        // Arrange
        int initialBalance = player.getBalance();

        // Act
        roadSpace.landOn(player, game, 0);  // dice roll doesn't matter for Road space

        // Assert
        assertEquals(initialBalance, player.getBalance(),
                "Player balance should not change when landing on Road");
    }

    @Test
    @DisplayName("Test Home space with different name")
    void testHomeSpaceWithDifferentName() {
        // Arrange
        String customName = "Custom Home";
        Home customHome = new Home(customName);

        // Assert
        assertEquals(customName, customHome.getName(),
                "Home space should accept custom name");
        assertEquals(SpaceType.HOME, customHome.getType(),
                "Home space type should be HOME regardless of name");
    }

    @Test
    @DisplayName("Test Road space with different name")
    void testRoadSpaceWithDifferentName() {
        // Arrange
        String customName = "Custom Road";
        Road customRoad = new Road(customName);

        // Assert
        assertEquals(customName, customRoad.getName(),
                "Road space should accept custom name");
        assertEquals(SpaceType.ROAD, customRoad.getType(),
                "Road space type should be ROAD regardless of name");
    }

    @Test
    @DisplayName("Test multiple landings on Home space")
    void testMultipleHomeSpaceLandings() {
        // Arrange
        int initialBalance = player.getBalance();

        // Act - land multiple times
        homeSpace.landOn(player, game, 0);
        homeSpace.landOn(player, game, 0);
        homeSpace.landOn(player, game, 0);

        // Assert
        assertEquals(initialBalance + (WAGE_AMOUNT * 3), player.getBalance(),
                "Player should receive wage for each landing on Home");
    }

    @Test
    @DisplayName("Test space type immutability")
    void testSpaceTypeImmutability() {
        // Arrange
        Space home = new Home("TestHome");
        Space road = new Road("TestRoad");

        // Assert
        SpaceType homeType = home.getType();
        SpaceType roadType = road.getType();

        assertEquals(SpaceType.HOME, homeType,
                "Home space type should remain HOME");
        assertEquals(SpaceType.ROAD, roadType,
                "Road space type should remain ROAD");
    }
}