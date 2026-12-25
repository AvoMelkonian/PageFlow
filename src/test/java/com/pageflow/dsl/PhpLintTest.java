package com.pageflow.dsl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** Runs PHP's parser against every generated PHP source file when available. */
class PhpLintTest {
    @TempDir Path temporary;

    @Test
    void everyGeneratedPhpFilePassesPhpLint() throws Exception {
        Process availability;
        try { availability = new ProcessBuilder("php", "-v").redirectErrorStream(true).start(); }
        catch (Exception missing) { System.out.println("Skipping PHP lint: php is not installed or not on PATH"); assumeTrue(false, "PHP not installed"); return; }
        if (availability.waitFor() != 0) { System.out.println("Skipping PHP lint: php is not installed or not on PATH"); assumeTrue(false, "PHP not installed"); return; }
        Path output = temporary.resolve("generated");
        assertEquals(0, Main.run(new String[]{"examples/exam_portal.dsl", "-o", output.toString()}, System.out, System.err));
        try (Stream<Path> paths = Files.walk(output)) {
            for (Path php : paths.filter(p -> p.toString().endsWith(".php")).toList()) {
                Process lint = new ProcessBuilder("php", "-l", php.toString()).redirectErrorStream(true).start();
                String result = new String(lint.getInputStream().readAllBytes());
                assertEquals(0, lint.waitFor(), php + ": " + result);
            }
        }
    }
}
