package com.pageflow.dsl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Verifies generated files against the reviewed exam portal golden output. */
class CodegenGoldenTest {
    @TempDir Path temporary;

    @Test
    void examPortalMatchesGoldenOutput() throws Exception {
        Path output = temporary.resolve("generated");
        assertEquals(0, Main.run(new String[]{"examples/exam_portal.dsl", "-o", output.toString(), "--graph"}, System.out, System.err));
        Path golden = Path.of("tests/golden/exam_portal");
        List<Path> expected;
        try (Stream<Path> files = Files.walk(golden)) { expected = files.filter(Files::isRegularFile).toList(); }
        List<Path> actual;
        try (Stream<Path> files = Files.walk(output)) { actual = files.filter(Files::isRegularFile).map(output::relativize).toList(); }
        assertEquals(expected.stream().map(golden::relativize).sorted().toList(), actual.stream().sorted().toList());
        for (Path file : expected) {
            Path relative = golden.relativize(file);
            assertEquals(Files.readString(file), Files.readString(output.resolve(relative)), "Mismatch: " + relative);
        }
    }
}
