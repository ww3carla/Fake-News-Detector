package fakenewsdetector.web;

import fakenewsdetector.service.FakeNewsService;
import org.springframework.web.bind.annotation.*;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;


import java.util.HashMap;
import java.util.*;

@RestController
@CrossOrigin("*")
public class ClassifyController {

    private final FakeNewsService fakeNewsService;

    public ClassifyController(FakeNewsService fakeNewsService) {
        this.fakeNewsService = fakeNewsService;
    }

    public static class ClassifyRequest {
        public String text;
    }

    public static class ClassifyResponse{
        public String predicted;
        public Map<String, Double> scores = new HashMap<>();
        public String confidence;
    }

    @PostMapping("/classify")
    public ClassifyResponse classify(@RequestBody ClassifyRequest request) {
        return performClassification(request.text);
    }

    @GetMapping("/classify")
    public Map<String, Object> classifyGet(@RequestParam("text") String text) {
        ClassifyResponse result = performClassification(text);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("predicted", result.predicted);
        response.put("scores", result.scores);
        response.put("confidence", result.confidence);
        return response;
    }

    @GetMapping("/classify-url")
    public Map<String, Object> classifyUrl(@RequestParam("url") String url) {
        Map<String, Object> response = new LinkedHashMap<>();
        try {
            // Folosim Jsoup pentru a extrage titlul articolului de la URL
            String title = Jsoup.connect(url).get().title();
            ClassifyResponse result = performClassification(title);

            response.put("url", url);
            response.put("article_title", title);
            response.put("predicted", result.predicted);
            response.put("confidence", result.confidence);
        } catch (Exception e) {
            response.put("error", "Could not fetch article: " + e.getMessage());
        }
        return response;
    }

    private ClassifyResponse performClassification(String text) {
        // Apelăm logica de Cosine Similarity din FakeNewsService
        Map<String, Object> analysis = fakeNewsService.classify(text);

        ClassifyResponse response = new ClassifyResponse();
        response.predicted = (String) analysis.get("predicted");
        response.confidence = (String) analysis.get("confidence");

        // Luăm scorurile brute calculate cu sin/cos din map-ul de debug
        Map<String, Double> debugScores = (Map<String, Double>) analysis.get("debug");
        response.scores.put("fake", debugScores.get("scoreFake") * 100); // Scalăm pentru UI
        response.scores.put("real", debugScores.get("scoreReal") * 100);

        return response;
    }
}
