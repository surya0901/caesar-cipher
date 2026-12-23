# Needs only a JDK (17 or newer). No Maven, no Gradle, no downloads.

SOURCES := $(wildcard src/caesar/*.java)
TESTS   := $(wildcard test/caesar/*.java)

.PHONY: build test clean demo

build: out/.built

out/.built: $(SOURCES) $(TESTS)
	javac -Xlint:all -Werror -d out $(SOURCES) $(TESTS)
	@touch out/.built

test: build
	java -cp out caesar.Tests

clean:
	rm -rf out

# The jar the demo page runs. Java 17 bytecode, so it does not depend on the JDK that built it.
demo: $(SOURCES)
	rm -rf out/demo && mkdir -p out/demo
	javac --release 17 -d out/demo $(SOURCES)
	jar --create --file demo/caesar.jar --main-class caesar.Main -C out/demo .
