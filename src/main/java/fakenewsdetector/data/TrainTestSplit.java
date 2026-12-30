package fakenewsdetector.data;

import fakenewsdetector.data.DataLoader.NewsSample;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public record TrainTestSplit(List<NewsSample> train, List<NewsSample> test) {

    /**
     * Elimină textele duplicate, ca același articol să nu ajungă și la antrenare, și la test,
     * apoi amestecă cu un seed fix, ca rezultatele să fie reproductibile.
     */
    public static TrainTestSplit of(List<NewsSample> samples, double testRatio, long seed) {
        if (testRatio <= 0 || testRatio >= 1) {
            throw new IllegalArgumentException("testRatio trebuie să fie între 0 și 1");
        }
        Map<String, NewsSample> unique = new LinkedHashMap<>();
        for (NewsSample sample : samples) unique.putIfAbsent(sample.text, sample);

        List<NewsSample> shuffled = new ArrayList<>(unique.values());
        Collections.shuffle(shuffled, new Random(seed));

        int testSize = (int) Math.round(shuffled.size() * testRatio);
        return new TrainTestSplit(
                List.copyOf(shuffled.subList(testSize, shuffled.size())),
                List.copyOf(shuffled.subList(0, testSize)));
    }
}
