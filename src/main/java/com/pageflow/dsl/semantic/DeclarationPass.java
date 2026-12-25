package com.pageflow.dsl.semantic;

import com.pageflow.dsl.ast.Ast;
import com.pageflow.dsl.symtab.ScopeKind;
import com.pageflow.dsl.symtab.Symbol;

import java.util.List;

/** Registers every declaration before any expression is analyzed. */
public final class DeclarationPass {
    /** Runs declaration collection and duplicate checking. */
    public void run(Ast.Program program, AnalysisContext context) {
        if (program == null) return;
        for (Ast.Declaration declaration : program.declarations()) registerGlobal(declaration, context);
        for (Ast.Declaration declaration : program.declarations()) registerLocal(declaration, context);
    }

    private void registerGlobal(Ast.Declaration d, AnalysisContext c) {
        Symbol symbol;
        if (d instanceof Ast.RoleDecl x) symbol = Symbol.simple(x.name(), Symbol.Kind.ROLE, null, x.line());
        else if (d instanceof Ast.PageDecl x) symbol = Symbol.simple(x.name(), Symbol.Kind.PAGE, null, x.line());
        else if (d instanceof Ast.ControllerDecl x) symbol = Symbol.simple(x.name(), Symbol.Kind.CONTROLLER, null, x.line());
        else if (d instanceof Ast.FuncDecl x) symbol = new Symbol(x.name(), Symbol.Kind.FUNCTION, null, x.line(),
                x.parameters().stream().map(p -> typeName(p.type())).toList(), typeName(x.returnType()));
        else if (d instanceof Ast.VarDecl x) symbol = Symbol.simple(x.name(), Symbol.Kind.VARIABLE, typeName(x.type()), x.line());
        else return;
        try {
            c.symbols().define(symbol);
            c.global(symbol);
        } catch (IllegalArgumentException ex) {
            error(c, d, "duplicate declaration '" + symbol.name() + "'");
        }
    }

    private void registerLocal(Ast.Declaration d, AnalysisContext c) {
        if (d instanceof Ast.PageDecl page) {
            withScope(c, ScopeKind.PAGE, () -> {
                for (Ast.VarDecl v : page.variables()) defineLocal(d, v.name(), Symbol.Kind.VARIABLE,
                        typeName(v.type()), v.line(), c);
            });
        } else if (d instanceof Ast.ControllerDecl controller) {
            withScope(c, ScopeKind.CONTROLLER, () -> {
                for (String name : controller.inputs()) defineLocal(d, name, Symbol.Kind.PARAMETER, null,
                        controller.line(), c);
            });
        } else if (d instanceof Ast.FuncDecl function) {
            withScope(c, ScopeKind.FUNCTION, () -> {
                for (Ast.Parameter p : function.parameters()) defineLocal(d, p.name(), Symbol.Kind.PARAMETER,
                        typeName(p.type()), p.line(), c);
                for (Ast.Statement s : function.statements()) registerStatement(d, s, c);
            });
        }
    }

    private void registerStatement(Ast.Declaration owner, Ast.Statement statement, AnalysisContext c) {
        if (statement instanceof Ast.VarDecl v)
            defineLocal(owner, v.name(), Symbol.Kind.VARIABLE, typeName(v.type()), v.line(), c);
        else if (statement instanceof Ast.IfStmt i) {
            for (Ast.Statement s : i.thenStatements()) registerStatement(owner, s, c);
            for (Ast.Statement s : i.elseStatements()) registerStatement(owner, s, c);
        }
    }

    private void defineLocal(Ast.Declaration owner, String name, Symbol.Kind kind, String type, int line,
                             AnalysisContext c) {
        Symbol symbol = Symbol.simple(name, kind, type, line);
        try {
            c.symbols().define(symbol);
            c.local(owner, symbol);
        } catch (IllegalArgumentException ex) {
            error(c, line, 0, "duplicate declaration '" + name + "'");
        }
    }

    private void withScope(AnalysisContext c, ScopeKind kind, Runnable body) {
        c.symbols().enterScope(kind);
        try { body.run(); } finally { c.symbols().exitScope(); }
    }

    private static String typeName(Ast.TypeRef type) {
        return type instanceof Ast.TypeName n ? n.name() : null;
    }

    private static void error(AnalysisContext c, Ast.Node n, String message) {
        c.diagnostics().error("SEM-II", message, n.line(), n.column(), "DeclarationPass");
    }

    private static void error(AnalysisContext c, int line, int column, String message) {
        c.diagnostics().error("SEM-II", message, line, column, "DeclarationPass");
    }
}
