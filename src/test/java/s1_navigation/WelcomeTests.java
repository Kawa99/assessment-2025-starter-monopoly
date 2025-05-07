package com.cm6123.monopoly.s1_navigation;

import com.cm6123.monopoly.game.Welcome;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

class WelcomeTest {

    // Use UTC time zone for consistent testing
    private static final ZoneOffset UTC = ZoneOffset.UTC;

    @Test
    void testMorningWelcomeMessage() {
        // Use 9 AM UTC explicitly
        Clock mockClock = Clock.fixed(
                Instant.parse("2024-01-01T09:00:00Z"),
                UTC
        );

        Welcome welcome = new Welcome(mockClock);
        String message = welcome.welcomeMessage();

        assertEquals("morning, Welcome to Monopoly!", message);
    }

    @Test
    void testAfternoonWelcomeMessage() {
        // Use 2 PM UTC explicitly
        Clock mockClock = Clock.fixed(
                Instant.parse("2024-01-01T14:00:00Z"),
                UTC
        );

        Welcome welcome = new Welcome(mockClock);
        String message = welcome.welcomeMessage();

        assertEquals("afternoon, Welcome to Monopoly!", message);
    }

    @Test
    void testNoonWelcomeMessage() {
        // Use 12 PM UTC explicitly
        Clock mockClock = Clock.fixed(
                Instant.parse("2024-01-01T12:00:00Z"),
                UTC
        );

        Welcome welcome = new Welcome(mockClock);
        String message = welcome.welcomeMessage();

        assertEquals("afternoon, Welcome to Monopoly!", message);
    }

    @Test
    void testEarlyMorningWelcomeMessage() {
        // Use midnight UTC explicitly
        Clock mockClock = Clock.fixed(
                Instant.parse("2024-01-01T00:00:00Z"),
                UTC
        );

        Welcome welcome = new Welcome(mockClock);
        String message = welcome.welcomeMessage();

        assertEquals("morning, Welcome to Monopoly!", message);
    }

    @Test
    void testLateAfternoonWelcomeMessage() {
        // Use 11:59 PM UTC explicitly
        Clock mockClock = Clock.fixed(
                Instant.parse("2024-01-01T23:59:00Z"),
                UTC
        );

        Welcome welcome = new Welcome(mockClock);
        String message = welcome.welcomeMessage();

        assertEquals("afternoon, Welcome to Monopoly!", message);
    }

    @Test
    void testDefaultConstructorCreatesValidMessage() {
        Welcome welcome = new Welcome();
        String message = welcome.welcomeMessage();

        assertTrue(
                message.startsWith("morning") || message.startsWith("afternoon"),
                "Message should start with either 'morning' or 'afternoon'"
        );
        assertTrue(
                message.endsWith("Welcome to Monopoly!"),
                "Message should end with 'Welcome to Monopoly!'"
        );
    }
}