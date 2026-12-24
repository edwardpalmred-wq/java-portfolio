package portfolio.spelling;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

/** Single-edit spelling suggestions for a small English or Swedish dictionary. */
public final class Spellcheck {
    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyzåäö";
    private final Set<String> words = new HashSet<>();
    private int longest;

    public Spellcheck(Collection<String> dictionary) {
        for (String line : dictionary) {
            String word = normalize(line);
            if (!word.isEmpty()) {
                words.add(word);
                longest = Math.max(longest, word.length());
            }
        }
    }

    private static String normalize(String word) {
        return word.strip().toLowerCase(Locale.ROOT);
    }

    public boolean contains(String word) {
        return words.contains(normalize(word));
    }

    /** Return sorted, unique suggestions. Known words need no correction. */
    public List<String> suggest(String input) {
        String word = normalize(input);
        // Even a split cannot produce two dictionary words beyond this limit.
        if (word.isEmpty() || words.contains(word) || word.length() > 2L * longest) {
            return List.of();
        }
        Set<String> suggestions = new TreeSet<>();
        for (int i = 0; i <= word.length(); i++) {
            String left = word.substring(0, i);
            String right = word.substring(i);
            if (i > 0 && i < word.length() && words.contains(left) && words.contains(right)) {
                suggestions.add(left + " " + right);
            }
            if (word.length() > longest + 1) {
                continue;
            }

            // Deletion and transposition of two adjacent letters.
            if (!right.isEmpty()) {
                check(left + right.substring(1), suggestions);
            }
            if (right.length() >= 2) {
                check(left + right.charAt(1) + right.charAt(0) + right.substring(2), suggestions);
            }

            // Insertion can also happen after the last letter. Replacement cannot.
            for (int j = 0; j < ALPHABET.length(); j++) {
                char letter = ALPHABET.charAt(j);
                if (word.length() < longest) {
                    check(left + letter + right, suggestions);
                }
                if (!right.isEmpty() && word.length() <= longest) {
                    check(left + letter + right.substring(1), suggestions);
                }
            }
        }
        return List.copyOf(suggestions);
    }

    private void check(String candidate, Set<String> suggestions) {
        if (words.contains(candidate)) {
            suggestions.add(candidate);
        }
    }
}
