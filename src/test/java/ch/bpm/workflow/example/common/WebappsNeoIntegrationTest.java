package ch.bpm.workflow.example.common;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(
        properties = { "operaton.bpm.job-execution.enabled=false", "operaton.bpm.client.disable-auto-fetching=true" })
@ActiveProfiles("test")
class WebappsNeoIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private RestClient.Builder restClientBuilder;

    private RestClient restClient;

    @BeforeEach
    void setUp() {
        restClient = restClientBuilder.build();
    }

    @Test
    void testNeoWebappIndexAvailability() {
        ResponseEntity<String> response = restClient.get()
            .uri("http://localhost:" + port + "/neo/")
            .retrieve()
            .toEntity(String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("Operaton"));
    }

    @Test
    void testNeoSessionCookieIsPathScoped() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/neo/")).GET().build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        String setCookie = response.headers().firstValue("set-cookie").orElseThrow();
        assertTrue(setCookie.startsWith("JSESSIONID="));
        assertTrue(setCookie.contains("Path=/neo"));
    }

    @Test
    void testNeoClientConfigAvailability() {
        ResponseEntity<String> response = restClient.get()
            .uri("http://localhost:" + port + "/neo/config.json")
            .retrieve()
            .toEntity(String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void testClassicWebappStillAvailable() {
        ResponseEntity<String> response = restClient.get()
            .uri("http://localhost:" + port + "/operaton/")
            .retrieve()
            .toEntity(String.class);

        assertNotEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

}
