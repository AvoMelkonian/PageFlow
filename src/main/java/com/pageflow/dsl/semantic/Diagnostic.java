package com.pageflow.dsl.semantic;

/** A single semantic-analysis diagnostic. */
public record Diagnostic(String code, Severity severity, String message, int line, int column,
                         String passName) {
    /** Diagnostic severity. */
    public enum Severity { ERROR, WARNING }

    /** Creates an error diagnostic. */
    public static Diagnostic error(String code, String message, int line, int column, String passName) {
        return new Diagnostic(code, Severity.ERROR, message, line, column, passName);
    }
}
