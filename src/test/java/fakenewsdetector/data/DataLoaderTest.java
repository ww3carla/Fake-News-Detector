package fakenewsdetector.data;

import org.junit.jupiter.api.Test;

import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.*;

class DataLoaderTest {

    @Test
    void zeroIsRealAndOneIsFake() throws Exception {
        var samples = DataLoader.parse(new StringReader("""
                ,title,text,label
                0,Titlu A,"text, cu virgula",1
                1,Titlu B,alt text,0
                """));

        assertEquals(2, samples.size());
        assertEquals("fake", samples.get(0).label);
        assertEquals("Titlu A text, cu virgula", samples.get(0).text);
        assertEquals("real", samples.get(1).label);
    }

    @Test
    void unknownLabelIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> DataLoader.toLabel("2"));
    }

    @Test
    void emptyDatasetIsRejected() {
        assertThrows(IllegalStateException.class,
                () -> DataLoader.parse(new StringReader(",title,text,label\n")));
    }

    @Test
    void missingDatasetStopsWithClearMessage() {
        var e = assertThrows(DatasetNotFoundException.class,
                () -> DataLoader.loadSample("/data/nu-exista.csv"));

        var analysis = new DatasetNotFoundFailureAnalyzer().analyze(new RuntimeException(e));

        assertTrue(analysis.getDescription().contains("/data/nu-exista.csv"));
        assertTrue(analysis.getAction().contains("README"));
    }
}
