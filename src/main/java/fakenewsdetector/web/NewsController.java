package fakenewsdetector.web;

import fakenewsdetector.service.FakeNewsService;
import fakenewsdetector.service.NewsApiService;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/news")
@CrossOrigin("*")
public class NewsController {
    private final FakeNewsService fakeNewsService;
    private final NewsApiService newsApiService;

    public NewsController(FakeNewsService fakeNewsService, NewsApiService newsApiService) {
        this.fakeNewsService = fakeNewsService;
        this.newsApiService = newsApiService;
    }

    @PostMapping("/check")
    public Map<String, Object> checkNews(@RequestBody Map<String, String> payload) {
        return fakeNewsService.classify(payload.get("text"));
    }

    @GetMapping("/latest")
    public List<Map<String, Object>> getAndCheckLatest() {
        List<Map<String, Object>> articles = newsApiService.getTopHeadlines();

        for (Map<String, Object> article : articles) {
            String content = (String) article.get("title") + " " + (String) article.get("description");
            Map<String, Object> analysis = fakeNewsService.classify(content);
            article.put("analysis", analysis);
        }
        return articles;
    }
}
