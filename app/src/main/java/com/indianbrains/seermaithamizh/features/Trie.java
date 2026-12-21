package com.indianbrains.seermaithamizh.features;

import android.os.Build;

import com.indianbrains.seermaithamizh.helpers.MyLogger;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;


class TrieNode implements Serializable {
    Map<Character, TrieNode> children;
    boolean isEndOfWord;

    TrieNode() {
        this.children = new HashMap<>();
        this.isEndOfWord = false;
    }
}

public class Trie implements Serializable {
    private static final String TAG = "TrieNode";
    private final TrieNode root;

    public Trie() {
        this.root = new TrieNode();
    }

    // Serialization
    public static void saveTrieToFile(Trie trie, String filePath) {
        try (ObjectOutputStream oos = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new ObjectOutputStream(Files.newOutputStream(Paths.get(filePath))) // API 26+
                : new ObjectOutputStream(new FileOutputStream(filePath))) { // API 24-25
            oos.writeObject(trie);
        } catch (IOException ex) {
            MyLogger.e(TAG, "Error saving Trie to file: " + ex.getMessage(), ex);
        }
    }

    // Deserialization
    public static Trie loadTrieFromFile(String filePath) {
        try (ObjectInputStream ois = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new ObjectInputStream(Files.newInputStream(Paths.get(filePath))) // API 26+
                : new ObjectInputStream(new FileInputStream(filePath))) { // API 24-25
            return (Trie) ois.readObject();
        } catch (IOException | ClassNotFoundException ex) {
            MyLogger.e(TAG, "Error loading Trie from file: " + ex.getMessage(), ex);
            return null;
        }
    }

    // Add a new word to the Trie and update the serialized file
    public static void addWordAndUpdateFile(String word, String filePath) {
        // Deserialize existing Trie object
        Trie trie = loadTrieFromFile(filePath);

        // Add the new word
        if (trie != null) {
            trie.insert(word);
        }

        // Serialize the updated Trie back to the file
        saveTrieToFile(trie, filePath);
    }

    public void insert(String word) {
        TrieNode current = root;
        for (char ch : word.toCharArray()) {
            assert current != null;
            current.children.putIfAbsent(ch, new TrieNode());
            current = current.children.get(ch);
        }
        Objects.requireNonNull(current).isEndOfWord = true;
    }

    public List<String> predictiveSearch(String prefix) {
        List<String> suggestions = new ArrayList<>();
        TrieNode node = findNode(prefix);
        if (node != null) {
            collectWords(node, prefix, suggestions);
        }
        return suggestions;
    }

    private TrieNode findNode(String prefix) {
        TrieNode current = root;
        for (char ch : prefix.toCharArray()) {
            current = current.children.get(ch);
            if (current == null) {
                return null; // Prefix not found in the trie
            }
        }
        return current;
    }

    private void collectWords(TrieNode node, String prefix, List<String> suggestions) {
        if (node.isEndOfWord) {
            suggestions.add(prefix);
        }

        for (Map.Entry<Character, TrieNode> entry : node.children.entrySet()) {
            collectWords(entry.getValue(), prefix + entry.getKey(), suggestions);
        }
    }
}
