package caesar;

/**
 * The Caesar cipher: every letter is moved a fixed number of places along the
 * alphabet, wrapping from Z back to A. Case is kept. Anything that is not an
 * unaccented Latin letter (digits, spaces, punctuation, é, ß) is left alone.
 */
public final class Caesar {
    public static final int ALPHABET = 26;

    private Caesar() {}

    public static String encrypt(String text, int shift) {
        // Any integer is a valid shift. Reduce it to 0..25 once, up front.
        // Java's % keeps the sign of the left operand, so -3 % 26 is -3, not
        // 23. Math.floorMod always returns a non-negative result here.
        int by = Math.floorMod(shift, ALPHABET);

        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            out.append(shiftChar(text.charAt(i), by));
        }
        return out.toString();
    }

    /** Decrypting is encrypting with the opposite shift. */
    public static String decrypt(String text, int shift) {
        return encrypt(text, -shift);
    }

    private static char shiftChar(char c, int by) {
        if (c >= 'a' && c <= 'z') return (char) ('a' + (c - 'a' + by) % ALPHABET);
        if (c >= 'A' && c <= 'Z') return (char) ('A' + (c - 'A' + by) % ALPHABET);
        return c;
    }
}
