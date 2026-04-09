package com.example.testmototrip;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class TripRepositoryIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TripRepository tripRepository;

    @BeforeEach
    void cleanupBefore() {
        tripRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void shouldPersistUserAndTrip() {
        User user = userRepository.save(new User("Alice", true));
        Trip trip = tripRepository.save(new Trip("Corsica", 3, true));

        assertEquals(1, userRepository.count());
        assertEquals(1, tripRepository.count());
        assertEquals(3, trip.remainingPlaces());
        assertTrue(user.canJoinPremium());
    }

    @Test
    void shouldPersistTripUserRelation() {
        User user = userRepository.save(new User("Bob", false));
        Trip trip = new Trip("Pyrenees", 2, false);
        trip.join(user);
        tripRepository.save(trip);

        Trip reloaded = tripRepository.findAll().get(0);

        List<User> participants = reloaded.getParticipants();
        assertEquals(1, participants.size());
    }
}
