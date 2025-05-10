package com.cm6123.monopoly.dice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for the Dice implementation.
 */
class DiceTests {

    private static final int STANDARD_FACES = 6;
    private Dice dice;

    @BeforeEach
    void setUp() {
        dice = new Dice(STANDARD_FACES);
    }

    @Test
    @DisplayName("Test dice creation with valid number of faces")
    void testDiceCreation() {
        // Arrange & Act
        Dice testDice = new Dice(STANDARD_FACES);

        // Assert
        assertNotNull(testDice, "Dice should be created successfully");
        assertEquals(STANDARD_FACES, testDice.getFaces(),
                "Dice should have the specified number of faces");
    }

    @Test
    @DisplayName("Test dice roll returns value within valid range")
    void testDiceRollRange() {
        // Arrange - using dice from setUp

        // Act & Assert
        for (int i = 0; i < 100; i++) {
            int roll = dice.roll();
            assertTrue(roll >= 1 && roll <= STANDARD_FACES,
                    String.format("Roll value %d should be between 1 and %d", roll, STANDARD_FACES));
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -5, -100})
    @DisplayName("Test dice creation with invalid number of faces")
    void testInvalidDiceFaces(int invalidFaces) {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Dice(invalidFaces),
                "Creating dice with " + invalidFaces + " faces should throw IllegalArgumentException"
        );

        assertEquals("Dice must have at least one face.", exception.getMessage(),
                "Exception message should match expected");
    }

    @Test
    @DisplayName("Test multiple rolls produce all possible values")
    void testMultipleRolls() {
        // Arrange
        boolean[] observed = new boolean[STANDARD_FACES + 1]; // Index 0 won't be used
        int numberOfRolls = 1000;  // Large number of rolls to ensure high probability of all values

        // Act
        for (int i = 0; i < numberOfRolls; i++) {
            observed[dice.roll()] = true;
        }

        // Assert
        // Check each possible face value has been rolled at least once
        for (int face = 1; face <= STANDARD_FACES; face++) {
            assertTrue(observed[face],
                    String.format("Value %d was never rolled in %d attempts", face, numberOfRolls));
        }
    }

    @Test
    @DisplayName("Test dice with non-standard number of faces")
    void testNonStandardDice() {
        // Arrange
        int faces = 12;  // Testing with a 12-sided die
        Dice d12 = new Dice(faces);

        // Act & Assert
        for (int i = 0; i < 100; i++) {
            int roll = d12.roll();
            assertTrue(roll >= 1 && roll <= faces,
                    String.format("Roll value %d should be between 1 and %d", roll, faces));
        }
    }

    @Test
    @DisplayName("Test dice with minimum valid faces (1)")
    void testMinimumFaceDice() {
        // Arrange
        Dice singleFaceDice = new Dice(1);

        // Act & Assert
        for (int i = 0; i < 10; i++) {
            assertEquals(1, singleFaceDice.roll(),
                    "Single-faced dice should always return 1");
        }
    }
}