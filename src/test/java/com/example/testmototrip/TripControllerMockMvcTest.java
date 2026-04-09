package com.example.testmototrip;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import jakarta.servlet.ServletException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

@SpringBootTest
class TripControllerMockMvcTest {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TripRepository tripRepository;

    @BeforeEach
    void cleanDb() {
        mockMvc = webAppContextSetup(context).build();
        tripRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void postUsers_shouldCreateUser() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Alice\",\"premium\":true}"))
                .andExpect(status().isOk());

        assertEquals(1, userRepository.count());
    }

    @Test
    void postTrips_shouldCreateTrip() throws Exception {
        mockMvc.perform(post("/api/trips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Road\",\"maxParticipants\":2,\"premiumOnly\":false}"))
                .andExpect(status().isOk());

        assertEquals(1, tripRepository.count());
    }

    @Test
    void postJoin_shouldJoinTrip() throws Exception {
        User user = userRepository.save(new User("Bob", false));
        Trip trip = tripRepository.save(new Trip("Join", 2, false));

        mockMvc.perform(post("/api/trips/{id}/join", trip.getId())
                .param("userId", String.valueOf(user.getId())))
                .andExpect(status().isOk());

        User updatedUser = userRepository.findById(user.getId()).orElseThrow();
        assertEquals(10, updatedUser.getPoints());
    }

    @Test
    void postStart_shouldStartTrip() throws Exception {
        User user = userRepository.save(new User("Starter", false));
        Trip trip = new Trip("Start", 2, false);
        trip.join(user);
        trip = tripRepository.save(trip);

        mockMvc.perform(post("/api/trips/{id}/start", trip.getId()))
                .andExpect(status().isOk());

        Trip updated = tripRepository.findById(trip.getId()).orElseThrow();
        assertEquals(true, updated.isStarted());
    }

    @Test
    void getTrips_shouldReturnOk() throws Exception {
        tripRepository.save(new Trip("T1", 2, false));
        tripRepository.save(new Trip("T2", 3, true));

        mockMvc.perform(get("/api/trips"))
                .andExpect(status().isOk());
    }

    @Test
    void postJoin_shouldFail_whenTripFull() throws Exception {
        User first = userRepository.save(new User("First", false));
        User late = userRepository.save(new User("Late", false));
        Trip trip = new Trip("Full", 1, false);
        trip.join(first);
        trip = tripRepository.save(trip);
        final Long tripId = trip.getId();
        final Long lateUserId = late.getId();

        assertThrows(ServletException.class, () ->
            mockMvc.perform(post("/api/trips/{id}/join", tripId)
                .param("userId", String.valueOf(lateUserId)))
        );
    }

    @Test
    void postJoin_shouldFail_whenPremiumRefused() throws Exception {
        User free = userRepository.save(new User("Free", false));
        Trip trip = tripRepository.save(new Trip("Premium", 2, true));

        assertThrows(ServletException.class, () ->
            mockMvc.perform(post("/api/trips/{id}/join", trip.getId())
                .param("userId", String.valueOf(free.getId())))
        );
    }

    @Test
    void postJoin_shouldFail_whenTripAlreadyStarted() throws Exception {
        User first = userRepository.save(new User("First", false));
        User late = userRepository.save(new User("Late", false));
        Trip trip = new Trip("Started", 2, false);
        trip.join(first);
        trip.start();
        trip = tripRepository.save(trip);
        final Long tripId = trip.getId();
        final Long lateUserId = late.getId();

        assertThrows(ServletException.class, () ->
            mockMvc.perform(post("/api/trips/{id}/join", tripId)
                .param("userId", String.valueOf(lateUserId)))
        );
    }

    @Test
    void postJoin_shouldFail_whenUserNotFound() throws Exception {
        Trip trip = tripRepository.save(new Trip("Road", 2, false));

        assertThrows(ServletException.class, () ->
            mockMvc.perform(post("/api/trips/{id}/join", trip.getId())
                .param("userId", "999999"))
        );
    }

    @Test
    void postJoin_shouldFail_whenTripNotFound() throws Exception {
        User user = userRepository.save(new User("Alice", false));

        assertThrows(ServletException.class, () ->
            mockMvc.perform(post("/api/trips/{id}/join", 999999)
                .param("userId", String.valueOf(user.getId())))
        );
    }

    @Test
    void postTrips_shouldFail_whenInvalidCapacity() throws Exception {
        assertThrows(ServletException.class, () ->
            mockMvc.perform(post("/api/trips")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Invalid\",\"maxParticipants\":0,\"premiumOnly\":false}"))
        );
    }
}
