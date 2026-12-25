package com.pageflow.dsl.ast;

import java.util.*;

public final class AstPrinter {
    public String print(Ast.Node n) {
        StringBuilder b = new StringBuilder();
        append(n, b, 0);
        return b.toString();
    }

    private void append(Ast.Node n, StringBuilder b, int d) {
        if (n == null) return;
        b.append("  ".repeat(d)).append(label(n)).append(" @line ").append(n.line()).append('\n');
        if (n instanceof Ast.Program x) each(x.declarations(), b, d + 1);
        else if (n instanceof Ast.FuncDecl x) {
            each(x.parameters(), b, d + 1);
            child(x.returnType(), b, d + 1);
            each(x.statements(), b, d + 1);
            child(x.result(), b, d + 1);
        } else if (n instanceof Ast.PageDecl x) {
            each(x.variables(), b, d + 1);
            each(x.head(), b, d + 1);
            each(x.body(), b, d + 1);
        } else if (n instanceof Ast.ControllerDecl x) {
            each(x.routes(), b, d + 1);
            child(x.fallback(), b, d + 1);
        } else if (n instanceof Ast.VarDecl x) {
            child(x.type(), b, d + 1);
            child(x.initializer(), b, d + 1);
        } else if (n instanceof Ast.Parameter x) child(x.type(), b, d + 1);
        else if (n instanceof Ast.HtmlElement x) {
            each(x.attributes(), b, d + 1);
            each(x.children(), b, d + 1);
        } else if (n instanceof Ast.Interpolation x) child(x.expression(), b, d + 1);
        else if (n instanceof Ast.Route x) {
            child(x.condition(), b, d + 1);
            child(x.data(), b, d + 1);
        } else if (n instanceof Ast.IfStmt x) {
            child(x.condition(), b, d + 1);
            each(x.thenStatements(), b, d + 1);
            each(x.elseStatements(), b, d + 1);
        } else if (n instanceof Ast.Assignment x) child(x.value(), b, d + 1);
        else if (n instanceof Ast.ReturnStmt x) child(x.value(), b, d + 1);
        else if (n instanceof Ast.GoStmt x) child(x.data(), b, d + 1);
        else if (n instanceof Ast.CallStmt x) child(x.call(), b, d + 1);
        else if (n instanceof Ast.BinaryExpr x) {
            child(x.left(), b, d + 1);
            child(x.right(), b, d + 1);
        } else if (n instanceof Ast.UnaryExpr x) child(x.operand(), b, d + 1);
        else if (n instanceof Ast.CallExpr x) {
            child(x.callee(), b, d + 1);
            each(x.arguments(), b, d + 1);
        } else if (n instanceof Ast.MemberExpr x) child(x.target(), b, d + 1);
    }

    private void child(Ast.Node n, StringBuilder b, int d) {
        append(n, b, d);
    }

    private void each(List<? extends Ast.Node> xs, StringBuilder b, int d) {
        for (Ast.Node x : xs) append(x, b, d);
    }

    private String label(Ast.Node n) {
        if (n instanceof Ast.Program x) return "Program(declarations=" + x.declarations().size() + ")";
        if (n instanceof Ast.RoleDecl x) return "RoleDecl(name=" + x.name() + ")";
        if (n instanceof Ast.FuncDecl x) return "FuncDecl(name=" + x.name() + ")";
        if (n instanceof Ast.PageDecl x) return "PageDecl(name=" + x.name() + ")";
        if (n instanceof Ast.ControllerDecl x)
            return "ControllerDecl(name=" + x.name() + ", inputs=" + x.inputs() + ")";
        if (n instanceof Ast.VarDecl x) return "VarDecl(name=" + x.name() + ", type=" + type(x.type()) + ")";
        if (n instanceof Ast.TypeName x) return "TypeRef(name=" + x.name() + ")";
        if (n instanceof Ast.Parameter x) return "Parameter(name=" + x.name() + ")";
        if (n instanceof Ast.HeadEntry x) return "HeadEntry(key=" + x.key() + ", value=" + x.value() + ")";
        if (n instanceof Ast.HtmlElement x)
            return "HtmlElement(name=" + x.name() + ", selfClosing=" + x.selfClosing() + ")";
        if (n instanceof Ast.HtmlText x) return "HtmlText(text=" + x.text() + ")";
        if (n instanceof Ast.Interpolation) return "Interpolation";
        if (n instanceof Ast.HtmlAttribute x) return "HtmlAttribute(name=" + x.name() + ", value=" + x.value() + ")";
        if (n instanceof Ast.Route x) return "Route(target=" + x.target() + ")";
        if (n instanceof Ast.IfStmt) return "IfStmt";
        if (n instanceof Ast.Assignment x) return "Assignment(name=" + x.name() + ")";
        if (n instanceof Ast.ReturnStmt) return "ReturnStmt";
        if (n instanceof Ast.GoStmt x) return "GoStmt(target=" + x.target() + ")";
        if (n instanceof Ast.CallStmt) return "CallStmt";
        if (n instanceof Ast.BinaryExpr x) return "BinaryExpr(operator=" + x.operator() + ")";
        if (n instanceof Ast.UnaryExpr x) return "UnaryExpr(operator=" + x.operator() + ")";
        if (n instanceof Ast.Literal x) return "Literal(kind=" + x.literalKind() + ", value=" + x.value() + ")";
        if (n instanceof Ast.Identifier x) return "Identifier(name=" + x.name() + ")";
        if (n instanceof Ast.CallExpr) return "CallExpr";
        if (n instanceof Ast.MemberExpr x) return "MemberExpr(member=" + x.member() + ")";
        throw new IllegalStateException("Unhandled AST node: " + n.getClass());
    }

    private String type(Ast.TypeRef t) {
        return t instanceof Ast.TypeName x ? x.name() : "?";
    }
}
