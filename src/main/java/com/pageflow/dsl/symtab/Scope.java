package com.pageflow.dsl.symtab;

import java.util.*;

public final class Scope {
    private final ScopeKind kind;
    private final Scope parent;
    private final String name;
    private final Map<String, Symbol> symbols = new LinkedHashMap<>();
    private final List<Scope> children = new ArrayList<>();

    Scope(ScopeKind kind, Scope parent, String name) {
        this.kind = Objects.requireNonNull(kind);
        this.parent = parent;
        this.name = name;
    }

    public ScopeKind kind() {
        return kind;
    }

    public Scope parent() {
        return parent;
    }

    public String name() {
        return name;
    }

    public Map<String, Symbol> symbols() {
        return Collections.unmodifiableMap(symbols);
    }

    public List<Scope> children() {
        return Collections.unmodifiableList(children);
    }

    void addChild(Scope scope) {
        children.add(scope);
    }

    Symbol local(String name) {
        return symbols.get(name);
    }

    void put(Symbol symbol) {
        symbols.put(symbol.name(), symbol);
    }
}
