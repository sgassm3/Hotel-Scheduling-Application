package edu.wgu.d387_sample_code.rest;

import com.fasterxml.jackson.databind.JsonNode;
import edu.wgu.d387_sample_code.model.request.ReservationRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:reservation-api-tests;DB_CLOSE_DELAY=-1")
class ReservationResourceIntegrationTest {

    private static final String RESERVATION_URL = "/room/reservation/v1";

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void createsReservationAndReportsRoomAsUnavailableForThoseDates() {
        LocalDate checkin = LocalDate.now().plusYears(3).plusDays(10);
        LocalDate checkout = checkin.plusDays(2);
        String searchUrl = RESERVATION_URL + "?checkin=" + checkin + "&checkout=" + checkout;

        ResponseEntity<JsonNode> initialSearch = restTemplate.getForEntity(searchUrl, JsonNode.class);
        assertEquals(HttpStatus.OK, initialSearch.getStatusCode());
        assertNotNull(initialSearch.getBody());
        JsonNode rooms = initialSearch.getBody().get("content");
        assertTrue(rooms.isArray());
        assertFalse(rooms.isEmpty());
        long roomId = rooms.get(0).get("id").asLong();

        ReservationRequest request = new ReservationRequest(null, roomId, checkin, checkout);
        ResponseEntity<JsonNode> created = restTemplate.postForEntity(
                RESERVATION_URL, request, JsonNode.class);

        assertEquals(HttpStatus.CREATED, created.getStatusCode());
        assertNotNull(created.getBody());
        assertEquals(checkin.toString(), created.getBody().get("checkin").asText());
        assertEquals(checkout.toString(), created.getBody().get("checkout").asText());
        assertTrue(created.getBody().get("id").asLong() > 0);

        ResponseEntity<JsonNode> unavailableSearch = restTemplate.getForEntity(searchUrl, JsonNode.class);
        assertEquals(HttpStatus.OK, unavailableSearch.getStatusCode());
        assertNotNull(unavailableSearch.getBody());
        assertTrue(unavailableSearch.getBody().get("content").findValuesAsText("id")
                .stream().noneMatch(id -> Long.parseLong(id) == roomId));

        ResponseEntity<JsonNode> duplicateReservation = restTemplate.postForEntity(
                RESERVATION_URL, request, JsonNode.class);
        assertEquals(HttpStatus.CONFLICT, duplicateReservation.getStatusCode());
    }

    @Test
    void recommendsAnAvailableDateRangeThroughTheHttpEndpoint() {
        LocalDate checkin = LocalDate.now().plusYears(3).plusDays(30);
        LocalDate checkout = checkin.plusDays(3);
        String recommendationUrl = RESERVATION_URL + "/recommended-dates?checkin="
                + checkin + "&checkout=" + checkout;

        ResponseEntity<JsonNode> response = restTemplate.getForEntity(recommendationUrl, JsonNode.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(checkout.toString(), response.getBody().get("checkin").asText());
        assertEquals(checkout.plusDays(3).toString(), response.getBody().get("checkout").asText());
    }
}
