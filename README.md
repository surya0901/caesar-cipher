# Caesar cipher

**[Live demo](https://surya0901.github.io/caesar-cipher/)** Runs this repository's own Java in the browser with [CheerpJ](https://cheerpj.com).

A Caesar cipher in Java that encrypts, decrypts, and breaks messages without the key using letter frequency analysis.

```
$ ./caesar encrypt 3 "Hello, World!"
Khoor, Zruog!

$ ./caesar encrypt 7 "The quick brown fox jumps over the lazy dog near the river bank" | ./caesar crack --top 3
shift  7  score      84.4  The quick brown fox jumps over the lazy dog near the rive...
shift 13  score     122.4  Nby kocwe vliqh zir dogjm ipyl nby futs xia hyul nby lcpy...
shift  0  score     132.3  Aol xbpjr iyvdu mve qbtwz vcly aol shgf kvn ulhy aol ypcl...
```

Needs a JDK, version 17 or newer, and nothing else. No Maven, no Gradle, no downloads.

```
make test                      # compile with all warnings as errors, run 33 checks
./caesar encrypt 3 "text"
./caesar decrypt 3 "text"
./caesar crack < secret.txt    # reads standard input when no text is given
```

The [Codédex tutorial](https://www.codedex.io/projects/create-a-caesar-cipher-with-java) covers encrypting and decrypting with a known shift. Breaking the cipher is the addition, along with a command line that works in a pipe.

## Encrypting

Each letter moves `shift` places along the alphabet and wraps around. Case is preserved, and anything that is not A to Z passes through unchanged.

The detail that trips people up is negative numbers. In Java `-3 % 26` is `-3`, not `23`, because `%` keeps the sign of the left side. Index an array with that and it throws. [`Caesar.java`](src/caesar/Caesar.java) reduces the shift once with `Math.floorMod`, which always gives 0 to 25, so every integer is a valid shift, including `Integer.MIN_VALUE`. Decrypting is then just encrypting with the negated shift.

## Breaking it

There are only 25 keys, so trying all of them is trivial. The real question is how a program knows which of 25 outputs is English.

English uses letters unevenly. About 12.7 percent are E and 0.07 percent are Z. [`Cracker.java`](src/caesar/Cracker.java) scores each candidate by how far its letter counts are from that profile, using the chi-squared statistic: for each letter, `(observed - expected)² / expected`, summed. The lowest score wins.

Dividing by the expected count matters. Three Zs where 0.1 were expected is much stronger evidence of a wrong key than three extra Es, and the division weights it accordingly. A plain sum of squared differences would let the common letters dominate.

One optimisation: the text is counted once. Shifting text by k only rotates its 26 letter counts by k places, so all 26 keys are scored from the same counts without recounting the message for each key. (The 26 candidate texts are still built, since `--top` may print any of them.)

## Where it fails

Frequency analysis is statistics, so it needs a sample. On a paragraph it recovers all 26 possible keys and the right answer beats the runner up by a wide margin. On a single sentence it usually works. On one unusual word it does not: `jazz` shifted by 4 is cracked as shift 25, giving `ofee`, because J and Z are so rare in English that almost any other reading looks more plausible. The test suite asserts this failure on purpose, so the limit is documented and not hidden. `--top N` exists for this case: print the best few candidates and let a person pick.

It also assumes English. Another language needs its own frequency table.

## Tests without a framework

[`Tests.java`](test/caesar/Tests.java) is a plain `main` method with a small `eq` and `check` helper. Failures are collected and all reported at the end, and the exit code is 1 if any failed, which is all a CI job needs. That keeps the project to a JDK and a Makefile. With more than a few classes JUnit would be worth the dependency.

`Main.run` returns the output as a string and takes standard input as a parameter, so the command line is tested directly without capturing `System.out`.
