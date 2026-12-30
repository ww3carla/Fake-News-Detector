package fakenewsdetector.evaluation;

import fakenewsdetector.data.DataLoader.NewsSample;

import java.util.List;
import java.util.function.Function;

/** Matricea de confuzie, cu FAKE drept clasă pozitivă. */
public record Metrics(int truePositives, int falsePositives, int trueNegatives, int falseNegatives) {

    public static Metrics evaluate(List<NewsSample> samples, Function<String, String> classifier) {
        int tp = 0, fp = 0, tn = 0, fn = 0;
        for (NewsSample sample : samples) {
            boolean actualFake = sample.label.equals("fake");
            boolean predictedFake = classifier.apply(sample.text).equals("FAKE");
            if (predictedFake && actualFake) tp++;
            else if (predictedFake) fp++;
            else if (actualFake) fn++;
            else tn++;
        }
        return new Metrics(tp, fp, tn, fn);
    }

    /** Câte predicții sunt corecte din total. */
    public double accuracy() {
        return ratio(truePositives + trueNegatives,
                truePositives + falsePositives + trueNegatives + falseNegatives);
    }

    /** Câte dintre articolele marcate FAKE sunt chiar false. */
    public double precision() {
        return ratio(truePositives, truePositives + falsePositives);
    }

    /** Câte dintre articolele false au fost găsite. */
    public double recall() {
        return ratio(truePositives, truePositives + falseNegatives);
    }

    /** Media armonică dintre precizie și recall. */
    public double f1() {
        double sum = precision() + recall();
        return sum == 0 ? 0 : 2 * precision() * recall() / sum;
    }

    private static double ratio(int part, int total) {
        return total == 0 ? 0 : (double) part / total;
    }
}
