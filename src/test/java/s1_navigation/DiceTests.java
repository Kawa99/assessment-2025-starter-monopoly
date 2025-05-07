package com.cm6123.monopoly.dice;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DiceTest {

    @Test
    void testInvalidZeroFaces() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                () -> new Dice(0));
        assertTrue(exception.getMessage().contains("at least one face"));
    }

    @Test
    void testInvalidNegativeFaces() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                () -> new Dice(-1));
        assertTrue(exception.getMessage().contains("at least one face"));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 6, 10, 20})
    void testValidFaces(int faces) {
        Dice dice = new Dice(faces);
        assertEquals(faces, dice.getFaces());
    }

    @Test
    void testRollRange() {
        Dice dice = new Dice(6);
        for (int i = 0; i < 1000; i++) {
            int roll = dice.roll();
            assertTrue(roll >= 1 && roll <= 6,
                    "Roll value " + roll + " is outside valid range [1,6]");
        }
    }

    @Test
    void testRollDistribution() {
        Dice dice = new Dice(6);
        int[] counts = new int[6];
        int rolls = 10000;

        // Roll many times
        for (int i = 0; i < rolls; i++) {
            counts[dice.roll() - 1]++;
        }

        // Check that each number appears roughly the expected number of times
        double expectedCount = rolls / 6.0;
        double tolerance = rolls * 0.1; // 10% tolerance

        for (int i = 0; i < 6; i++) {
            assertTrue(Math.abs(counts[i] - expectedCount) < tolerance,
                    "Dice roll distribution appears non-uniform");
        }
    }

    @Test
    void testDiceIndependence() {
        Dice dice1 = new Dice(6);
        Dice dice2 = new Dice(6);
        Set<Integer> dice1Results = new HashSet<>();
        Set<Integer> dice2Results = new HashSet<>();

        // Roll each dice many times
        for (int i = 0; i < 100; i++) {
            dice1Results.add(dice1.roll());
            dice2Results.add(dice2.roll());
        }

        assertTrue(dice1Results.size() > 1, "First dice not generating multiple values");
        assertTrue(dice2Results.size() > 1, "Second dice not generating multiple values");
    }

    @Test
    void testSingleFaceDice() {
        Dice dice = new Dice(1);
        for (int i = 0; i < 10; i++) {
            assertEquals(1, dice.roll(), "Single-faced dice should always return 1");
        }
    }

    @Test
    void testLargeFaceDice() {
        int faces = 100;
        Dice dice = new Dice(faces);
        Set<Integer> results = new HashSet<>();

        // Roll many times and collect unique results
        for (int i = 0; i < 1000; i++) {
            int roll = dice.roll();
            assertTrue(roll >= 1 && roll <= faces);
            results.add(roll);
        }

        // Should see a good number of different results
        assertTrue(results.size() > faces / 2,
                "Large-faced dice not producing enough unique values");
    }
}
