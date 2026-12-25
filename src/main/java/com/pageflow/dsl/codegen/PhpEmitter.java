package com.pageflow.dsl.codegen;

import com.pageflow.dsl.ast.Ast;
import com.pageflow.dsl.semantic.AnalysisContext;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Generates shared PHP runtime code and one PHP controller per declaration. */
public final class PhpEmitter {
    private final ExpressionEmitter expressions;

    /** Creates an emitter using the completed semantic context. */
    public PhpEmitter(AnalysisContext context) { expressions = new ExpressionEmitter(context); }

    /** Emits a standalone controller PHP file. */
    public String emit(Ast.ControllerDecl controller, List<String> roles) {
        StringBuilder out = new StringBuilder("<?php\nrequire_once __DIR__ . '/../runtime.php';\n");
        for (String input : controller.inputs())
            out.append(ExpressionEmitter.variable(input)).append(" = $_REQUEST[").append(quote(input)).append("] ?? null;\n");
        if (controller.inputs().contains("username") && !roles.isEmpty()) {
            String roleList = roles.stream().map(this::quote).collect(java.util.stream.Collectors.joining(", "));
            out.append("if (in_array(").append(ExpressionEmitter.variable("username")).append(", [")
                    .append(roleList).append("], true)) $_SESSION['role'] = ")
                    .append(ExpressionEmitter.variable("username")).append(";\n")
                    .append("if (!in_array(").append(ExpressionEmitter.variable("username")).append(", [")
                    .append(roleList).append("], true)) unset($_SESSION['role']);\n");
        }
        for (Ast.Route route : controller.routes()) {
            out.append("if (").append(expressions.emit(route.condition())).append(") {\n");
            route(out, route);
            out.append("}\n");
        }
        route(out, controller.fallback());
        out.append("?>\n");
        return out.toString();
    }

    /** Emits runtime helpers and compiled DSL function declarations. */
    public String emitRuntime(List<Ast.FuncDecl> functions) {
        StringBuilder out = new StringBuilder("<?php\nif (session_status() !== PHP_SESSION_ACTIVE) session_start();\n\nfunction pageflow_runtime_escape($value): string {\n    return htmlspecialchars((string) $value, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');\n}\n\n")
                .append("function pageflow_runtime_require_role(string $requiredRole, string $signInUrl): void {\n")
                .append("    if (session_status() !== PHP_SESSION_ACTIVE) session_start();\n")
                .append("    if (!isset($_SESSION['role'])) { header('Location: ' . $signInUrl); exit; }\n")
                .append("    if ($_SESSION['role'] !== $requiredRole) { http_response_code(403); echo 'Forbidden'; exit; }\n")
                .append("}\n\nfunction pageflow_runtime_render_page(string $page): void {\n")
                .append("    $path = __DIR__ . '/views/' . basename($page) . '.php';\n")
                .append("    if (!is_file($path)) { http_response_code(404); exit('Page not found'); }\n")
                .append("    require $path;\n    exit;\n}\n\n");
        for (Ast.FuncDecl function : functions) {
            out.append("function ").append(ExpressionEmitter.function(function.name())).append('(');
            out.append(function.parameters().stream().map(p -> ExpressionEmitter.variable(p.name())).collect(java.util.stream.Collectors.joining(", ")));
            out.append(") {\n");
            for (Ast.Statement statement : function.statements()) statement(out, statement, 1);
            out.append("    return ").append(expressions.emit(function.result().value())).append(";\n}\n\n");
        }
        return out.append("?>\n").toString();
    }

    /** Writes all controller files and runtime.php. */
    public void emitAll(List<Ast.ControllerDecl> controllers, List<Ast.FuncDecl> functions, List<String> roles, Path output) throws IOException {
        Path directory = output.resolve("controllers");
        Files.createDirectories(directory);
        Files.writeString(output.resolve("runtime.php"), emitRuntime(functions));
        for (Ast.ControllerDecl controller : controllers)
            Files.writeString(directory.resolve(controller.name() + ".php"), emit(controller, roles));
    }

    private void route(StringBuilder out, Ast.Route route) {
        if (route.data() != null) out.append("$_SESSION['page_data'] = ").append(expressions.emit(route.data())).append(";\n");
        out.append("pageflow_runtime_render_page(").append(quote(route.target())).append(");\n");
    }

    private void statement(StringBuilder out, Ast.Statement statement, int depth) {
        String indent = "    ".repeat(depth);
        if (statement instanceof Ast.VarDecl variable) out.append(indent).append(ExpressionEmitter.variable(variable.name())).append(" = ")
                .append(variable.initializer() == null ? "null" : expressions.emit(variable.initializer())).append(";\n");
        else if (statement instanceof Ast.Assignment assignment) out.append(indent).append(ExpressionEmitter.variable(assignment.name())).append(" = ").append(expressions.emit(assignment.value())).append(";\n");
        else if (statement instanceof Ast.ReturnStmt result) out.append(indent).append("return ").append(expressions.emit(result.value())).append(";\n");
        else if (statement instanceof Ast.CallStmt call) out.append(indent).append(expressions.emit(call.call())).append(";\n");
        else if (statement instanceof Ast.GoStmt go) route(out, new Ast.Route(null, go.target(), go.data(), go.line(), go.column()));
        else if (statement instanceof Ast.IfStmt conditional) {
            out.append(indent).append("if (").append(expressions.emit(conditional.condition())).append(") {\n");
            for (Ast.Statement nested : conditional.thenStatements()) statement(out, nested, depth + 1);
            out.append(indent).append('}');
            if (!conditional.elseStatements().isEmpty()) {
                out.append(" else {\n");
                for (Ast.Statement nested : conditional.elseStatements()) statement(out, nested, depth + 1);
                out.append(indent).append('}');
            }
            out.append('\n');
        }
    }

    private String quote(String value) { return "'" + value.replace("\\", "\\\\").replace("'", "\\'") + "'"; }
}
