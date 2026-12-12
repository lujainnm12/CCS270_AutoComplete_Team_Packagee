import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/** Runs without external libraries; throws AssertionError if a test fails. */
public class CorrectnessTest {
    private static int passed;
    private static final String[] WORDS = {"car", "cat", "care", "call", "dog", "can"};

    private static void check(String name, Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError(name + ": expected=" + expected + ", actual=" + actual);
        }
        passed++;
        System.out.println("PASS | " + name + " | " + actual);
    }

    private static void expect(AutoComplete engine, String name, String prefix, String... expected) {
        check(engine.getClass().getSimpleName() + " / " + name, Arrays.asList(expected), engine.getSuggestions(prefix));
    }

    private static void testEngine(AutoComplete engine) {
        String name = engine.getClass().getSimpleName();
        expect(engine, "empty structure", "ca");
        for (int i = 0; i < WORDS.length; i++) engine.insert(WORDS[i], i);
        check(name + " / inserted count", 6, engine.size());
        expect(engine, "normal", "ca", "car", "cat", "care", "call", "can");
        expect(engine, "exact", "dog", "dog");
        expect(engine, "word also prefix", "car", "car", "care");
        expect(engine, "no match", "zz");
        expect(engine, "case and spaces", " CA ", "car", "cat", "care", "call", "can");
        expect(engine, "empty prefix", "");
        expect(engine, "blank prefix", "  ");
        expect(engine, "numeric prefix", "12");
        expect(engine, "null prefix", null);
        expect(engine, "non-English prefix", "café");
        engine.insert(" CAR ", 100);
        engine.insert("", 7);
        engine.insert("a1", 8);
        engine.insert(null, 9);
        engine.insert("valid", -1);
        check(name + " / duplicates and invalid insertion", 6, engine.size());
        expect(engine, "first rank retained", "ca", "car", "cat", "care", "call", "can");
        engine.updateFrequency(" CALL ");
        expect(engine, "frequency update", "ca", "call", "car", "cat", "care", "can");
        engine.insert("call", 999);
        expect(engine, "duplicate preserves frequency", "ca", "call", "car", "cat", "care", "can");
        engine.updateFrequency("cat");
        expect(engine, "frequency tie resolved by rank", "ca", "cat", "call", "car", "care", "can");
        engine.updateFrequency("missing");
        engine.updateFrequency("ca");
        engine.updateFrequency(null);
        expect(engine, "unknown or invalid updates", "ca", "cat", "call", "car", "care", "can");
        engine.insert("cap", 6);
        expect(engine, "six matches capped at five", "ca", "cat", "call", "car", "care", "can");
        engine.updateFrequency("cap");
        engine.updateFrequency("cap");
        expect(engine, "previously hidden word can rise", "ca", "cap", "cat", "call", "car", "care");
        check(name + " / final size", 7, engine.size());
    }

    private static void testLoader() throws Exception {
        Path file = Files.createTempFile("autocomplete-test", ".txt");
        try {
            Files.write(file, Arrays.asList(" Car ", "123", "CAT", "car", "", "dog"), StandardCharsets.UTF_8);
            List<WordRecord> words = Dataset.load(file.toString());
            check("Dataset / accepted count", 3, words.size());
            check("Dataset / normalized words", Arrays.asList("car", "cat", "dog"),
                    Arrays.asList(words.get(0).getWord(), words.get(1).getWord(), words.get(2).getWord()));
            check("Dataset / original ranks", Arrays.asList(0, 2, 5),
                    Arrays.asList(words.get(0).getRank(), words.get(1).getRank(), words.get(2).getRank()));
            AutoComplete trie = new Trie();
            AutoComplete list = new LinearAutoComplete();
            Dataset.populate(trie, words, words.size());
            Dataset.populate(list, words, words.size());
            trie.updateFrequency("cat");
            expect(list, "records independent", "ca", "car", "cat");
            list.updateFrequency("cat");
            expect(trie, "synchronized update once", "ca", "cat", "car");
            expect(list, "synchronized update once", "ca", "cat", "car");
        } finally { Files.deleteIfExists(file); }
    }

    // Independent expected-order calculation, not the shared production comparator.
    private static void testRandomized() {
        final List<String> words = new ArrayList<>();
        final int[] frequencies = new int[500];
        AutoComplete trie = new Trie();
        AutoComplete list = new LinearAutoComplete();
        Random random = new Random(270);
        while (words.size() < 500) {
            StringBuilder value = new StringBuilder();
            for (int j = 0; j < 4; j++) value.append((char) ('a' + random.nextInt(8)));
            String word = value.toString();
            if (words.contains(word)) continue;
            int rank = words.size();
            words.add(word);
            trie.insert(word, rank);
            list.insert(word, rank);
        }
        for (int i = 0; i < 1000; i++) {
            int index = random.nextInt(words.size());
            frequencies[index]++;
            trie.updateFrequency(words.get(index));
            list.updateFrequency(words.get(index));
        }
        for (int i = 0; i < 100; i++) {
            String prefix = words.get(random.nextInt(words.size())).substring(0, 1 + random.nextInt(4));
            List<Integer> matching = new ArrayList<>();
            for (int j = 0; j < words.size(); j++) if (words.get(j).startsWith(prefix)) matching.add(j);
            Collections.sort(matching, new Comparator<Integer>() {
                public int compare(Integer a, Integer b) {
                    int f = Integer.compare(frequencies[b], frequencies[a]);
                    return f != 0 ? f : Integer.compare(a, b);
                }
            });
            List<String> expected = new ArrayList<>();
            for (int j = 0; j < Math.min(5, matching.size()); j++) expected.add(words.get(matching.get(j)));
            if (!expected.equals(trie.getSuggestions(prefix)) || !expected.equals(list.getSuggestions(prefix))) {
                throw new AssertionError("Randomized mismatch for " + prefix);
            }
        }
        check("Randomized / 100 queries against independent expected results", true, true);
    }

    public static void main(String[] args) throws Exception {
        testEngine(new Trie());
        testEngine(new LinearAutoComplete());
        testLoader();
        testRandomized();
        System.out.println("ALL TESTS PASSED: " + passed + " checks (including 100 randomized queries).");
    }
}
