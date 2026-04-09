package com.example.testmototrip;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TripTest {

    @Test
    void join_shouldAddParticipant() {
        Trip trip = new Trip("Alps", 2, false);
        User user = new User("Alice", false);

        trip.join(user);

        List<User> participants = trip.getParticipants();
        assertEquals(1, participants.size());
        assertEquals(1, participants.stream().filter(u -> u == user).count());
    }

    @Test
    void join_shouldThrow_whenTripFull() {
        Trip trip = new Trip("Full", 1, false);
        trip.join(new User("U1", false));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> trip.join(new User("U2", false)));

        assertEquals("Trip full", ex.getMessage());
    }

    @Test
    void join_shouldThrow_whenPremiumRequired() {
        Trip trip = new Trip("Premium", 2, true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> trip.join(new User("Free", false)));

        assertEquals("Premium required", ex.getMessage());
    }

    @Test
    void join_shouldThrow_whenTripAlreadyStarted() {
        Trip trip = new Trip("Started", 2, false);
        trip.join(new User("First", false));
        trip.start();

        RuntimeException ex = assertThrows(RuntimeException.class, () -> trip.join(new User("Late", false)));

        assertEquals("Trip already started", ex.getMessage());
    }

    @Test
    void start_shouldThrow_whenNoParticipants() {
        Trip trip = new Trip("Empty", 2, false);

        RuntimeException ex = assertThrows(RuntimeException.class, trip::start);

        assertEquals("No participants", ex.getMessage());
    }

    @Test
    void start_shouldSetStartedToTrue() {
        Trip trip = new Trip("Ready", 2, false);
        trip.join(new User("Rider", false));

        trip.start();

        assertTrue(trip.isStarted());
    }
}
