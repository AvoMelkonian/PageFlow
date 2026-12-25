package com.pageflow.dsl.semantic;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Collects diagnostics for one analysis run without aborting at the first error. */
public final class DiagnosticCollector {
    private final List<Diagnostic> diagnostics = new ArrayList<>();

    /** Adds a diagnostic to this run. */
    public void add(Diagnostic diagnostic) {
        diagnostics.add(diagnostic);
    }

    /** Adds an error diagnostic to this run. */
    public void error(String code, String message, int line, int column, String passName) {
        add(Diagnostic.error(code, message, line, column, passName));
    }

    /** Returns diagnostics in source order. */
    public List<Diagnostic> diagnostics() {
        return diagnostics.stream()
                .sorted(Comparator.comparingInt(Diagnostic::line).thenComparingInt(Diagnostic::column))
                .toList();
    }

    /** Returns the number of collected diagnostics. */
    public int size() {
        return diagnostics.size();
    }
}
