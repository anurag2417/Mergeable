package com.example.Mergeable;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FrontendTests {
    @LocalServerPort int port;

    @Test
    void servesFrontendAtHomeAndItsAssets() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> home = get(client, "/");
        assertEquals(200, home.statusCode());
        assertTrue(home.body().contains("id=\"developer-form\""));
        assertTrue(home.body().contains("id=\"project-form\""));
        assertTrue(home.body().contains("/js/app.js"));
        assertTrue(home.body().contains("/css/styles.css"));
        for (String asset : new String[]{"/css/styles.css", "/js/app.js", "/js/api/client.js",
                "/js/components/ui.js", "/js/features/developers.js", "/js/features/projects.js"}) {
            assertEquals(200, get(client, asset).statusCode(), asset);
        }
    }

    private HttpResponse<String> get(HttpClient client, String path) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }
}