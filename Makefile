# Needs only a JDK (17 or newer). No Maven, no Gradle, no downloads.

SOURCES := $(wildcard src/caesar/*.java)
TESTS   := $(wildcard test/caesar/*.java)

.PHONY: build test clean

build: out/.built

out/.built: $(SOURCES) $(TESTS)
	javac -Xlint:all -Werror -d out $(SOURCES) $(TESTS)
	@touch out/.built

test: build
	java -cp out caesar.Tests

clean:
	rm -rf out
