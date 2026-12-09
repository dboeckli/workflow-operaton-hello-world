package ch.bpm.workflow.example.common;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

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
@AutoConfigureTestRestTemplate
class WebappsNeoIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void testNeoWebappIndexAvailability() {
        ResponseEntity<String> response = restTemplate.getForEntity("/neo/", String.class);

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
        ResponseEntity<String> response = restTemplate.getForEntity("/neo/config.json", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void testClassicWebappStillAvailable() {
        ResponseEntity<String> response = restTemplate.getForEntity("/operaton/", String.class);

        assertNotEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

}
