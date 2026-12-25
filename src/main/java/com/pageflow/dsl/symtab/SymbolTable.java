package com.pageflow.dsl.symtab;

import java.util.*;

public final class SymbolTable {
    private final Scope global = new Scope(ScopeKind.GLOBAL, null, "global");
    private final Deque<Scope> stack = new ArrayDeque<>();

    public SymbolTable() {
        stack.push(global);
    }

    public Scope enterScope(ScopeKind k) {
        if (k == ScopeKind.GLOBAL) throw new IllegalArgumentException("Cannot enter another global scope");
        Scope s = new Scope(k, stack.peek(), k.name().toLowerCase());
        stack.peek().addChild(s);
        stack.push(s);
        return s;
    }

    public void exitScope() {
        if (stack.size() == 1) throw new IllegalStateException("Cannot exit the global scope");
        stack.pop();
    }

    public void define(Symbol s) {
        Objects.requireNonNull(s);
        if (resolve(s.name()).isPresent())
            throw new IllegalArgumentException("Duplicate or shadowed name '" + s.name() + "' in " + stack.peek().kind() + " scope at line " + s.declarationLine());
        stack.peek().put(s);
    }

    public Optional<Symbol> resolve(String n) {
        for (Scope s = stack.peek(); s != null; s = s.parent()) if (s.local(n) != null) return Optional.of(s.local(n));
        return Optional.empty();
    }

    public Scope currentScope() {
        return stack.peek();
    }

    public Scope globalScope() {
        return global;
    }

    public String dump() {
        StringBuilder b = new StringBuilder();
        dump(global, b, 0);
        return b.toString();
    }

    private void dump(Scope s, StringBuilder b, int d) {
        b.append("  ".repeat(d)).append(s.kind()).append(" scope ( ").append(s.name()).append(" )\n");
        for (Symbol x : s.symbols().values())
            b.append("  ".repeat(d + 1)).append(x.kind()).append(' ').append(x.name()).append(x.declaredType() == null ? "" : " : " + x.declaredType()).append(" @line ").append(x.declarationLine()).append('\n');
        for (Scope c : s.children()) dump(c, b, d + 1);
    }
}
