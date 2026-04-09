package com.example.testmototrip;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TripConcurrencyBonusTest {

    @Test
    void concurrentJoin_bonusScenario_shouldCompleteWithoutDeadlock() throws Exception {
        Trip trip = new Trip("Concurrent", 1, false);
        User u1 = new User("U1", false);
        User u2 = new User("U2", false);

        ExecutorService pool = Executors.newFixedThreadPool(2);

        Callable<Boolean> c1 = () -> {
            try {
                trip.join(u1);
                return true;
            } catch (RuntimeException ex) {
                return false;
            }
        };

        Callable<Boolean> c2 = () -> {
            try {
                trip.join(u2);
                return true;
            } catch (RuntimeException ex) {
                return false;
            }
        };

        List<Future<Boolean>> futures = new ArrayList<>();
        futures.add(pool.submit(c1));
        futures.add(pool.submit(c2));

        pool.shutdown();
        assertTrue(pool.awaitTermination(2, TimeUnit.SECONDS));

        int successCount = 0;
        for (Future<Boolean> future : futures) {
            if (future.get()) {
                successCount++;
            }
        }

        List<User> participants = trip.getParticipants();

        assertEquals(successCount, participants.size());
        assertTrue(successCount >= 1 && successCount <= 2);
    }
}
