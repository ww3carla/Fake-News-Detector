package fakenewsdetector.service;

import fakenewsdetector.data.DataLoader;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class FakeNewsService {
    private final Map<String, Integer> fakeWords = new HashMap<>();
    private final Map<String, Integer> realWords = new HashMap<>();
    private final Set<String> stopWords = Set.of("the", "is", "at", "which", "on", "and", "a", "to", "in", "of");

    @PostConstruct
    public void init() {
        train();
    }

    public void train(){
        System.out.println("Train started...");
        List<DataLoader.NewsSample> samples = DataLoader.loadSample();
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
        System.out.println("Train successfully ended...");
    }

    public Map<String, Object> classify (String text){
        String[] tokens = cleanText(text);
        Map<String, Integer> queryFreq = new HashMap<>();
        for (String w : tokens) {
            if (!stopWords.contains(w)) queryFreq.put(w, queryFreq.getOrDefault(w, 0) + 1);
        }

        double dotFake = 0, dotReal = 0;
        double normQuery = 0, normFake = 0, normReal = 0;

        for (String word : queryFreq.keySet()) {
            int qCount = queryFreq.get(word);
            dotFake += (double) qCount * fakeWords.getOrDefault(word, 0);
            dotReal += (double) qCount * realWords.getOrDefault(word, 0);
            normQuery += Math.pow(qCount, 2);
        }

        for (int val : fakeWords.values()) normFake += Math.pow(val, 2);
        for (int val : realWords.values()) normReal += Math.pow(val, 2);

        double cosFake = dotFake / (Math.sqrt(normQuery) * Math.sqrt(normFake) + 1e-9);
        double cosReal = dotReal / (Math.sqrt(normQuery) * Math.sqrt(normReal) + 1e-9);

        String predicted = (cosFake > cosReal) ? "FAKE" : "REAL";
        double confidence = (Math.max(cosFake, cosReal) / (cosFake + cosReal + 1e-9)) * 100;

        return Map.of(
                "predicted", predicted,
                "confidence", String.format("%.2f%%", confidence),
                "debug", Map.of("scoreFake", cosFake, "scoreReal", cosReal)
        );
    }

    private String[] cleanText(String text) {
        if (text == null) return new String[0];
        return text.toLowerCase().replaceAll("[^a-z ]", "").split("\\s+");
    }
}
