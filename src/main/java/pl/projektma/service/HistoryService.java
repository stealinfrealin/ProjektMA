package pl.projektma.service;

// KLASA NIEAKTYWNA - przeznaczona do dalszej pracy nad historią konwersji

import pl.projektma.model.ConversionRecord;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HistoryService {

    private final List<ConversionRecord> history = new ArrayList<>();

    public void addRecord(ConversionRecord record) {
        if (record != null) {
            history.add(record);
        }
    }

    public List<ConversionRecord> getHistory() {
        return Collections.unmodifiableList(history);
    }

    public void clearHistory() {
        history.clear();
    }
}
