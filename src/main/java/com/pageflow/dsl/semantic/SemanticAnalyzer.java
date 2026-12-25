package com.pageflow.dsl.semantic;

import com.pageflow.dsl.ast.Ast;

/** Coordinates the semantic passes in their required fixed order. */
public final class SemanticAnalyzer {
    /** An immutable result for one analysis run. */
    public record Result(AnalysisContext context) {
        public DiagnosticCollector diagnostics() { return context.diagnostics(); }
    }

    /** Analyzes a program with a fresh context and returns all diagnostics. */
    public Result analyze(Ast.Program program) {
        AnalysisContext c = new AnalysisContext();
        new DeclarationPass().run(program, c);
        new TypePass().run(program, c);
        new CallPass().run(program, c);
        new ReturnPass().run(program, c);
        new OverloadPass().run(program, c);
        new ConditionPass().run(program, c);
        return new Result(c);
    }
}
