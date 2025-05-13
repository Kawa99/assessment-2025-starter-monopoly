package com.cm6123.monopoly.game.spaces;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.cm6123.monopoly.game.spaces.types.PropertyType;
import com.cm6123.monopoly.game.spaces.types.SpaceType;

class PropertyTests {

    @Test
    void testPropertyCreation() {
        String name = "Test Property";
        int price = 200;
        int rental = 15;

        Property property = new Property(name, price, rental);

        assertEquals(name, property.getName());
        assertEquals(price, property.getPurchasePrice());
        assertEquals(rental, property.getRentalValue());
        assertEquals(SpaceType.PROPERTY, property.getType());
        assertNull(property.getOwner());
        assertFalse(property.isOwned());
    }

    @Test
    void testPropertyTypeEnum() {
        // Validate all property types have valid values
        for (PropertyType type : PropertyType.values()) {
            // Check name is not null or empty
            assertNotNull(type.getName());
            assertFalse(type.getName().isEmpty());

            // Check purchase price is within limits
            assertTrue(type.getPurchasePrice() > 0);
            assertTrue(type.getPurchasePrice() <= 500);

            // Check rental value is within limits (10% of purchase price)
            assertTrue(type.getRentalValue() > 0);
            assertTrue(type.getRentalValue() <= type.getPurchasePrice() * 0.1);

            // Check property creation from type works
            Property property = type.createProperty();
            assertEquals(type.getName(), property.getName());
            assertEquals(type.getPurchasePrice(), property.getPurchasePrice());
            assertEquals(type.getRentalValue(), property.getRentalValue());
        }
    }

    @Test
    void testPropertyValidation() {
        // Test invalid purchase price (negative)
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new Property("Invalid Property", -100, 10);
        });
        assertTrue(exception.getMessage().contains("Purchase price must be positive"));

        // Test invalid purchase price (exceeds maximum)
        exception = assertThrows(IllegalArgumentException.class, () -> {
            new Property("Invalid Property", 600, 10);
        });
        assertTrue(exception.getMessage().contains("Purchase price cannot exceed"));

        // Test invalid rental value (negative)
        exception = assertThrows(IllegalArgumentException.class, () -> {
            new Property("Invalid Property", 200, -10);
        });
        assertTrue(exception.getMessage().contains("Rental value must be positive"));

        // Test invalid rental value (exceeds 10% of purchase price)
        exception = assertThrows(IllegalArgumentException.class, () -> {
            new Property("Invalid Property", 200, 25);
        });
        assertTrue(exception.getMessage().contains("Rental value cannot exceed 10% of purchase price"));
    }
}