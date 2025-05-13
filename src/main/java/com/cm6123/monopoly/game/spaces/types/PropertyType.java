package com.cm6123.monopoly.game.spaces.types;

import com.cm6123.monopoly.game.spaces.Property;

/**
 * Defines standard properties in the game with their purchase prices and rental values.
 * Based on traditional London Monopoly properties.
 */
public enum PropertyType {
    /**
     * Brown property: Old Kent Road.
     * The cheapest property on the board with a purchase price of £60 and rental of £2.
     */
    OLD_KENT_ROAD("Old Kent Road", 60, 2),

    /**
     * Brown property: Whitechapel Road.
     * A low-cost property with a purchase price of £60 and rental of £4.
     */
    WHITECHAPEL_ROAD("Whitechapel Road", 60, 4),

    /**
     * Light blue property: The Angel Islington.
     * A mid-low tier property with a purchase price of £100 and rental of £6.
     */
    THE_ANGEL_ISLINGTON("The Angel Islington", 100, 6),

    /**
     * Light blue property: Euston Road.
     * A mid-low tier property with a purchase price of £100 and rental of £6.
     */
    EUSTON_ROAD("Euston Road", 100, 6),

    /**
     * Light blue property: Pentonville Road.
     * The most expensive light blue property with a purchase price of £120 and rental of £8.
     */
    PENTONVILLE_ROAD("Pentonville Road", 120, 8),

    /**
     * Pink property: Pall Mall.
     * A middle tier property with a purchase price of £140 and rental of £10.
     */
    PALL_MALL("Pall Mall", 140, 10),

    /**
     * Pink property: Whitehall.
     * A middle tier property with a purchase price of £140 and rental of £10.
     */
    WHITEHALL("Whitehall", 140, 10),

    /**
     * Pink property: Northumberland Avenue.
     * The most expensive pink property with a purchase price of £160 and rental of £12.
     */
    NORTHUMBERLAND_AVENUE("Northumberland Avenue", 160, 12),

    /**
     * Orange property: Bow Street.
     * A middle tier property with a purchase price of £180 and rental of £14.
     */
    BOW_STREET("Bow Street", 180, 14),

    /**
     * Orange property: Marlborough Street.
     * A middle tier property with a purchase price of £180 and rental of £14.
     */
    MARLBOROUGH_STREET("Marlborough Street", 180, 14),

    /**
     * Orange property: Vine Street.
     * The most expensive orange property with a purchase price of £200 and rental of £16.
     */
    VINE_STREET("Vine Street", 200, 16),

    /**
     * Red property: The Strand.
     * A mid-high tier property with a purchase price of £220 and rental of £18.
     */
    THE_STRAND("The Strand", 220, 18),

    /**
     * Red property: Fleet Street.
     * A mid-high tier property with a purchase price of £220 and rental of £18.
     */
    FLEET_STREET("Fleet Street", 220, 18),

    /**
     * Red property: Trafalgar Square.
     * The most expensive red property with a purchase price of £240 and rental of £20.
     */
    TRAFALGAR_SQUARE("Trafalgar Square", 240, 20),

    /**
     * Yellow property: Leicester Square.
     * A high tier property with a purchase price of £260 and rental of £22.
     */
    LEICESTER_SQUARE("Leicester Square", 260, 22),

    /**
     * Yellow property: Coventry Street.
     * A high tier property with a purchase price of £260 and rental of £22.
     */
    COVENTRY_STREET("Coventry Street", 260, 22),

    /**
     * Yellow property: Piccadilly.
     * The most expensive yellow property with a purchase price of £280 and rental of £24.
     */
    PICCADILLY("Piccadilly", 280, 24),

    /**
     * Green property: Regent Street.
     * A premium property with a purchase price of £300 and rental of £26.
     */
    REGENT_STREET("Regent Street", 300, 26),

    /**
     * Green property: Oxford Street.
     * A premium property with a purchase price of £300 and rental of £26.
     */
    OXFORD_STREET("Oxford Street", 300, 26),

    /**
     * Green property: Bond Street.
     * The most expensive green property with a purchase price of £320 and rental of £28.
     */
    BOND_STREET("Bond Street", 320, 28),

    /**
     * Dark blue property: Park Lane.
     * One of the most expensive properties with a purchase price of £350 and rental of £35.
     */
    PARK_LANE("Park Lane", 350, 35),

    /**
     * Dark blue property: Mayfair.
     * The most expensive property on the board with a purchase price of £400 and rental of £40.
     */
    MAYFAIR("Mayfair", 400, 40);

    /**
     * The name of the property.
     */
    private final String name;

    /**
     * The purchase price of the property.
     */
    private final int purchasePrice;

    /**
     * The rental value of the property.
     */
    private final int rentalValue;

    /**
     * Creates a property type with its name, purchase price, and rental value.
     *
     * @param propertyName the name of the property
     * @param price the purchase price of the property
     * @param rental the rental value of the property
     */
    PropertyType(final String propertyName, final int price, final int rental) {
        this.name = propertyName;
        this.purchasePrice = price;
        this.rentalValue = rental;
    }

    /**
     * Gets the name of the property.
     *
     * @return the property name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the purchase price of the property.
     *
     * @return the purchase price
     */
    public int getPurchasePrice() {
        return purchasePrice;
    }

    /**
     * Gets the rental value of the property.
     *
     * @return the rental value
     */
    public int getRentalValue() {
        return rentalValue;
    }

    /**
     * Creates a Property instance from this property type.
     *
     * @return a new Property instance
     */
    public Property createProperty() {
        return new Property(name, purchasePrice, rentalValue);
    }
}
