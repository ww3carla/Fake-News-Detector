package fakenewsdetector.data;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class DataLoader {

    public static class NewsSample {
        public final String  text;
        public final String label;

        public NewsSample(String text, String label) {
            this.text = text;
            this.label = label;
        }
    }

    public static List<NewsSample> loadSample(){
        List<NewsSample> samples = new ArrayList<>();
        try(var in = new InputStreamReader(
                DataLoader.class.getResourceAsStream("/data/WELFake_Dataset.csv"))){

            CSVParser parser = new CSVParser(in, CSVFormat.DEFAULT
                    .withFirstRecordAsHeader()
                    .withAllowMissingColumnNames(true)
                    .withIgnoreHeaderCase(true)
                    .withTrim());
            for(CSVRecord record : parser){
                String labelNum = record.get("label");
                String label = labelNum.equals("0") ? "fake" : "real";

                String fullText = record.get("title") + " " + record.get("text");
                samples.add(new NewsSample(fullText, label));
            }
        }catch(Exception e){
            e.printStackTrace();
        }
        return samples;
    }
}
