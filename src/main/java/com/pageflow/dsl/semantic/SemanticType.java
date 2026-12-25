package com.pageflow.dsl.semantic;

/** Types understood by the semantic phase. */
public enum SemanticType {
    INT, STRING, BOOL, VOID, ERROR, UNKNOWN;

    /** Converts a DSL type spelling to a semantic type. */
    public static SemanticType fromName(String name) {
        return switch (name == null ? "" : name) {
            case "int" -> INT;
            case "string" -> STRING;
            case "bool" -> BOOL;
            case "void" -> VOID;
            default -> UNKNOWN;
        };
    }
}
