package com.example.testmototrip;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TripServiceTest {

    @Mock
    private TripRepository tripRepo;

    @Mock
    private UserRepository userRepo;

    @InjectMocks
    private TripService service;

    @Test
    void createTrip_shouldSave_whenCapacityValid() {
        when(tripRepo.save(any(Trip.class))).thenAnswer(inv -> inv.getArgument(0));

        Trip result = service.createTrip("Road", 3, false);

        verify(tripRepo).save(any(Trip.class));
        assertEquals(3, result.getMaxParticipants());
    }

    @Test
    void createTrip_shouldThrow_whenCapacityInvalid() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.createTrip("Invalid", 0, false));

        assertEquals("Invalid capacity", ex.getMessage());
        verify(tripRepo, never()).save(any(Trip.class));
    }

    @Test
    void joinTrip_shouldSaveTrip_whenUserAndTripExist() {
        Trip trip = new Trip("Joinable", 2, false);
        User user = new User("Alice", false);

        when(tripRepo.save(any(Trip.class))).thenAnswer(inv -> inv.getArgument(0));
        when(tripRepo.findById(1L)).thenReturn(Optional.of(trip));
        when(userRepo.findById(2L)).thenReturn(Optional.of(user));

        Trip result = service.joinTrip(1L, 2L);

        verify(tripRepo).save(trip);
        assertEquals(1, result.remainingPlaces());
        assertEquals(10, user.getPoints());
    }

    @Test
    void joinTrip_shouldThrow_whenTripNotFound() {
        when(tripRepo.findById(100L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.joinTrip(100L, 1L));

        assertEquals("Trip not found", ex.getMessage());
        verify(userRepo, never()).findById(any());
    }

    @Test
    void joinTrip_shouldThrow_whenUserNotFound() {
        when(tripRepo.findById(1L)).thenReturn(Optional.of(new Trip("Road", 2, false)));
        when(userRepo.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.joinTrip(1L, 99L));

        assertEquals("User not found", ex.getMessage());
        verify(tripRepo, never()).save(any(Trip.class));
    }
}
