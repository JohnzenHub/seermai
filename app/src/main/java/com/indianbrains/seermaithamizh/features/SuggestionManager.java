package com.indianbrains.seermaithamizh.features;

import android.content.Context;

import com.indianbrains.seermaithamizh.helpers.MyLogger;

import java.util.List;

public class SuggestionManager {
    private final String TAG = "SuggestionManager";
    private Trie trie;
    private final String filePath;
    private StringBuilder composedText;

    public SuggestionManager(Context context) {
        String fileName = "trie_data.ser";
        this.filePath = String.format("%s/%s", context.getFilesDir().getPath(), fileName);
        this.composedText = new StringBuilder();
    }

    public void initialize() {
        saveTrieToFile();
        this.trie = Trie.loadTrieFromFile(filePath);
    }

    public void onCharacterInput(char code) {
        if(code == ' ' || code == '.' || code == ',' || code == '@') {
            composedText.setLength(0);
        } else {
            composedText.append(code);
            showSuggestions(composedText.toString());
        }
    }

    private void showSuggestions(String prefix) {
        if (!prefix.isEmpty()) {
            List<String> suggestions = trie.predictiveSearch(prefix);
            MyLogger.d(TAG, "Suggestions: " + suggestions);
            // Code to Update UI
        }
    }

    private void saveTrieToFile() {
        trie = new Trie();
        trie.insert("apple");
        trie.insert("app");
        trie.insert("apricot");
        trie.insert("bat");
        trie.insert("batman");
        trie.insert("தமிழ்");
        trie.insert("தமிழர்");
        trie.insert("தாய்மொழி");
        trie.insert("உலகம்");
        for (String word : new String[]{"தாயகம்", "தமிழர்கள்", "மொழி", "தோற்றம்", "ஆசியா", "இந்தியா"}) {
            trie.insert(word);
        }
        Trie.saveTrieToFile(trie, filePath);
    }

    public void destroy() {
        // Clean up if needed
    }
}
