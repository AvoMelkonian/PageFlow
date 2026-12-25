package com.pageflow.dsl.symtab;

import com.pageflow.dsl.ast.Ast;

import java.util.*;

/**
 * Records declarations only; expressions are deliberately not resolved here.
 */
public final class SymbolTableBuilder {
    public SymbolTable build(Ast.Program p) {
        SymbolTable t = new SymbolTable();
        if (p == null) return t;
        for (Ast.Declaration d : p.declarations()) top(d, t);
        return t;
    }

    private void top(Ast.Declaration d, SymbolTable t) {
        if (d instanceof Ast.RoleDecl x) t.define(Symbol.simple(x.name(), Symbol.Kind.ROLE, null, x.line()));
        else if (d instanceof Ast.PageDecl x) {
            t.define(Symbol.simple(x.name(), Symbol.Kind.PAGE, null, x.line()));
            t.enterScope(ScopeKind.PAGE);
            try {
                for (Ast.VarDecl v : x.variables()) variable(v, t);
            } finally {
                t.exitScope();
            }
        } else if (d instanceof Ast.ControllerDecl x) {
            t.define(Symbol.simple(x.name(), Symbol.Kind.CONTROLLER, null, x.line()));
            t.enterScope(ScopeKind.CONTROLLER);
            try {
                for (String n : x.inputs()) t.define(Symbol.simple(n, Symbol.Kind.PARAMETER, null, x.line()));
            } finally {
                t.exitScope();
            }
        } else if (d instanceof Ast.FuncDecl x) {
            List<String> pts = x.parameters().stream().map(v -> type(v.type())).toList();
            t.define(new Symbol(x.name(), Symbol.Kind.FUNCTION, null, x.line(), pts, type(x.returnType())));
            t.enterScope(ScopeKind.FUNCTION);
            try {
                for (Ast.Parameter a : x.parameters())
                    t.define(Symbol.simple(a.name(), Symbol.Kind.PARAMETER, type(a.type()), a.line()));
                for (Ast.Statement s : x.statements()) locals(s, t);
            } finally {
                t.exitScope();
            }
        } else if (d instanceof Ast.VarDecl x) variable(x, t);
    }

    private void locals(Ast.Statement s, SymbolTable t) {
        if (s instanceof Ast.VarDecl v) variable(v, t);
        else if (s instanceof Ast.IfStmt i) {
            for (Ast.Statement c : i.thenStatements()) locals(c, t);
            for (Ast.Statement c : i.elseStatements()) locals(c, t);
        }
    }

    private void variable(Ast.VarDecl v, SymbolTable t) {
        t.define(Symbol.simple(v.name(), Symbol.Kind.VARIABLE, type(v.type()), v.line()));
    }

    private String type(Ast.TypeRef r) {
        return r instanceof Ast.TypeName n ? n.name() : null;
    }
}
