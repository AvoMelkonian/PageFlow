package com.pageflow.dsl.codegen;

import com.pageflow.dsl.ast.Ast;
import com.pageflow.dsl.semantic.AnalysisContext;
import com.pageflow.dsl.semantic.SemanticType;

/** Converts typed DSL expressions into PHP expression source. */
public final class ExpressionEmitter {
    private final AnalysisContext context;

    /** Creates an emitter that uses semantic types recorded for this program. */
    public ExpressionEmitter(AnalysisContext context) { this.context = context; }

    /** Emits one expression as a PHP expression. */
    public String emit(Ast.Expression expression) {
        if (expression instanceof Ast.Literal literal) return literal(literal);
        if (expression instanceof Ast.Identifier identifier) return variable(identifier.name());
        if (expression instanceof Ast.UnaryExpr unary) return "(" + unary.operator() + emit(unary.operand()) + ")";
        if (expression instanceof Ast.BinaryExpr binary) {
            String operator = binary.operator();
            if (operator.equals("+") && context.typeOf(binary) == SemanticType.STRING) operator = ".";
            return "(" + emit(binary.left()) + " " + operator + " " + emit(binary.right()) + ")";
        }
        if (expression instanceof Ast.CallExpr call) {
            String callee = call.callee() instanceof Ast.Identifier id ? function(id.name()) : emit(call.callee());
            return callee + "(" + call.arguments().stream().map(this::emit).collect(java.util.stream.Collectors.joining(", ")) + ")";
        }
        if (expression instanceof Ast.MemberExpr member) return emit(member.target()) + "->" + mangle(member.member());
        throw new IllegalArgumentException("Unsupported expression: " + expression);
    }

    /** Returns the generated PHP variable spelling for a DSL identifier. */
    public static String variable(String name) { return "$" + mangle(name); }

    /** Returns the generated PHP function spelling for a DSL function name. */
    public static String function(String name) { return mangle(name); }

    /**
     * Prefixes all source identifiers with pf_. This uniform mangling keeps names
     * away from PHP keywords and built-in superglobals while matching references.
     */
    public static String mangle(String name) { return "pf_" + name.replaceAll("[^A-Za-z0-9_]", "_"); }

    private String literal(Ast.Literal literal) {
        if (literal.value() instanceof String value) return "'" + phpString(decodeDslString(value)) + "'";
        if (literal.value() instanceof Boolean value) return value ? "true" : "false";
        return String.valueOf(literal.value());
    }

    private String decodeDslString(String value) {
        StringBuilder decoded = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char current = value.charAt(i);
            if (current == '\\' && i + 1 < value.length() && (value.charAt(i + 1) == '\\' || value.charAt(i + 1) == '"'))
                current = value.charAt(++i);
            decoded.append(current);
        }
        return decoded.toString();
    }

    private String phpString(String value) {
        return value.replace("\\", "\\\\").replace("'", "\\'").replace("\n", "\\n").replace("\r", "\\r");
    }
}
