package com.pageflow.dsl.semantic;

import com.pageflow.dsl.ast.AstBuilder;
import com.pageflow.dsl.frontend.ParserFacade;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/** Fixture tests for the semantic-analysis passes. */
class SemanticAnalysisTest {
    @Test
    void eachInvalidFixtureHasExactlyItsExpectedCode() throws Exception {
        try (Stream<Path> files = Files.list(Path.of("src/test/resources/semantic/invalid"))) {
            for (Path file : files.filter(p -> p.toString().endsWith(".dsl")).toList()) {
                String source = Files.readString(file);
                String expected = source.lines().findFirst().orElseThrow().substring("// EXPECT: ".length());
                AnalysisContext context = analyze(source, file);
                assertEquals(1, context.diagnostics().size(), file.toString());
                assertEquals(expected, context.diagnostics().diagnostics().get(0).code(), file.toString());
            }
        }
    }

    @Test
    void validControlAndForwardReferenceHaveNoDiagnostics() throws Exception {
        for (String name : new String[]{"control.dsl", "forward_reference.dsl"}) {
            Path file = Path.of("src/test/resources/semantic/valid", name);
            assertEquals(0, analyze(Files.readString(file), file).diagnostics().size(), file.toString());
        }
    }

    @Test
    void stringAdditionHasStringType() {
        String source = "func join(string left, string right): string { return left + right; }";
        var parsed = ParserFacade.parse(source);
        var program = new AstBuilder().build(parsed.parseTree());
        AnalysisContext context = new SemanticAnalyzer().analyze(program).context();
        assertEquals(0, context.diagnostics().size());
        var function = (com.pageflow.dsl.ast.Ast.FuncDecl) program.declarations().get(0);
        assertEquals(SemanticType.STRING, context.typeOf(function.result().value()));
    }

    @Test
    void oneBadDeclarationDoesNotCascade() throws Exception {
        Path file = Path.of("src/test/resources/semantic/valid/cascading_suppressed.dsl");
        AnalysisContext context = analyze(Files.readString(file), file);
        assertEquals(1, context.diagnostics().size());
        assertEquals("SEM-II", context.diagnostics().diagnostics().get(0).code());
    }

    private AnalysisContext analyze(String source, Path file) {
        ParserFacade.ParseResult parsed = ParserFacade.parse(source);
        assertTrue(parsed.syntaxIssues().isEmpty(), file + ": " + parsed.syntaxIssues());
        var builder = new AstBuilder();
        var program = builder.build(parsed.parseTree());
        assertTrue(builder.problems().isEmpty(), file + ": " + builder.problems());
        return new SemanticAnalyzer().analyze(program).context();
    }
}
