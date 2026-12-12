import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Common dataset loader. Rank is the original zero-based line index. */
public class Dataset {
    public static final String DEFAULT_FILE = "data/google-10000-english.txt";

    public static List<WordRecord> load(String path) throws IOException {
        List<WordRecord> entries = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(path), StandardCharsets.UTF_8)) {
            String line;
            int rank = 0;
            while ((line = reader.readLine()) != null) {
                String word = WordRecord.normalize(line);
                if (word != null && seen.add(word)) entries.add(new WordRecord(word, rank));
                rank++;
            }
        }
        return entries;
    }

    public static void populate(AutoComplete engine, List<WordRecord> words, int n) {
        for (int i = 0; i < n; i++) {
            WordRecord entry = words.get(i);
            engine.insert(entry.getWord(), entry.getRank());
        }
    }
}
