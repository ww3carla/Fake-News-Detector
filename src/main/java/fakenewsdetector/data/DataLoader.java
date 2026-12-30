package fakenewsdetector.data;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class DataLoader {

    public static final String DATASET = "/data/WELFake_Dataset.csv";

    public static class NewsSample {
        public final String  text;
        public final String label;

        public NewsSample(String text, String label) {
            this.text = text;
            this.label = label;
        }
    }

    public static List<NewsSample> loadSample(){
        return loadSample(DATASET);
    }

    static List<NewsSample> loadSample(String resource) {
        try (InputStream in = DataLoader.class.getResourceAsStream(resource)) {
            if (in == null) throw new DatasetNotFoundException(resource);
            return parse(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException("Setul de date nu poate fi citit: " + resource, e);
        }
    }

    static List<NewsSample> parse(Reader reader) throws IOException {
        List<NewsSample> samples = new ArrayList<>();
        CSVParser parser = new CSVParser(reader, CSVFormat.DEFAULT
                .withFirstRecordAsHeader()
                .withAllowMissingColumnNames(true)
                .withIgnoreHeaderCase(true)
                .withTrim());
        for (CSVRecord record : parser) {
            String fullText = record.get("title") + " " + record.get("text");
            samples.add(new NewsSample(fullText, toLabel(record.get("label"))));
        }
        if (samples.isEmpty()) {
            throw new IllegalStateException("Setul de date nu conține niciun articol.");
        }
        return samples;
    }

    /**
     * În fișierul WELFake 0 = real și 1 = fake, invers față de descrierea publicată.
     * Verificarea este explicată în README.
     */
    static String toLabel(String value) {
        return switch (value) {
            case "0" -> "real";
            case "1" -> "fake";
            default -> throw new IllegalArgumentException("Etichetă necunoscută în setul de date: " + value);
        };
    }
}
