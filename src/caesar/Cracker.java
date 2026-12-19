package caesar;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Breaks a Caesar cipher without the key.
 *
 * There are only 25 possible keys, so trying them all is easy. The work is in
 * deciding which of the 25 results is English without a person reading them.
 * English uses its letters unevenly: about 12.7% of letters are E and 0.07%
 * are Z. The right key is the one whose output has letter frequencies closest
 * to that profile.
 */
public final class Cracker {
    /** Share of each letter A to Z in typical English text, in percent. */
    static final double[] ENGLISH = {
        8.167, 1.492, 2.782, 4.253, 12.702, 2.228, 2.015, 6.094, 6.966, 0.153, 0.772, 4.025, 2.406,
        6.749, 7.507, 1.929, 0.095, 5.987, 6.327, 9.056, 2.758, 0.978, 2.360, 0.150, 1.974, 0.074
    };

    /** One candidate decryption and how far it is from English. Lower is better. */
    public record Guess(int shift, double score, String text) {}

    private Cracker() {}

    /** The most likely decryption. */
    public static Guess crack(String ciphertext) {
        return rank(ciphertext).get(0);
    }

    /** All 26 candidates, most English-like first. */
    public static List<Guess> rank(String ciphertext) {
        // Count the letters once. Shifting the text by k just rotates these
        // counts by k positions, so each key can be scored from the same 26
        // numbers instead of recounting the whole text for every key.
        int[] counts = letterCounts(ciphertext);
        int letters = 0;
        for (int n : counts) letters += n;

        List<Guess> guesses = new ArrayList<>(Caesar.ALPHABET);
        for (int shift = 0; shift < Caesar.ALPHABET; shift++) {
            double score = letters == 0 ? 0 : chiSquared(counts, letters, shift);
            guesses.add(new Guess(shift, score, Caesar.decrypt(ciphertext, shift)));
        }
        guesses.sort(Comparator.comparingDouble(Guess::score));
        return guesses;
    }

    /**
     * Chi-squared distance between the text decrypted with `shift` and English.
     *
     * For each letter: (observed - expected)^2 / expected, summed. Dividing by
     * the expected count is what makes this better than a plain sum of
     * squared differences. Seeing three Zs where 0.1 were expected is far
     * more surprising than seeing three extra Es, and the division weights
     * it that way.
     */
    static double chiSquared(int[] counts, int letters, int shift) {
        double total = 0;
        for (int plain = 0; plain < Caesar.ALPHABET; plain++) {
            // Under this key, plaintext letter `plain` appears in the
            // ciphertext as the letter `shift` places further on.
            int observed = counts[(plain + shift) % Caesar.ALPHABET];
            double expected = ENGLISH[plain] / 100.0 * letters;
            double diff = observed - expected;
            total += diff * diff / expected;
        }
        return total;
    }

    static int[] letterCounts(String text) {
        int[] counts = new int[Caesar.ALPHABET];
        for (int i = 0; i < text.length(); i++) {
            char c = Character.toLowerCase(text.charAt(i));
            if (c >= 'a' && c <= 'z') counts[c - 'a']++;
        }
        return counts;
    }
}
