package com.example.testmototrip;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MotoTripE2ETest {

    @LocalServerPort
    private int port;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TripRepository tripRepository;

    @BeforeEach
    void cleanDb() {
        tripRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
        void e2e_createUser_createTrip_join_start_verifyStarted() throws IOException, InterruptedException {
        String base = "http://localhost:" + port + "/api";
        HttpClient client = HttpClient.newHttpClient();

        HttpRequest createUser = HttpRequest.newBuilder()
            .uri(URI.create(base + "/users"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString("{\"name\":\"E2E-User\",\"premium\":true}"))
            .build();
        HttpResponse<String> createUserResp = client.send(createUser, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, createUserResp.statusCode());

        User createdUser = userRepository.findAll().get(0);

        HttpRequest createTrip = HttpRequest.newBuilder()
            .uri(URI.create(base + "/trips"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString("{\"name\":\"E2E-Trip\",\"maxParticipants\":2,\"premiumOnly\":true}"))
            .build();
        HttpResponse<String> createTripResp = client.send(createTrip, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, createTripResp.statusCode());

        Trip createdTrip = tripRepository.findAll().get(0);

        HttpRequest join = HttpRequest.newBuilder()
            .uri(URI.create(base + "/trips/" + createdTrip.getId() + "/join?userId=" + createdUser.getId()))
            .POST(HttpRequest.BodyPublishers.noBody())
            .build();
        HttpResponse<String> joinResp = client.send(join, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, joinResp.statusCode());

        HttpRequest start = HttpRequest.newBuilder()
            .uri(URI.create(base + "/trips/" + createdTrip.getId() + "/start"))
            .POST(HttpRequest.BodyPublishers.noBody())
            .build();
        HttpResponse<String> startResp = client.send(start, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, startResp.statusCode());

        Trip updated = tripRepository.findById(createdTrip.getId()).orElseThrow();
        assertTrue(updated.isStarted());

        User updatedUser = userRepository.findById(createdUser.getId()).orElseThrow();
        assertEquals(10, updatedUser.getPoints());
    }
}
