package com.pageflow.dsl.semantic;

import com.pageflow.dsl.ast.Ast;

/** Validates overload rules; currently intentionally empty because the DSL has no overload syntax. */
public final class OverloadPass {
    /** Runs overload validation. There is no work until overloads are added to the language. */
    public void run(Ast.Program program, AnalysisContext context) { }
}
