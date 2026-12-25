package com.pageflow.dsl.ast;

import com.pageflow.dsl.grammar.DslParser;
import com.pageflow.dsl.grammar.DslParserBaseVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;

import java.util.*;

/**
 * Converts ANTLR contexts into syntax-only AST nodes and collects recovery issues.
 */
public final class AstBuilder extends DslParserBaseVisitor<Ast.Node> {
    private final List<String> problems = new ArrayList<>();

    public List<String> problems() {
        return List.copyOf(problems);
    }

    public Ast.Program build(ParseTree tree) {
        problems.clear();
        Ast.Node n = tree == null ? null : visit(tree);
        if (n instanceof Ast.Program p) return p;
        problems.add("Parse tree did not produce a program node");
        return new Ast.Program(List.of(), 1, 0);
    }

    private int line(ParserRuleContext c) {
        return c != null && c.getStart() != null ? c.getStart().getLine() : 1;
    }

    private int col(ParserRuleContext c) {
        return c != null && c.getStart() != null ? c.getStart().getCharPositionInLine() : 0;
    }

    private String text(Token t) {
        return t == null ? null : t.getText();
    }

    private <T extends Ast.Node> T required(T n, ParserRuleContext c, String what) {
        if (n == null) problems.add("Missing " + what + " near " + line(c) + ":" + col(c));
        return n;
    }

    private List<Ast.Statement> statements(List<DslParser.StatementContext> cs) {
        List<Ast.Statement> out = new ArrayList<>();
        for (var c : cs)
            if (c != null && visit(c) instanceof Ast.Statement s) out.add(s);
            else if (c != null) problems.add("Skipped incomplete statement near " + line(c) + ":" + col(c));
        return out;
    }

    @Override
    public Ast.Node visitProgram(DslParser.ProgramContext c) {
        List<Ast.Declaration> ds = new ArrayList<>();
        if (c != null) for (var d : c.topLevelDecl()) if (d != null && visit(d) instanceof Ast.Declaration x) ds.add(x);
        return new Ast.Program(ds, line(c), col(c));
    }

    @Override
    public Ast.Node visitTopLevelDecl(DslParser.TopLevelDeclContext c) {
        if (c == null) return null;
        if (c.roleDecl() != null) return visit(c.roleDecl());
        if (c.funcDecl() != null) return visit(c.funcDecl());
        if (c.pageDecl() != null) return visit(c.pageDecl());
        if (c.controllerDecl() != null) return visit(c.controllerDecl());
        return null;
    }

    @Override
    public Ast.Node visitRoleDecl(DslParser.RoleDeclContext c) {
        return c == null || c.NAME() == null ? null : new Ast.RoleDecl(c.NAME().getText(), line(c), col(c));
    }

    @Override
    public Ast.Node visitFuncDecl(DslParser.FuncDeclContext c) {
        if (c == null) return null;
        List<Ast.Parameter> ps = new ArrayList<>();
        if (c.params() != null) for (var p : c.params().param()) if (visit(p) instanceof Ast.Parameter x) ps.add(x);
        Ast.TypeRef type = (Ast.TypeRef) visit(c.type());
        List<Ast.Statement> ss = statements(c.statement());
        Ast.ReturnStmt ret = c.returnStmt() != null ? (Ast.ReturnStmt) visit(c.returnStmt()) : null;
        if (type == null || ret == null || c.NAME() == null) {
            problems.add("Skipped incomplete function near " + line(c) + ":" + col(c));
            return null;
        }
        return new Ast.FuncDecl(c.NAME().getText(), ps, type, ss, ret, line(c), col(c));
    }

    @Override
    public Ast.Node visitParams(DslParser.ParamsContext c) {
        return null;
    }

    @Override
    public Ast.Node visitParam(DslParser.ParamContext c) {
        if (c == null || c.NAME() == null) return null;
        Ast.TypeRef t = (Ast.TypeRef) visit(c.type());
        return t == null ? null : new Ast.Parameter(c.NAME().getText(), t, line(c), col(c));
    }

    @Override
    public Ast.Node visitType(DslParser.TypeContext c) {
        return c == null || c.getStart() == null ? null : new Ast.TypeName(c.getText(), line(c), col(c));
    }

    @Override
    public Ast.Node visitPageDecl(DslParser.PageDeclContext c) {
        if (c == null || c.NAME() == null || c.bodyBlock() == null) return null;
        List<Ast.VarDecl> vs = new ArrayList<>();
        for (var v : c.varDecl()) if (visit(v) instanceof Ast.VarDecl x) vs.add(x);
        List<Ast.HeadEntry> hs = new ArrayList<>();
        if (c.headBlock() != null)
            for (var h : c.headBlock().headEntry()) if (visit(h) instanceof Ast.HeadEntry x) hs.add(x);
        List<Ast.HtmlNode> body = new ArrayList<>();
        for (var h : c.bodyBlock().htmlNode()) if (visit(h) instanceof Ast.HtmlNode x) body.add(x);
        String role = c.requiresClause() != null && c.requiresClause().NAME() != null ? c.requiresClause().NAME().getText() : null;
        return new Ast.PageDecl(c.NAME().getText(), vs, hs, body, role, line(c), col(c));
    }

    @Override
    public Ast.Node visitRequiresClause(DslParser.RequiresClauseContext c) {
        return null;
    }

    @Override
    public Ast.Node visitVarDecl(DslParser.VarDeclContext c) {
        if (c == null || c.NAME() == null) return null;
        Ast.TypeRef t = (Ast.TypeRef) visit(c.type());
        Ast.Expression e = c.expr() != null ? (Ast.Expression) visit(c.expr()) : null;
        if (t == null) return null;
        return new Ast.VarDecl(c.NAME().getText(), t, e, line(c), col(c));
    }

    @Override
    public Ast.Node visitHeadBlock(DslParser.HeadBlockContext c) {
        return null;
    }

    @Override
    public Ast.Node visitHeadEntry(DslParser.HeadEntryContext c) {
        return c == null || c.NAME() == null || c.STRING() == null ? null : new Ast.HeadEntry(c.NAME().getText(), unquote(c.STRING().getText()), line(c), col(c));
    }

    @Override
    public Ast.Node visitBodyBlock(DslParser.BodyBlockContext c) {
        return null;
    }

    @Override
    public Ast.Node visitHtmlNode(DslParser.HtmlNodeContext c) {
        if (c == null) return null;
        if (c.htmlElement() != null) return visit(c.htmlElement());
        if (c.HTML_TEXT() != null) return new Ast.HtmlText(c.HTML_TEXT().getText(), line(c), col(c));
        if (c.expr() != null) {
            Ast.Expression e = (Ast.Expression) visit(c.expr());
            return e == null ? null : new Ast.Interpolation(e, line(c), col(c));
        }
        return null;
    }

    @Override
    public Ast.Node visitHtmlElement(DslParser.HtmlElementContext c) {
        if (c == null || c.HTML_NAME().isEmpty()) return null;
        String name = c.HTML_NAME(0).getText();
        List<Ast.HtmlAttribute> as = new ArrayList<>();
        for (var a : c.htmlAttribute()) if (visit(a) instanceof Ast.HtmlAttribute x) as.add(x);
        List<Ast.HtmlNode> ch = new ArrayList<>();
        for (var h : c.htmlNode()) if (visit(h) instanceof Ast.HtmlNode x) ch.add(x);
        return new Ast.HtmlElement(name, as, ch, c.HTML_SLASH() != null, line(c), col(c));
    }

    @Override
    public Ast.Node visitHtmlAttribute(DslParser.HtmlAttributeContext c) {
        return c == null || c.HTML_NAME() == null ? null : new Ast.HtmlAttribute(c.HTML_NAME().getText(), c.STRING() == null ? null : unquote(c.STRING().getText()), line(c), col(c));
    }

    @Override
    public Ast.Node visitControllerDecl(DslParser.ControllerDeclContext c) {
        if (c == null || c.NAME() == null || c.defaultClause() == null) return null;
        List<String> ins = new ArrayList<>();
        for (var n : c.NAME()) ins.add(n.getText());
        if (ins.size() > 0) ins.remove(0);
        List<Ast.Route> rs = new ArrayList<>();
        for (var r : c.ifClause()) if (visit(r) instanceof Ast.Route x) rs.add(x);
        Ast.Route fb = (Ast.Route) visit(c.defaultClause());
        return fb == null ? null : new Ast.ControllerDecl(c.NAME(0).getText(), ins, rs, fb, line(c), col(c));
    }

    @Override
    public Ast.Node visitIfClause(DslParser.IfClauseContext c) {
        if (c == null || c.expr() == null || c.NAME() == null) return null;
        Ast.Expression e = (Ast.Expression) visit(c.expr());
        Ast.Expression data = c.withClause() != null ? (Ast.Expression) visit(c.withClause()) : null;
        return e == null ? null : new Ast.Route(e, c.NAME().getText(), data, line(c), col(c));
    }

    @Override
    public Ast.Node visitDefaultClause(DslParser.DefaultClauseContext c) {
        if (c == null || c.NAME() == null) return null;
        Ast.Expression data = c.withClause() != null ? (Ast.Expression) visit(c.withClause()) : null;
        return new Ast.Route(null, c.NAME().getText(), data, line(c), col(c));
    }

    @Override
    public Ast.Node visitWithClause(DslParser.WithClauseContext c) {
        return c == null || c.expr() == null ? null : visit(c.expr());
    }

    @Override
    public Ast.Node visitStatement(DslParser.StatementContext c) {
        if (c == null) return null;
        if (c.varDecl() != null) return visit(c.varDecl());
        if (c.assignmentStmt() != null) return visit(c.assignmentStmt());
        if (c.ifStmt() != null) return visit(c.ifStmt());
        if (c.returnStmt() != null) return visit(c.returnStmt());
        if (c.goStmt() != null) return visit(c.goStmt());
        if (c.callStmt() != null) return visit(c.callStmt());
        return null;
    }

    @Override
    public Ast.Node visitAssignmentStmt(DslParser.AssignmentStmtContext c) {
        return c == null || c.NAME() == null || c.expr() == null ? null : new Ast.Assignment(c.NAME().getText(), (Ast.Expression) visit(c.expr()), line(c), col(c));
    }

    @Override
    public Ast.Node visitIfStmt(DslParser.IfStmtContext c) {
        if (c == null || c.expr() == null) return null;
        List<Ast.Statement> a = new ArrayList<>(), b = new ArrayList<>();
        for (var s : c.statement())
            if (s != null && c.OTHERWISE() != null && s.getStart().getTokenIndex() > c.OTHERWISE().getSymbol().getTokenIndex()) {
                if (visit(s) instanceof Ast.Statement x) b.add(x);
            } else if (s != null && visit(s) instanceof Ast.Statement x) a.add(x);
        return new Ast.IfStmt((Ast.Expression) visit(c.expr()), a, b, line(c), col(c));
    }

    @Override
    public Ast.Node visitReturnStmt(DslParser.ReturnStmtContext c) {
        return c == null || c.expr() == null ? null : new Ast.ReturnStmt((Ast.Expression) visit(c.expr()), line(c), col(c));
    }

    @Override
    public Ast.Node visitGoStmt(DslParser.GoStmtContext c) {
        if (c == null || c.NAME() == null) return null;
        return new Ast.GoStmt(c.NAME().getText(), c.withClause() != null ? (Ast.Expression) visit(c.withClause()) : null, line(c), col(c));
    }

    @Override
    public Ast.Node visitCallStmt(DslParser.CallStmtContext c) {
        return c == null || c.callExpr() == null ? null : new Ast.CallStmt((Ast.CallExpr) visit(c.callExpr()), line(c), col(c));
    }

    @Override
    public Ast.Node visitExpr(DslParser.ExprContext c) {
        return c == null || c.logicalOrExpr() == null ? null : visit(c.logicalOrExpr());
    }

    private Ast.Expression fold(ParserRuleContext c, List<? extends ParserRuleContext> operands) {
        if (operands == null || operands.isEmpty()) return null;
        Ast.Expression e = (Ast.Expression) visit(operands.get(0));
        for (int i = 1; i < operands.size(); i++) {
            Ast.Expression r = (Ast.Expression) visit(operands.get(i));
            String op = c.getChild(2 * i - 1) == null ? "?" : c.getChild(2 * i - 1).getText();
            if (e == null || r == null) return null;
            e = new Ast.BinaryExpr(e, op, r, line(operands.get(i)), col(operands.get(i)));
        }
        return e;
    }

    @Override
    public Ast.Node visitLogicalOrExpr(DslParser.LogicalOrExprContext c) {
        return c == null ? null : fold(c, c.logicalAndExpr());
    }

    @Override
    public Ast.Node visitLogicalAndExpr(DslParser.LogicalAndExprContext c) {
        return c == null ? null : fold(c, c.equalityExpr());
    }

    @Override
    public Ast.Node visitEqualityExpr(DslParser.EqualityExprContext c) {
        return c == null ? null : fold(c, c.comparisonExpr());
    }

    @Override
    public Ast.Node visitComparisonExpr(DslParser.ComparisonExprContext c) {
        return c == null ? null : fold(c, c.additiveExpr());
    }

    @Override
    public Ast.Node visitAdditiveExpr(DslParser.AdditiveExprContext c) {
        return c == null ? null : fold(c, c.multiplicativeExpr());
    }

    @Override
    public Ast.Node visitMultiplicativeExpr(DslParser.MultiplicativeExprContext c) {
        return c == null ? null : fold(c, c.unaryExpr());
    }

    @Override
    public Ast.Node visitUnaryExpr(DslParser.UnaryExprContext c) {
        if (c == null) return null;
        if (c.unaryExpr() != null)
            return new Ast.UnaryExpr(c.getChild(0).getText(), (Ast.Expression) visit(c.unaryExpr()), line(c), col(c));
        return c.postfixExpr() == null ? null : visit(c.postfixExpr());
    }

    @Override
    public Ast.Node visitPostfixExpr(DslParser.PostfixExprContext c) {
        if (c == null || c.primaryExpr() == null) return null;
        Ast.Expression e = (Ast.Expression) visit(c.primaryExpr());
        int i = 1, argIndex = 0;
        while (i < c.getChildCount() && e != null) {
            if (c.getChild(i).getText().equals(".")) {
                String n = i + 1 < c.getChildCount() ? c.getChild(i + 1).getText() : null;
                if (n == null) return null;
                e = new Ast.MemberExpr(e, n, line(c), col(c));
                i += 2;
            } else if (c.getChild(i).getText().equals("(")) {
                List<Ast.Expression> as = new ArrayList<>();
                if (argIndex < c.args().size()) {
                    var args = c.args(argIndex++);
                    for (var x : args.expr()) {
                        Ast.Expression v = (Ast.Expression) visit(x);
                        if (v != null) as.add(v);
                    }
                }
                e = new Ast.CallExpr(e, as, line(c), col(c));
                while (i < c.getChildCount() && !c.getChild(i).getText().equals(")")) i++;
                i++;
            } else i++;
        }
        return e;
    }

    @Override
    public Ast.Node visitPrimaryExpr(DslParser.PrimaryExprContext c) {
        if (c == null) return null;
        if (c.INT() != null) return new Ast.Literal(Integer.valueOf(c.INT().getText()), "int", line(c), col(c));
        if (c.STRING() != null) return new Ast.Literal(unquote(c.STRING().getText()), "string", line(c), col(c));
        if (c.TRUE() != null) return new Ast.Literal(true, "bool", line(c), col(c));
        if (c.FALSE() != null) return new Ast.Literal(false, "bool", line(c), col(c));
        if (c.NAME() != null) return new Ast.Identifier(c.NAME().getText(), line(c), col(c));
        return c.expr() == null ? null : visit(c.expr());
    }

    @Override
    public Ast.Node visitCallExpr(DslParser.CallExprContext c) {
        if (c == null || c.NAME() == null) return null;
        List<Ast.Expression> as = new ArrayList<>();
        if (c.args() != null) for (var x : c.args().expr()) {
            Ast.Expression e = (Ast.Expression) visit(x);
            if (e != null) as.add(e);
        }
        return new Ast.CallExpr(new Ast.Identifier(c.NAME().getText(), line(c), col(c)), as, line(c), col(c));
    }

    @Override
    public Ast.Node visitArgs(DslParser.ArgsContext c) {
        return null;
    }

    private String unquote(String s) {
        return s != null && s.length() >= 2 ? s.substring(1, s.length() - 1) : s;
    }
}
