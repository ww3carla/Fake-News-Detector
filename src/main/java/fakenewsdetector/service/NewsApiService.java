package fakenewsdetector.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class NewsApiService {

    private static final String URL = "https://newsapi.org/v2/top-headlines?country=us";

    private final String apiKey;
    final RestTemplate restTemplate = new RestTemplate();

    public NewsApiService(@Value("${newsapi.key}") String apiKey) {
        this.apiKey = apiKey;
    }

    public List<Map<String, Object>> getTopHeadlines() {
        if (apiKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Setează variabila de mediu NEWSAPI_KEY și repornește aplicația.");
        }

        // Cheia merge în antet, nu în URL, ca să nu apară în loguri sau în mesaje de eroare.
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Api-Key", apiKey);
        Map response = restTemplate.exchange(URL, HttpMethod.GET, new HttpEntity<>(headers), Map.class).getBody();

        return (List<Map<String, Object>>) response.get("articles");
    }
}
