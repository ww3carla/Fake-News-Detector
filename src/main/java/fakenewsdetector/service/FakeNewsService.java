package fakenewsdetector.service;

import fakenewsdetector.data.DataLoader;
import fakenewsdetector.data.TrainTestSplit;
import fakenewsdetector.evaluation.Metrics;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class FakeNewsService {
    private static final Logger log = LoggerFactory.getLogger(FakeNewsService.class);
    private static final double TEST_RATIO = 0.2;
    private static final long SPLIT_SEED = 42;

    private final Map<String, Integer> fakeWords = new HashMap<>();
    private final Map<String, Integer> realWords = new HashMap<>();
    private final Set<String> stopWords = Set.of("the", "is", "at", "which", "on", "and", "a", "to", "in", "of");
    // Normele depind doar de datele de antrenare, deci se calculează o singură dată.
    private double normFake = 0, normReal = 0;

    @PostConstruct
    public void init() {
        TrainTestSplit split = TrainTestSplit.of(DataLoader.loadSample(), TEST_RATIO, SPLIT_SEED);
        log.info("Antrenare pe {} articole...", split.train().size());
        train(split.train());

        Metrics m = Metrics.evaluate(split.test(), text -> (String) classify(text).get("predicted"));
        log.info("Evaluare pe {} articole de test: {}", split.test().size(), m);
        log.info(String.format(Locale.ROOT, "Acuratețe=%.4f Precizie=%.4f Recall=%.4f F1=%.4f",
                m.accuracy(), m.precision(), m.recall(), m.f1()));
    }

    void train(List<DataLoader.NewsSample> samples){
        for(var sample : samples){
            for (String word : cleanText(sample.text)){
                if (stopWords.contains(word) || word.length() < 3) continue;
                if (sample.label.equals("fake")) {
                    fakeWords.put(word, fakeWords.getOrDefault(word, 0) + 1);
                } else {
                    realWords.put(word, realWords.getOrDefault(word, 0) + 1);
                }
            }
        }
        normFake = norm(fakeWords);
        normReal = norm(realWords);
    }

    public Map<String, Object> classify (String text){
        String[] tokens = cleanText(text);
        Map<String, Integer> queryFreq = new HashMap<>();
        for (String w : tokens) {
            if (!stopWords.contains(w)) queryFreq.put(w, queryFreq.getOrDefault(w, 0) + 1);
        }

        double dotFake = 0, dotReal = 0;
        double normQuery = 0;

        for (String word : queryFreq.keySet()) {
            int qCount = queryFreq.get(word);
            dotFake += (double) qCount * fakeWords.getOrDefault(word, 0);
            dotReal += (double) qCount * realWords.getOrDefault(word, 0);
            normQuery += Math.pow(qCount, 2);
        }

        double cosFake = dotFake / (Math.sqrt(normQuery) * normFake + 1e-9);
        double cosReal = dotReal / (Math.sqrt(normQuery) * normReal + 1e-9);

        String predicted = (cosFake > cosReal) ? "FAKE" : "REAL";
        double confidence = (Math.max(cosFake, cosReal) / (cosFake + cosReal + 1e-9)) * 100;

        return Map.of(
                "predicted", predicted,
                "confidence", String.format("%.2f%%", confidence),
                "debug", Map.of("scoreFake", cosFake, "scoreReal", cosReal)
        );
    }

    private static double norm(Map<String, Integer> words) {
        double sum = 0;
        for (int val : words.values()) sum += Math.pow(val, 2);
        return Math.sqrt(sum);
    }

    private String[] cleanText(String text) {
        if (text == null) return new String[0];
        return text.toLowerCase().replaceAll("[^a-z ]", "").split("\\s+");
    }
}
