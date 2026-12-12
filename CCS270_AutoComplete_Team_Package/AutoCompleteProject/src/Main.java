import java.io.IOException;
import java.util.List;
import java.util.Scanner;

/** Console program. Adapted from the supplied reference project's menu. */
public class Main {
    public static void main(String[] args) {
        String path = args.length > 0 ? args[0] : Dataset.DEFAULT_FILE;
        List<WordRecord> words;
        try {
            words = Dataset.load(path);
        } catch (IOException e) {
            System.err.println("Cannot read dataset: " + path + ". See README.md.");
            return;
        }
        if (words.isEmpty()) {
            System.err.println("Dataset contains no valid English words.");
            return;
        }
        AutoComplete trie = new Trie();
        AutoComplete linear = new LinearAutoComplete();
        Dataset.populate(trie, words, words.size());
        Dataset.populate(linear, words, words.size());
        System.out.println("Auto-Complete System | Loaded " + words.size() + " unique words");

        try (Scanner input = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n1. Trie  2. Linear Search  0. Exit");
                System.out.print("Choice: ");
                if (!input.hasNextLine()) break;
                String choice = input.nextLine().trim();
                if (choice.equals("0")) break;
                if (!choice.equals("1") && !choice.equals("2")) {
                    System.out.println("Invalid choice. Enter 0, 1 or 2.");
                    continue;
                }
                System.out.print("Enter prefix: ");
                if (!input.hasNextLine()) break;
                String prefix = input.nextLine();
                if (WordRecord.normalize(prefix) == null) {
                    System.out.println("Invalid prefix. Enter English letters only.");
                    continue;
                }
                AutoComplete engine = choice.equals("1") ? trie : linear;
                List<String> suggestions = engine.getSuggestions(prefix);
                if (suggestions.isEmpty()) {
                    System.out.println("No suggestions found.");
                    continue;
                }
                for (int i = 0; i < suggestions.size(); i++) {
                    System.out.println((i + 1) + ". " + suggestions.get(i));
                }
                while (true) {
                    System.out.print("Select number (0 to skip): ");
                    if (!input.hasNextLine()) return;
                    String selection = input.nextLine().trim();
                    int index;
                    try { index = Integer.parseInt(selection); }
                    catch (NumberFormatException e) {
                        System.out.println("Invalid input. Enter a number.");
                        continue;
                    }
                    if (index < 0 || index > suggestions.size()) {
                        System.out.println("Invalid selection. Choose a displayed number or 0.");
                        continue;
                    }
                    if (index > 0) {
                        String word = suggestions.get(index - 1);
                        trie.updateFrequency(word);
                        linear.updateFrequency(word);
                        System.out.println("You selected: " + word);
                    }
                    break;
                }
            }
        }
        System.out.println("Thank you for using the system.");
    }
}
