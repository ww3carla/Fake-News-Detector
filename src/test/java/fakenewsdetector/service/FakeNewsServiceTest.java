package fakenewsdetector.service;

import fakenewsdetector.data.DataLoader.NewsSample;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FakeNewsServiceTest {

    private final FakeNewsService service = new FakeNewsService();

    @BeforeEach
    void trainOnSmallSample() {
        service.train(List.of(
                new NewsSample("shocking secret miracle", "fake"),
                new NewsSample("parliament budget vote", "real")));
    }

    @Test
    void picksTheClassWithTheMostSimilarVocabulary() {
        assertEquals("FAKE", service.classify("Shocking miracle!").get("predicted"));
        assertEquals("REAL", service.classify("The parliament vote").get("predicted"));
    }

    @Test
    void computesCosineSimilarity() {
        Map<?, ?> scores = (Map<?, ?>) service.classify("shocking secret").get("debug");

        // (1*1 + 1*1) / (sqrt(2) * sqrt(3))
        assertEquals(2 / Math.sqrt(6), (double) scores.get("scoreFake"), 1e-6);
        assertEquals(0, (double) scores.get("scoreReal"), 1e-9);
    }
}
