import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

/** Benchmark: five measured trials per operation, size and method. */
public class ComplexityTest {
    private static final int TRIALS = 5;
    private static final int SEARCH_REPETITIONS = 100;
    private static final int[] INPUT_SIZES = {100, 500, 1000, 5000, 10000};
    private static volatile int resultSink;

    public static void main(String[] args) throws Exception {
        String path = args.length > 0 ? args[0] : Dataset.DEFAULT_FILE;
        String prefix = WordRecord.normalize(args.length > 1 ? args[1] : "ca");
        if (prefix == null) throw new IllegalArgumentException("Use a nonempty English prefix.");
        List<WordRecord> words = Dataset.load(path);
        if (words.size() < 2) throw new IllegalArgumentException("Need at least two distinct words.");
        Set<Integer> sizes = new TreeSet<>();
        for (int size : INPUT_SIZES) sizes.add(Math.min(size, words.size()));
        if (sizes.size() < 2) throw new IllegalArgumentException("Need at least two benchmark sizes; use a larger dataset.");
        System.err.println("Dataset=" + path + "; accepted=" + words.size() + "; prefix=" + prefix
                + "; search repetitions=" + SEARCH_REPETITIONS + "; Java=" + System.getProperty("java.version")
                + "; OS=" + System.getProperty("os.name") + " " + System.getProperty("os.arch"));
        System.out.println("operation,method,input_size,prefix,matching_words,trial1_ns,trial2_ns,trial3_ns,trial4_ns,trial5_ns,mean_ns");
        for (int n : sizes) runSize(words, n, prefix);
    }

    private static AutoComplete create(int method) {
        return method == 0 ? new Trie() : new LinearAutoComplete();
    }

    private static long timeInsertion(int method, List<WordRecord> words, int n) {
        AutoComplete engine = create(method); // creation excluded from timing
        long start = System.nanoTime();
        Dataset.populate(engine, words, n);
        long elapsed = System.nanoTime() - start;
        if (engine.size() != n) throw new AssertionError("Incorrect insertion count");
        return elapsed;
    }

    private static double timeSearch(AutoComplete engine, String prefix) {
        int checksum = 0;
        long start = System.nanoTime();
        for (int i = 0; i < SEARCH_REPETITIONS; i++) {
            List<String> suggestions = engine.getSuggestions(prefix);
            checksum += suggestions.hashCode(); // consume results to discourage dead-code elimination
        }
        long elapsed = System.nanoTime() - start;
        resultSink = checksum;
        return (double) elapsed / SEARCH_REPETITIONS;
    }

    private static void runSize(List<WordRecord> words, int n, String prefix) {
        AutoComplete[] engines = {create(0), create(1)};
        for (AutoComplete engine : engines) Dataset.populate(engine, words, n);
        if (!engines[0].getSuggestions(prefix).equals(engines[1].getSuggestions(prefix))) {
            throw new AssertionError("Methods returned different suggestions at n=" + n);
        }
        int matches = 0;
        for (int i = 0; i < n; i++) if (words.get(i).getWord().startsWith(prefix)) matches++;
        // Untimed warm-up at each size; measured trials start afterwards.
        for (int method = 0; method < 2; method++) {
            timeInsertion(method, words, n);
            for (int warm = 0; warm < 3; warm++) timeSearch(engines[method], prefix);
        }
        double[][] insertion = new double[2][TRIALS];
        double[][] search = new double[2][TRIALS];
        for (int trial = 0; trial < TRIALS; trial++) {
            // Alternate method order to reduce systematic first/second-run bias.
            for (int j = 0; j < 2; j++) {
                int method = (trial + j) % 2;
                insertion[method][trial] = timeInsertion(method, words, n);
            }
            for (int j = 0; j < 2; j++) {
                int method = (trial + j) % 2;
                search[method][trial] = timeSearch(engines[method], prefix);
            }
        }
        for (int method = 0; method < 2; method++) {
            printRow("insertion", method, n, "", "", insertion[method]);
        }
        for (int method = 0; method < 2; method++) {
            printRow("search", method, n, prefix, Integer.toString(matches), search[method]);
        }
    }

    private static void printRow(String operation, int method, int n, String prefix, String matches, double[] trials) {
        System.out.printf("%s,%s,%d,%s,%s", operation, method == 0 ? "Trie" : "ArrayList", n, prefix, matches);
        double sum = 0;
        for (double trial : trials) {
            System.out.printf(Locale.ROOT, ",%.2f", trial);
            sum += trial;
        }
        System.out.printf(Locale.ROOT, ",%.2f%n", sum / trials.length);
    }
}
