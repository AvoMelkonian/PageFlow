package com.pageflow.dsl.semantic;

import com.pageflow.dsl.ast.Ast;

/** Checks return expressions against their enclosing function signatures. */
public final class ReturnPass {
    /** Runs return-type and simple path checks. */
    public void run(Ast.Program program, AnalysisContext c) {
        if (program == null) return;
        for (Ast.Declaration d : program.declarations()) if (d instanceof Ast.FuncDecl f) {
            SemanticType expected = type(f.returnType());
            for (Ast.Statement s : f.statements()) statements(f, s, expected, c);
            if (f.result() == null) error(c, f, "SEM-VI", "non-void function has no return on all paths");
            else check(f.result(), c.typeOf(f.result().value()), expected, c);
        }
    }
    private void statements(Ast.FuncDecl f, Ast.Statement s, SemanticType expected, AnalysisContext c) {
        if (s instanceof Ast.ReturnStmt r) check(r, c.typeOf(r.value()), expected, c);
        else if (s instanceof Ast.IfStmt i) {
            for (Ast.Statement x : i.thenStatements()) statements(f, x, expected, c);
            for (Ast.Statement x : i.elseStatements()) statements(f, x, expected, c);
        }
    }
    private void check(Ast.ReturnStmt r, SemanticType actual, SemanticType expected, AnalysisContext c) {
        if (actual != SemanticType.ERROR && actual != expected)
            error(c, r, "SEM-VI", "return type mismatch: expected " + expected + ", got " + actual);
    }
    private static SemanticType type(Ast.TypeRef r) { return r instanceof Ast.TypeName n ? SemanticType.fromName(n.name()) : SemanticType.UNKNOWN; }
    private static void error(AnalysisContext c, Ast.Node n, String code, String message) {
        c.diagnostics().error(code, message, n.line(), n.column(), "ReturnPass");
    }
}
