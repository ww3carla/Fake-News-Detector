package fakenewsdetector.data;

import org.springframework.boot.diagnostics.AbstractFailureAnalyzer;
import org.springframework.boot.diagnostics.FailureAnalysis;

/** Transformă excepția într-un mesaj scurt la pornire, în locul unui stack trace. */
public class DatasetNotFoundFailureAnalyzer extends AbstractFailureAnalyzer<DatasetNotFoundException> {

    @Override
    protected FailureAnalysis analyze(Throwable rootFailure, DatasetNotFoundException cause) {
        return new FailureAnalysis(
                cause.getMessage(),
                "Descarcă WELFake_Dataset.csv și pune-l în src/main/resources/data/. "
                        + "Pașii sunt în README.md, secțiunea „Setul de date”.",
                cause);
    }
}
