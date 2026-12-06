package com.pageflow.dsl;

import com.pageflow.dsl.frontend.ParserFacade;
import com.pageflow.dsl.frontend.SyntaxErrorListener;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class InvalidProgramsTest {
    @Test
    void everyInvalidFixtureReportsItsExpectedFirstIssue() throws Exception {
        try (Stream<Path> files = Files.list(Path.of("src/test/resources/invalid"))) {
            for (Path file : files.filter(path -> path.toString().endsWith(".dsl")).toList()) {
                String source = Files.readString(file);
                String expected = source.lines().findFirst().orElseThrow().replace("// EXPECT ", "");
                String[] location = expected.split(":");
                ParserFacade.ParseResult result = ParserFacade.parse(source);
                assertFalse(result.syntaxIssues().isEmpty(), () -> file + " produced no issues");
                SyntaxErrorListener.SyntaxIssue first = result.syntaxIssues().get(0);
                assertEquals(Integer.parseInt(location[0]), first.line(), file.toString());
                assertEquals(Integer.parseInt(location[1]), first.column(), file.toString());
            }
        }
    }
}
