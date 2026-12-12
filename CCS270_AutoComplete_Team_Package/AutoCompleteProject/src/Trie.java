import java.util.ArrayList;
import java.util.List;

/** Prefix-tree alternative, adapted from the supplied reference project. */
public class Trie implements AutoComplete {
    private final TrieNode root = new TrieNode();
    private int count;

    @Override
    public void insert(String word, int rank) {
        String value = WordRecord.normalize(word);
        if (value == null || rank < 0) return;
        TrieNode node = root;
        for (int i = 0; i < value.length(); i++) {
            node = node.getOrCreateChild(value.charAt(i));
        }
        // A duplicate preserves the first rank and the existing frequency.
        if (node.getRecord() == null) {
            node.setRecord(new WordRecord(value, rank));
            count++;
        }
    }

    private TrieNode findPrefix(String prefix) {
        TrieNode node = root;
        for (int i = 0; i < prefix.length(); i++) {
            node = node.getChild(prefix.charAt(i));
            if (node == null) return null;
        }
        return node;
    }

    private void collectWords(TrieNode node, List<WordRecord> matches) {
        if (node.getRecord() != null) matches.add(node.getRecord());
        for (TrieNode child : node.getChildren()) collectWords(child, matches);
    }

    @Override
    public List<String> getSuggestions(String prefix) {
        String value = WordRecord.normalize(prefix);
        List<WordRecord> matches = new ArrayList<>();
        if (value != null) {
            TrieNode node = findPrefix(value);
            if (node != null) collectWords(node, matches);
        }
        return WordRecord.topFive(matches);
    }

    @Override
    public void updateFrequency(String word) {
        String value = WordRecord.normalize(word);
        if (value == null) return;
        TrieNode node = findPrefix(value);
        if (node != null && node.getRecord() != null) node.getRecord().incrementFrequency();
    }

    @Override
    public int size() { return count; }
}
