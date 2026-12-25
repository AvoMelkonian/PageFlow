package com.pageflow.dsl.semantic;

import com.pageflow.dsl.ast.Ast;

/** Checks that conditional-controller and statement conditions are boolean. */
public final class ConditionPass {
    /** Runs condition checks using types computed by TypePass. */
    public void run(Ast.Program program, AnalysisContext c) {
        if (program == null) return;
        for (Ast.Declaration d : program.declarations()) {
            if (d instanceof Ast.ControllerDecl r) for (Ast.Route x : r.routes()) check(x.condition(), c);
            if (d instanceof Ast.FuncDecl f) for (Ast.Statement s : f.statements()) statements(s, c);
        }
    }
    private void statements(Ast.Statement s, AnalysisContext c) {
        if (s instanceof Ast.IfStmt i) {
            check(i.condition(), c);
            for (Ast.Statement x : i.thenStatements()) statements(x, c);
            for (Ast.Statement x : i.elseStatements()) statements(x, c);
        }
    }
    private void check(Ast.Expression e, AnalysisContext c) {
        if (e != null && c.typeOf(e) != SemanticType.ERROR && c.typeOf(e) != SemanticType.BOOL)
            c.diagnostics().error("SEM-VII", "condition must have type bool", e.line(), e.column(), "ConditionPass");
    }
}
