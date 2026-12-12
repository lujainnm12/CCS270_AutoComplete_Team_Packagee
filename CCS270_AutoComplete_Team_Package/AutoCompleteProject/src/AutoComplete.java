import java.util.List;

/** The same operations are supported by both alternatives. */
public interface AutoComplete {
    void insert(String word, int rank);
    List<String> getSuggestions(String prefix);
    void updateFrequency(String word);
    int size();
}
