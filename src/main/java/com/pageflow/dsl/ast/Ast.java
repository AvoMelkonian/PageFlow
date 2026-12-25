package com.pageflow.dsl.ast;

import java.util.List;

/**
 * Immutable, source-located AST. Variants are nested to keep the public model compact.
 */
public final class Ast {
    private Ast() {
    }

    public sealed interface Node permits Program, Declaration, Statement, Expression, TypeRef,
            HtmlNode, Parameter, HeadEntry, HtmlAttribute, Route {
        int line();

        int column();
    }

    public sealed interface Declaration extends Node permits RoleDecl, FuncDecl, PageDecl, ControllerDecl, VarDecl {
    }

    public sealed interface Statement extends Node permits VarDecl, IfStmt, Assignment, ReturnStmt, GoStmt, CallStmt {
    }

    public sealed interface Expression extends Node permits BinaryExpr, UnaryExpr, Literal, Identifier, CallExpr, MemberExpr {
    }

    public sealed interface TypeRef extends Node permits TypeName {
    }

    public sealed interface HtmlNode extends Node permits HtmlElement, HtmlText, Interpolation {
    }

    public record Program(List<Declaration> declarations, int line, int column) implements Node {
        public Program {
            declarations = List.copyOf(declarations);
        }
    }

    public record RoleDecl(String name, int line, int column) implements Declaration {
    }

    public record FuncDecl(String name, List<Parameter> parameters, TypeRef returnType, List<Statement> statements,
                           ReturnStmt result, int line, int column) implements Declaration {
        public FuncDecl {
            parameters = List.copyOf(parameters);
            statements = List.copyOf(statements);
        }
    }

    public record PageDecl(String name, List<VarDecl> variables, List<HeadEntry> head, List<HtmlNode> body,
                           String requiredRole, int line, int column) implements Declaration {
        public PageDecl {
            variables = List.copyOf(variables);
            head = List.copyOf(head);
            body = List.copyOf(body);
        }
    }

    public record ControllerDecl(String name, List<String> inputs, List<Route> routes, Route fallback, int line,
                                 int column) implements Declaration {
        public ControllerDecl {
            inputs = List.copyOf(inputs);
            routes = List.copyOf(routes);
        }
    }

    public record VarDecl(String name, TypeRef type, Expression initializer, int line,
                          int column) implements Declaration, Statement {
    }

    public record TypeName(String name, int line, int column) implements TypeRef {
    }

    public record Parameter(String name, TypeRef type, int line, int column) implements Node {
    }

    public record HeadEntry(String key, String value, int line, int column) implements Node {
    }

    public record HtmlElement(String name, List<HtmlAttribute> attributes, List<HtmlNode> children, boolean selfClosing,
                              int line, int column) implements HtmlNode {
        public HtmlElement {
            attributes = List.copyOf(attributes);
            children = List.copyOf(children);
        }
    }

    public record HtmlText(String text, int line, int column) implements HtmlNode {
    }

    public record Interpolation(Expression expression, int line, int column) implements HtmlNode {
    }

    public record HtmlAttribute(String name, String value, int line, int column) implements Node {
    }

    /**
     * Controller route; condition is null for the fallback route.
     */
    public record Route(Expression condition, String target, Expression data, int line, int column) implements Node {
    }

    public record IfStmt(Expression condition, List<Statement> thenStatements, List<Statement> elseStatements, int line,
                         int column) implements Statement {
        public IfStmt {
            thenStatements = List.copyOf(thenStatements);
            elseStatements = List.copyOf(elseStatements);
        }
    }

    public record Assignment(String name, Expression value, int line, int column) implements Statement {
    }

    public record ReturnStmt(Expression value, int line, int column) implements Statement {
    }

    public record GoStmt(String target, Expression data, int line, int column) implements Statement {
    }

    public record CallStmt(CallExpr call, int line, int column) implements Statement {
    }

    public record BinaryExpr(Expression left, String operator, Expression right, int line,
                             int column) implements Expression {
    }

    public record UnaryExpr(String operator, Expression operand, int line, int column) implements Expression {
    }

    public record Literal(Object value, String literalKind, int line, int column) implements Expression {
    }

    public record Identifier(String name, int line, int column) implements Expression {
    }

    public record CallExpr(Expression callee, List<Expression> arguments, int line, int column) implements Expression {
        public CallExpr {
            arguments = List.copyOf(arguments);
        }
    }

    public record MemberExpr(Expression target, String member, int line, int column) implements Expression {
    }
}
