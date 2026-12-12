import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Shared record format and ranking rules; each structure owns its own records. */
public class WordRecord {
    private final String word;
    private final int rank;
    private int frequency;

    public WordRecord(String word, int rank) {
        this.word = word;
        this.rank = rank;
        this.frequency = 0;
    }

    public String getWord() { return word; }
    public int getRank() { return rank; }
    public int getFrequency() { return frequency; }
    public void incrementFrequency() { frequency++; }

    // Return null for invalid input; only nonempty ASCII English letters are allowed.
    public static String normalize(String text) {
        if (text == null) return null;
        String value = text.trim();
        if (value.isEmpty()) return null;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z'))) return null;
        }
        return value.toLowerCase(Locale.ROOT);
    }

    private static final Comparator<WordRecord> RANKING = new Comparator<WordRecord>() {
        @Override
        public int compare(WordRecord a, WordRecord b) {
            int result = Integer.compare(b.getFrequency(), a.getFrequency());
            if (result != 0) return result;
            result = Integer.compare(a.getRank(), b.getRank());
            if (result != 0) return result;
            // Defensive tie-break for manually supplied equal ranks; dataset ranks are unique.
            return a.getWord().compareTo(b.getWord());
        }
    };

    public static List<String> topFive(List<WordRecord> matches) {
        matches.sort(RANKING);
        List<String> result = new ArrayList<>();
        for (int i = 0; i < Math.min(5, matches.size()); i++) {
            result.add(matches.get(i).getWord());
        }
        return result;
    }
}
