package fakenewsdetector.data;

public class DatasetNotFoundException extends RuntimeException {

    public DatasetNotFoundException(String resource) {
        super("Setul de date lipsește: src/main/resources" + resource);
    }
}
