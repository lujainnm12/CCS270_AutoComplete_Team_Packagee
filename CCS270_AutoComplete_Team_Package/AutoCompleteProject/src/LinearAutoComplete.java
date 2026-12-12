import java.util.ArrayList;
import java.util.List;

/** ArrayList baseline, adapted from the supplied reference project. */
public class LinearAutoComplete implements AutoComplete {
    private final List<WordRecord> words = new ArrayList<>();

    private WordRecord findWord(String word) {
        for (WordRecord record : words) {
            if (record.getWord().equals(word)) return record;
        }
        return null;
    }

    @Override
    public void insert(String word, int rank) {
        String value = WordRecord.normalize(word);
        if (value == null || rank < 0) return;
        // Keep duplicate checking in this alternative, as required by the report design.
        if (findWord(value) == null) words.add(new WordRecord(value, rank));
    }

    @Override
    public List<String> getSuggestions(String prefix) {
        String value = WordRecord.normalize(prefix);
        List<WordRecord> matches = new ArrayList<>();
        if (value != null) {
            for (WordRecord record : words) {
                if (record.getWord().startsWith(value)) matches.add(record);
            }
        }
        return WordRecord.topFive(matches);
    }

    @Override
    public void updateFrequency(String word) {
        String value = WordRecord.normalize(word);
        if (value == null) return;
        WordRecord record = findWord(value);
        if (record != null) record.incrementFrequency();
    }

    @Override
    public int size() { return words.size(); }
}
