package com.pageflow.dsl.semantic;

import com.pageflow.dsl.ast.Ast;
import com.pageflow.dsl.symtab.Symbol;

/** Checks function-call resolution, arity, and argument types. */
public final class CallPass {
    /** Runs call checks over all expressions in the program. */
    public void run(Ast.Program program, AnalysisContext c) {
        if (program == null) return;
        for (Ast.Declaration d : program.declarations()) {
            if (d instanceof Ast.FuncDecl f) {
                for (Ast.Statement s : f.statements()) statement(f, s, c);
                expression(f, f.result().value(), c);
            } else if (d instanceof Ast.PageDecl p) {
                for (Ast.VarDecl v : p.variables()) expression(p, v.initializer(), c);
                for (Ast.HtmlNode n : p.body()) html(p, n, c);
            }
            else if (d instanceof Ast.ControllerDecl r) {
                for (Ast.Route x : r.routes()) { expression(r, x.condition(), c); expression(r, x.data(), c); }
                expression(r, r.fallback().data(), c);
            }
        }
    }

    private void html(Ast.PageDecl p, Ast.HtmlNode n, AnalysisContext c) {
        if (n instanceof Ast.Interpolation i) expression(p, i.expression(), c);
        else if (n instanceof Ast.HtmlElement e) for (Ast.HtmlNode x : e.children()) html(p, x, c);
    }
    private void statement(Ast.FuncDecl f, Ast.Statement s, AnalysisContext c) {
        if (s instanceof Ast.VarDecl v) expression(f, v.initializer(), c);
        else if (s instanceof Ast.Assignment a) expression(f, a.value(), c);
        else if (s instanceof Ast.ReturnStmt r) expression(f, r.value(), c);
        else if (s instanceof Ast.CallStmt x) expression(f, x.call(), c);
        else if (s instanceof Ast.GoStmt x) expression(f, x.data(), c);
        else if (s instanceof Ast.IfStmt x) {
            expression(f, x.condition(), c);
            for (Ast.Statement y : x.thenStatements()) statement(f, y, c);
            for (Ast.Statement y : x.elseStatements()) statement(f, y, c);
        }
    }
    private void expression(Ast.Declaration owner, Ast.Expression e, AnalysisContext c) {
        if (e == null) return;
        if (e instanceof Ast.CallExpr call) {
            for (Ast.Expression a : call.arguments()) expression(owner, a, c);
            if (!(call.callee() instanceof Ast.Identifier id)) return;
            Symbol function = c.resolveGlobal(id.name()).orElse(null);
            if (function == null || function.kind() != Symbol.Kind.FUNCTION) {
                error(c, id, "SEM-I", "undeclared function '" + id.name() + "'");
                return;
            }
            if (call.arguments().size() != function.parameterTypes().size()) {
                error(c, call, "SEM-V", "wrong number of arguments for '" + id.name() + "': expected "
                        + function.parameterTypes().size() + ", got " + call.arguments().size());
            }
            int count = Math.min(call.arguments().size(), function.parameterTypes().size());
            for (int i = 0; i < count; i++) {
                SemanticType actual = c.typeOf(call.arguments().get(i));
                SemanticType expected = SemanticType.fromName(function.parameterTypes().get(i));
                if (actual != SemanticType.ERROR && actual != SemanticType.UNKNOWN && actual != expected)
                    error(c, call.arguments().get(i), "SEM-V", "argument " + (i + 1) + " of '" + id.name()
                            + "' expected " + expected + ", got " + actual);
            }
            expression(owner, call.callee(), c);
        } else if (e instanceof Ast.BinaryExpr b) { expression(owner, b.left(), c); expression(owner, b.right(), c); }
        else if (e instanceof Ast.UnaryExpr u) expression(owner, u.operand(), c);
        else if (e instanceof Ast.MemberExpr m) expression(owner, m.target(), c);
    }
    private static void error(AnalysisContext c, Ast.Node n, String code, String message) {
        c.diagnostics().error(code, message, n.line(), n.column(), "CallPass");
    }
}
