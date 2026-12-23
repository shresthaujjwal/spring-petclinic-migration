package org.springframework.samples.petclinic.system;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Requests to the running application, for what depends on Spring Boot's defaults
 * and on the packaged web resources rather than on one controller.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
public class RunningApplicationTests {

    @LocalServerPort
    private int port;

    private HttpResponse<String> get(String path, String accept) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
            .header("Accept", accept).build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    public void errorPageShowsTheMessage() throws Exception {
        HttpResponse<String> response = get("/oups", "text/html");
        assertEquals(500, response.statusCode());
        assertTrue(response.body().contains("Expected: controller used to showcase what happens"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/actuator/health", "/actuator/info", "/owners/1", "/owners?lastName=", "/vets.html",
        "/webjars/jquery/jquery.min.js", "/webjars/jquery-ui/jquery-ui.min.js", "/webjars/bootstrap/js/bootstrap.min.js"})
    public void isServed(String path) throws Exception {
        assertEquals(200, get(path, "*/*").statusCode());
    }

    @Test
    public void vetsAreServedAsXml() throws Exception {
        HttpResponse<String> response = get("/vets.xml", "application/xml");
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("<firstName>James</firstName>"));
    }
}
