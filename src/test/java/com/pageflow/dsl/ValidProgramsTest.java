package com.pageflow.dsl;

import com.pageflow.dsl.frontend.ParserFacade;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidProgramsTest {
    @Test
    void everyValidFixtureParsesWithoutSyntaxIssues() throws Exception {
        try (Stream<Path> files = Files.list(Path.of("src/test/resources/valid"))) {
            for (Path file : files.filter(path -> path.toString().endsWith(".dsl")).toList()) {
                ParserFacade.ParseResult result = ParserFacade.parse(Files.readString(file));
                assertTrue(result.syntaxIssues().isEmpty(), () -> file + " produced " + result.syntaxIssues());
            }
        }
    }
}
