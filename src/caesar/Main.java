package caesar;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/** Command line front end. Run with no arguments for usage. */
public final class Main {
    private static final String USAGE = """
        usage:
          caesar encrypt <shift> [text]
          caesar decrypt <shift> [text]
          caesar crack [--top N] [text]

        With no text argument, input is read from standard input, so files
        and pipes work:  caesar encrypt 3 < letter.txt | caesar crack
        """;

    public static void main(String[] args) {
        try {
            System.out.println(run(args, null));
        } catch (IllegalArgumentException e) {
            System.err.println("error: " + e.getMessage());
            System.err.print(USAGE);
            System.exit(2);
        } catch (IOException e) {
            System.err.println("error: could not read input: " + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * Does the work and returns what should be printed. Kept separate from
     * main so tests can call it without capturing System.out. `stdin` is the
     * text to use when none is given as an argument. Pass null to read the
     * real standard input.
     */
    static String run(String[] args, String stdin) throws IOException {
        if (args.length == 0) throw new IllegalArgumentException("no command given");
        String[] rest = Arrays.copyOfRange(args, 1, args.length);

        switch (args[0]) {
            case "encrypt":
            case "decrypt": {
                if (rest.length == 0) throw new IllegalArgumentException(args[0] + " needs a shift");
                int shift = parseInt(rest[0], "shift");
                String text = textFrom(rest, 1, stdin);
                return args[0].equals("encrypt") ? Caesar.encrypt(text, shift) : Caesar.decrypt(text, shift);
            }
            case "crack": {
                int top = 1;
                int from = 0;
                if (rest.length >= 1 && rest[0].equals("--top")) {
                    if (rest.length < 2) throw new IllegalArgumentException("--top needs a number");
                    top = parseInt(rest[1], "--top value");
                    if (top < 1 || top > Caesar.ALPHABET) throw new IllegalArgumentException("--top must be 1 to 26");
                    from = 2;
                }
                List<Cracker.Guess> guesses = Cracker.rank(textFrom(rest, from, stdin));
                if (top == 1) {
                    Cracker.Guess best = guesses.get(0);
                    return "shift " + best.shift() + "\n" + best.text();
                }
                StringBuilder out = new StringBuilder();
                for (Cracker.Guess g : guesses.subList(0, top)) {
                    out.append(String.format("shift %2d  score %9.1f  %s%n", g.shift(), g.score(), preview(g.text())));
                }
                return out.toString().stripTrailing();
            }
            default:
                throw new IllegalArgumentException("unknown command: " + args[0]);
        }
    }

    private static int parseInt(String value, String what) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(what + " must be a whole number, got: " + value);
        }
    }

    private static String textFrom(String[] args, int from, String stdin) throws IOException {
        if (args.length > from) return String.join(" ", Arrays.copyOfRange(args, from, args.length));
        if (stdin != null) return stdin;
        return new String(System.in.readAllBytes(), StandardCharsets.UTF_8).stripTrailing();
    }

    private static String preview(String text) {
        String oneLine = text.replaceAll("\\s+", " ").strip();
        return oneLine.length() <= 60 ? oneLine : oneLine.substring(0, 57) + "...";
    }
}
