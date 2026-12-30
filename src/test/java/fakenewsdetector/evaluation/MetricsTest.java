package fakenewsdetector.evaluation;

import fakenewsdetector.data.DataLoader.NewsSample;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MetricsTest {

    @Test
    void computesAllFourMetrics() {
        Metrics m = new Metrics(6, 2, 8, 4);

        assertEquals(0.70, m.accuracy(), 1e-9);   // (6 + 8) / 20
        assertEquals(0.75, m.precision(), 1e-9);  // 6 / (6 + 2)
        assertEquals(0.60, m.recall(), 1e-9);     // 6 / (6 + 4)
        assertEquals(2 * 0.75 * 0.60 / 1.35, m.f1(), 1e-9);
    }

    @Test
    void countsEachKindOfPrediction() {
        List<NewsSample> samples = List.of(
                new NewsSample("FAKE", "fake"),
                new NewsSample("FAKE", "real"), new NewsSample("FAKE", "real"),
                new NewsSample("REAL", "real"), new NewsSample("REAL", "real"), new NewsSample("REAL", "real"),
                new NewsSample("REAL", "fake"), new NewsSample("REAL", "fake"),
                new NewsSample("REAL", "fake"), new NewsSample("REAL", "fake"));

        // Clasificatorul fals întoarce chiar textul, deci predicția e controlată din test.
        assertEquals(new Metrics(1, 2, 3, 4), Metrics.evaluate(samples, text -> text));
    }

    @Test
    void noFakePredictionsGivesZeroInsteadOfNaN() {
        Metrics m = new Metrics(0, 0, 5, 5);

        assertEquals(0, m.precision());
        assertEquals(0, m.f1());
    }
}
