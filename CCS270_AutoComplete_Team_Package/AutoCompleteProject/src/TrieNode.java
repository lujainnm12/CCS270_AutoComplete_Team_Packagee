import java.util.HashMap;
import java.util.Map;
import java.util.Collection;

/** A node is terminal exactly when it contains a word record. */
public class TrieNode {
    private final Map<Character, TrieNode> children = new HashMap<>();
    private WordRecord record;

    public TrieNode getChild(char c) { return children.get(c); }

    public TrieNode getOrCreateChild(char c) {
        TrieNode child = children.get(c);
        if (child == null) {
            child = new TrieNode();
            children.put(c, child);
        }
        return child;
    }

    public Collection<TrieNode> getChildren() { return children.values(); }
    public WordRecord getRecord() { return record; }
    public void setRecord(WordRecord record) { this.record = record; }
}
