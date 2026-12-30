package fakenewsdetector.data;

import fakenewsdetector.data.DataLoader.NewsSample;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TrainTestSplitTest {

    @Test
    void splitsWithoutOverlapAndDropsDuplicates() {
        List<NewsSample> samples = samples(100);
        samples.addAll(samples(50)); // primele 50 apar de două ori

        TrainTestSplit split = TrainTestSplit.of(samples, 0.2, 42);

        assertEquals(80, split.train().size());
        assertEquals(20, split.test().size());
        Set<String> all = new HashSet<>();
        split.train().forEach(s -> all.add(s.text));
        split.test().forEach(s -> all.add(s.text));
        assertEquals(100, all.size());
    }

    @Test
    void sameSeedGivesSameSplit() {
        List<NewsSample> samples = samples(100);

        assertEquals(TrainTestSplit.of(samples, 0.2, 42), TrainTestSplit.of(samples, 0.2, 42));
        assertNotEquals(TrainTestSplit.of(samples, 0.2, 42), TrainTestSplit.of(samples, 0.2, 7));
    }

    private static List<NewsSample> samples(int count) {
        List<NewsSample> samples = new ArrayList<>();
        for (int i = 0; i < count; i++) samples.add(new NewsSample("articol " + i, i % 2 == 0 ? "fake" : "real"));
        return samples;
    }
}
