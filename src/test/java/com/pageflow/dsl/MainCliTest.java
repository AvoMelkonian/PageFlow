package com.pageflow.dsl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Exercises CLI validation and the shared diagnostic table contract. */
class MainCliTest {
    @TempDir Path temporary;

    @Test
    void checkOnlyAcceptsValidProgramWithoutOutputDirectory() {
        assertEquals(0, Main.run(new String[]{"examples/exam_portal.dsl", "--check-only"}, System.out, System.err));
    }

    @Test
    void syntaxAndSemanticErrorsUseTheSharedTable() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream errors = new PrintStream(bytes);
        assertEquals(1, Main.run(new String[]{"src/test/resources/semantic/invalid/I_undeclared.dsl", "--check-only"}, System.out, errors));
        assertTrue(bytes.toString().contains("Code       | Line | Col | Message"));
        assertTrue(bytes.toString().contains("SEM-I"));
    }
}
