package com.enigma.mipwordle;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class WordChecker {
    private final Set<String> words = new HashSet<>();

    public WordChecker(MIPWordle plugin) {
        try (var stream = plugin.getResource("words.txt")) {
            if (stream == null) {
                plugin.getLogger().warning("words.txt is missing; using fallback word validation.");
                return;
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String word = line.trim().toUpperCase(Locale.ROOT);
                    if (word.matches("[A-Z]{5}")) {
                        words.add(word);
                    }
                }
            }
        } catch (Exception exception) {
            plugin.getLogger().severe("Could not load words.txt: " + exception.getMessage());
        }
        words.add("UMBRA");
    }

    public String normalize(String input) {
        return input == null ? "" : input.trim().toUpperCase(Locale.ROOT);
    }

    public boolean isValid(String input) {
        String word = normalize(input);
        return word.matches("[A-Z]{5}") && words.contains(word);
    }

    public String[] evaluate(String guess, String answer) {
        String[] result = new String[5];
        int[] remaining = new int[26];

        for (int i = 0; i < 5; i++) {
            if (guess.charAt(i) == answer.charAt(i)) {
                result[i] = "🟩";
            } else {
                remaining[answer.charAt(i) - 'A']++;
            }
        }

        for (int i = 0; i < 5; i++) {
            if (result[i] != null) {
                continue;
            }
            int index = guess.charAt(i) - 'A';
            if (remaining[index] > 0) {
                result[i] = "🟨";
                remaining[index]--;
            } else {
                result[i] = "⬛";
            }
        }
        return result;
    }
}
