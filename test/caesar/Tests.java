package caesar;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests with no framework, so the project needs nothing but a JDK.
 * Each check records a failure instead of throwing, so one run reports
 * everything that is wrong. Exit code is 1 if anything failed.
 */
public final class Tests {
    private static final List<String> failures = new ArrayList<>();
    private static int checks = 0;

    private static final String PASSAGE =
        "It is a truth universally acknowledged, that a single man in possession of a good fortune, "
        + "must be in want of a wife. However little known the feelings or views of such a man may be "
        + "on his first entering a neighbourhood, this truth is so well fixed in the minds of the "
        + "surrounding families, that he is considered the rightful property of some one or other of "
        + "their daughters.";

    public static void main(String[] args) throws Exception {
        encryption();
        cracking();
        commandLine();

        System.out.println(checks + " checks, " + failures.size() + " failed");
        failures.forEach(f -> System.out.println("  FAIL " + f));
        if (!failures.isEmpty()) System.exit(1);
    }

    static void encryption() {
        eq("classic shift of three", "Khoor, Zruog!", Caesar.encrypt("Hello, World!", 3));
        eq("wraps past z", "abc", Caesar.encrypt("xyz", 3));
        eq("wraps past Z keeping case", "Abc aBC", Caesar.encrypt("Xyz xYZ", 3));
        eq("non letters untouched", "1 + 1 = 2? é ß 日本", Caesar.encrypt("1 + 1 = 2? é ß 日本", 7));
        eq("shift 0 is identity", "Same", Caesar.encrypt("Same", 0));
        eq("shift 26 is identity", "Same", Caesar.encrypt("Same", 26));
        eq("negative shift goes backwards", "xyz", Caesar.encrypt("abc", -3));
        eq("large shifts reduce", Caesar.encrypt("abc", 3), Caesar.encrypt("abc", 3 + 26 * 1000));
        eq("large negative shifts reduce", Caesar.encrypt("abc", 23), Caesar.encrypt("abc", -3 - 26 * 1000));
        eq("extreme ints do not overflow", Caesar.encrypt("abc", Math.floorMod(Integer.MIN_VALUE, 26)),
            Caesar.encrypt("abc", Integer.MIN_VALUE));
        eq("empty string", "", Caesar.encrypt("", 5));
        eq("rot13 twice is identity", PASSAGE, Caesar.encrypt(Caesar.encrypt(PASSAGE, 13), 13));

        boolean roundTrips = true;
        for (int shift = -60; shift <= 60; shift++) {
            roundTrips &= PASSAGE.equals(Caesar.decrypt(Caesar.encrypt(PASSAGE, shift), shift));
        }
        check("decrypt undoes encrypt for every shift from -60 to 60", roundTrips);
    }

    static void cracking() {
        boolean allFound = true;
        for (int shift = 0; shift < 26; shift++) {
            Cracker.Guess guess = Cracker.crack(Caesar.encrypt(PASSAGE, shift));
            allFound &= guess.shift() == shift && guess.text().equals(PASSAGE);
        }
        check("recovers every possible key on a paragraph", allFound);

        eq("recovers a single sentence", 11,
            Cracker.crack(Caesar.encrypt("Meet me at the station at nine tonight and bring the letters.", 11)).shift());

        List<Cracker.Guess> ranked = Cracker.rank(Caesar.encrypt(PASSAGE, 5));
        eq("rank returns all 26 keys", 26, ranked.size());
        boolean sorted = true;
        for (int i = 1; i < ranked.size(); i++) sorted &= ranked.get(i - 1).score() <= ranked.get(i).score();
        check("rank is sorted best first", sorted);
        check("the right key wins by a wide margin", ranked.get(1).score() > 5 * ranked.get(0).score());

        eq("counts ignore case and non letters", 3, Cracker.letterCounts("A a-a! 1")[0]);
        eq("text with no letters does not crash", 0, Cracker.crack("1234 !?").shift());
        eq("empty text does not crash", "", Cracker.crack("").text());

        // Frequency analysis needs enough text. This is a documented limit, not a bug.
        check("a very short word can be guessed wrong",
            Cracker.crack(Caesar.encrypt("jazz", 4)).shift() != 4);
    }

    static void commandLine() throws Exception {
        eq("cli encrypt", "Khoor", Main.run(new String[] {"encrypt", "3", "Hello"}, ""));
        eq("cli joins words", "Khoor Zruog", Main.run(new String[] {"encrypt", "3", "Hello", "World"}, ""));
        eq("cli decrypt with negative shift", "Khoor", Main.run(new String[] {"decrypt", "-3", "Hello"}, ""));
        eq("cli reads stdin when no text given", "Khoor", Main.run(new String[] {"encrypt", "3"}, "Hello"));
        check("cli crack reports the shift",
            Main.run(new String[] {"crack"}, Caesar.encrypt(PASSAGE, 9)).startsWith("shift 9\nIt is a truth"));
        eq("cli crack --top lists that many", 3,
            Main.run(new String[] {"crack", "--top", "3"}, Caesar.encrypt(PASSAGE, 9)).split("\n").length);

        rejects("no command", new String[] {});
        rejects("unknown command", new String[] {"scramble", "3", "x"});
        rejects("missing shift", new String[] {"encrypt"});
        rejects("non numeric shift", new String[] {"encrypt", "three", "x"});
        rejects("--top out of range", new String[] {"crack", "--top", "0", "x"});
    }

    private static void eq(String name, Object expected, Object actual) {
        checks++;
        if (!expected.equals(actual)) failures.add(name + ": expected <" + expected + "> but got <" + actual + ">");
    }

    private static void check(String name, boolean ok) {
        checks++;
        if (!ok) failures.add(name);
    }

    private static void rejects(String name, String[] args) throws Exception {
        checks++;
        try {
            Main.run(args, "");
            failures.add(name + ": expected an error");
        } catch (IllegalArgumentException expected) {
            // good
        }
    }
}
