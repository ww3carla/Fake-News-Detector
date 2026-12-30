package fakenewsdetector.service;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class NewsApiServiceTest {

    @Test
    void missingKeyGivesClearError() {
        var e = assertThrows(ResponseStatusException.class, () -> new NewsApiService("").getTopHeadlines());

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, e.getStatusCode());
        assertTrue(e.getReason().contains("NEWSAPI_KEY"));
    }

    @Test
    void sendsKeyInHeaderNotInUrl() {
        NewsApiService service = new NewsApiService("cheie-test");
        MockRestServiceServer server = MockRestServiceServer.createServer(service.restTemplate);
        server.expect(requestTo("https://newsapi.org/v2/top-headlines?country=us"))
                .andExpect(header("X-Api-Key", "cheie-test"))
                .andRespond(withSuccess("{\"articles\":[{\"title\":\"Titlu\"}]}", MediaType.APPLICATION_JSON));

        assertEquals("Titlu", service.getTopHeadlines().get(0).get("title"));
        server.verify();
    }
}
