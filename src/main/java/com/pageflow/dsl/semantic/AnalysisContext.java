package com.pageflow.dsl.semantic;

import com.pageflow.dsl.ast.Ast;
import com.pageflow.dsl.symtab.Symbol;
import com.pageflow.dsl.symtab.SymbolTable;

import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** State shared by all passes in one semantic-analysis run. */
public final class AnalysisContext {
    private final SymbolTable symbols = new SymbolTable();
    private final DiagnosticCollector diagnostics = new DiagnosticCollector();
    private final Map<Ast.Expression, SemanticType> expressionTypes = new IdentityHashMap<>();
    private final Map<String, Symbol> globals = new LinkedHashMap<>();
    private final Map<Ast.Declaration, Map<String, Symbol>> locals = new IdentityHashMap<>();

    /** Returns the symbol table populated by DeclarationPass. */
    public SymbolTable symbols() { return symbols; }

    /** Returns this run's diagnostic collector. */
    public DiagnosticCollector diagnostics() { return diagnostics; }

    /** Records an expression's inferred type. */
    public void typeOf(Ast.Expression expression, SemanticType type) { expressionTypes.put(expression, type); }

    /** Returns an expression's inferred type, or UNKNOWN if not visited. */
    public SemanticType typeOf(Ast.Expression expression) {
        return expressionTypes.getOrDefault(expression, SemanticType.UNKNOWN);
    }

    void global(Symbol symbol) { globals.putIfAbsent(symbol.name(), symbol); }
    void local(Ast.Declaration owner, Symbol symbol) {
        locals.computeIfAbsent(owner, ignored -> new LinkedHashMap<>()).putIfAbsent(symbol.name(), symbol);
    }

    /** Resolves a name in a declaration's local scope and then in the global scope. */
    public Optional<Symbol> resolve(Ast.Declaration owner, String name) {
        Map<String, Symbol> scope = locals.get(owner);
        if (scope != null && scope.containsKey(name)) return Optional.of(scope.get(name));
        return Optional.ofNullable(globals.get(name));
    }

    /** Resolves a top-level name. */
    public Optional<Symbol> resolveGlobal(String name) { return Optional.ofNullable(globals.get(name)); }
}
