package com.pageflow.dsl.semantic;

import com.pageflow.dsl.ast.Ast;
import com.pageflow.dsl.symtab.Symbol;

/** Infers expression types and checks declarations, assignments, and operators. */
public final class TypePass {
    /** Runs type analysis over the complete program. */
    public void run(Ast.Program program, AnalysisContext context) {
        if (program == null) return;
        for (Ast.Declaration d : program.declarations()) {
            if (d instanceof Ast.FuncDecl f) analyzeFunction(f, context);
            else if (d instanceof Ast.PageDecl p) analyzePage(p, context);
            else if (d instanceof Ast.ControllerDecl r) analyzeController(r, context);
        }
    }

    private void analyzeFunction(Ast.FuncDecl f, AnalysisContext c) {
        for (Ast.Statement s : f.statements()) statement(f, s, c);
        expression(f, f.result().value(), c);
    }

    private void analyzePage(Ast.PageDecl p, AnalysisContext c) {
        for (Ast.VarDecl v : p.variables()) declaration(p, v, c);
        for (Ast.HtmlNode n : p.body()) html(p, n, c);
    }

    private void analyzeController(Ast.ControllerDecl r, AnalysisContext c) {
        for (Ast.Route route : r.routes()) {
            if (route.condition() != null) expression(r, route.condition(), c);
            if (route.data() != null) expression(r, route.data(), c);
        }
        if (r.fallback().data() != null) expression(r, r.fallback().data(), c);
    }

    private void html(Ast.PageDecl owner, Ast.HtmlNode node, AnalysisContext c) {
        if (node instanceof Ast.Interpolation i) expression(owner, i.expression(), c);
        else if (node instanceof Ast.HtmlElement e) for (Ast.HtmlNode child : e.children()) html(owner, child, c);
    }

    private void statement(Ast.FuncDecl owner, Ast.Statement s, AnalysisContext c) {
        if (s instanceof Ast.VarDecl v) declaration(owner, v, c);
        else if (s instanceof Ast.Assignment a) {
            SemanticType left = declaredType(owner, a.name(), c);
            SemanticType right = expression(owner, a.value(), c);
            mismatch(c, a, left, right, "assignment to '" + a.name() + "'");
        } else if (s instanceof Ast.IfStmt i) {
            expression(owner, i.condition(), c);
            for (Ast.Statement x : i.thenStatements()) statement(owner, x, c);
            for (Ast.Statement x : i.elseStatements()) statement(owner, x, c);
        } else if (s instanceof Ast.ReturnStmt r) expression(owner, r.value(), c);
        else if (s instanceof Ast.CallStmt call) expression(owner, call.call(), c);
        else if (s instanceof Ast.GoStmt go && go.data() != null) expression(owner, go.data(), c);
    }

    private void declaration(Ast.Declaration owner, Ast.VarDecl v, AnalysisContext c) {
        if (v.initializer() != null)
            mismatch(c, v, SemanticType.fromName(typeName(v.type())), expression(owner, v.initializer(), c),
                    "initializer for '" + v.name() + "'");
    }

    /** Computes and records the type of one expression. */
    public SemanticType expression(Ast.Declaration owner, Ast.Expression e, AnalysisContext c) {
        if (e == null) return SemanticType.ERROR;
        SemanticType result;
        if (e instanceof Ast.Literal l) result = SemanticType.fromName(l.literalKind());
        else if (e instanceof Ast.Identifier i) {
            var symbol = c.resolve(owner, i.name());
            result = symbol.map(s -> SemanticType.fromName(s.declaredType())).orElse(SemanticType.ERROR);
            if (symbol.isEmpty()) error(c, i, "SEM-I", "undeclared identifier '" + i.name() + "'");
        } else if (e instanceof Ast.MemberExpr m) {
            SemanticType target = expression(owner, m.target(), c);
            result = target == SemanticType.ERROR ? SemanticType.ERROR : SemanticType.UNKNOWN;
        } else if (e instanceof Ast.UnaryExpr u) {
            SemanticType operand = expression(owner, u.operand(), c);
            if (operand == SemanticType.ERROR) result = SemanticType.ERROR;
            else if (u.operator().equals("!") && operand == SemanticType.BOOL) result = SemanticType.BOOL;
            else if (u.operator().equals("-") && operand == SemanticType.INT) result = SemanticType.INT;
            else { error(c, u, "SEM-IV", "invalid unary operator '" + u.operator() + "'"); result = SemanticType.ERROR; }
        } else if (e instanceof Ast.BinaryExpr b) {
            result = binary(owner, b, c);
        } else if (e instanceof Ast.CallExpr call) {
            for (Ast.Expression arg : call.arguments()) expression(owner, arg, c);
            result = callReturn(call, c);
        } else result = SemanticType.ERROR;
        c.typeOf(e, result);
        return result;
    }

    private SemanticType binary(Ast.Declaration owner, Ast.BinaryExpr b, AnalysisContext c) {
        SemanticType l = expression(owner, b.left(), c), r = expression(owner, b.right(), c);
        if (l == SemanticType.ERROR || r == SemanticType.ERROR) return SemanticType.ERROR;
        String op = b.operator();
        if (l == SemanticType.UNKNOWN || r == SemanticType.UNKNOWN) {
            if (op.equals("==") || op.equals("!=")) return SemanticType.BOOL;
            return SemanticType.UNKNOWN;
        }
        if ((op.equals("+") && l == SemanticType.STRING && r == SemanticType.STRING)
                || (op.equals("+") || op.equals("-") || op.equals("*") || op.equals("/"))
                && l == SemanticType.INT && r == SemanticType.INT) return op.equals("+") || op.equals("-")
                || op.equals("*") || op.equals("/") ? SemanticType.INT : SemanticType.ERROR;
        if (op.equals("&&") || op.equals("||")) {
            if (l == SemanticType.BOOL && r == SemanticType.BOOL) return SemanticType.BOOL;
        } else if (op.equals("==") || op.equals("!=")) {
            if (l == r) return SemanticType.BOOL;
        } else if (op.equals("<") || op.equals("<=") || op.equals(">") || op.equals(">=")) {
            if (l == SemanticType.INT && r == SemanticType.INT) return SemanticType.BOOL;
        }
        error(c, b, "SEM-IV", "invalid binary operator '" + op + "' for " + l + " and " + r);
        return SemanticType.ERROR;
    }

    private SemanticType callReturn(Ast.CallExpr call, AnalysisContext c) {
        if (call.callee() instanceof Ast.Identifier i)
            return c.resolveGlobal(i.name()).filter(s -> s.kind() == Symbol.Kind.FUNCTION)
                    .map(s -> SemanticType.fromName(s.returnType())).orElse(SemanticType.ERROR);
        return SemanticType.ERROR;
    }

    private SemanticType declaredType(Ast.Declaration owner, String name, AnalysisContext c) {
        return c.resolve(owner, name).map(s -> SemanticType.fromName(s.declaredType())).orElse(SemanticType.UNKNOWN);
    }

    private void mismatch(AnalysisContext c, Ast.Node n, SemanticType expected, SemanticType actual, String where) {
        if (expected != SemanticType.ERROR && actual != SemanticType.ERROR && actual != SemanticType.UNKNOWN
                && expected != actual)
            error(c, n, "SEM-III", "type mismatch in " + where + ": expected " + expected + ", got " + actual);
    }

    private static String typeName(Ast.TypeRef r) { return r instanceof Ast.TypeName n ? n.name() : null; }
    private static void error(AnalysisContext c, Ast.Node n, String code, String message) {
        c.diagnostics().error(code, message, n.line(), n.column(), "TypePass");
    }
}
