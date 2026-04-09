package com.example.testmototrip;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserTest {

    @Test
    void addPoints_shouldIncreasePoints() {
        User user = new User("Alice", false);

        user.addPoints(10);
        user.addPoints(5);

        assertEquals(15, user.getPoints());
    }

    @Test
    void canJoinPremium_shouldBeTrue_forPremiumUser() {
        User user = new User("Bob", true);

        assertTrue(user.canJoinPremium());
    }

    @Test
    void canJoinPremium_shouldBeFalse_forNonPremiumUser() {
        User user = new User("Charlie", false);

        assertFalse(user.canJoinPremium());
    }

    @ParameterizedTest
    @CsvSource({
            "0,0",
            "5,5",
            "10,10",
            "20,20"
    })
    void addPoints_parameterized(int toAdd, int expected) {
        User user = new User("Param", false);

        user.addPoints(toAdd);

        assertEquals(expected, user.getPoints());
    }
}
