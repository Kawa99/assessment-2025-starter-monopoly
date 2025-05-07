package com.cm6123.monopoly.dice;

import java.util.Random;

public class Dice {
  /**
   * Number of faces on the dice (set at creation).
   */
  private final Integer faces;
  /**
   * A Random instance used to generate random numbers to get
   * the result of dice rolls.
   */
  private final Random random;

  /**
   * Creates a die with the given number of faces.
   *
   * @param numberOfFaces must be greater than 0
   */
  public Dice(final Integer numberOfFaces) {
    if (numberOfFaces <= 0) {
      throw new IllegalArgumentException("Dice must have at least one face.");
    }
    this.faces = numberOfFaces;
    this.random = new Random();
  }

  /**
   * Rolls the dice to get a random value.
   *
   * @return an integer between 1 and the number of faces inclusive
   */
  public Integer roll() {
    return random.nextInt(faces) + 1;
  }

  /**
   * Gets the number of faces of this dice.
   *
   * @return the number of faces
   */
  public Integer getFaces() {
    return faces;
  }
}
