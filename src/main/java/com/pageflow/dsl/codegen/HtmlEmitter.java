package com.pageflow.dsl.codegen;

import com.pageflow.dsl.ast.Ast;
import com.pageflow.dsl.semantic.AnalysisContext;

import java.util.List;

/** Generates one executable PHP view for each DSL page. */
public final class HtmlEmitter {
    private final ExpressionEmitter expressions;
    private final SessionGuardEmitter guards = new SessionGuardEmitter();

    /** Creates a view emitter using semantic expression types. */
    public HtmlEmitter(AnalysisContext context) { expressions = new ExpressionEmitter(context); }

    /** Emits the PHP source for one page. */
    public String emit(Ast.PageDecl page, String signInUrl) {
        StringBuilder out = new StringBuilder("<?php\nrequire_once __DIR__ . '/../runtime.php';\n");
        if (page.requiredRole() != null) out.append(guards.emit(page.requiredRole(), signInUrl));
        for (Ast.VarDecl variable : page.variables()) {
            out.append(ExpressionEmitter.variable(variable.name())).append(" = ")
                    .append(variable.initializer() == null ? "null" : expressions.emit(variable.initializer())).append(";\n");
        }
        out.append("?>\n<!doctype html>\n<html><head>");
        for (Ast.HeadEntry entry : page.head()) out.append("<").append(entry.key()).append(">")
                .append(escapeHtml(entry.value())).append("</").append(entry.key()).append(">");
        out.append("</head><body>");
        for (Ast.HtmlNode node : page.body()) html(node, out);
        out.append("</body></html>\n");
        return out.toString();
    }

    private void html(Ast.HtmlNode node, StringBuilder out) {
        if (node instanceof Ast.HtmlText text) out.append(text.text());
        else if (node instanceof Ast.Interpolation interpolation)
            out.append("<?= pageflow_runtime_escape(").append(expressions.emit(interpolation.expression())).append(") ?>");
        else if (node instanceof Ast.HtmlElement element) {
            out.append('<').append(element.name());
            for (Ast.HtmlAttribute attribute : element.attributes()) {
                out.append(' ').append(attribute.name());
                if (attribute.value() != null) out.append("=\"").append(escapeHtml(attribute.value())).append('"');
            }
            if (element.selfClosing()) out.append(" />");
            else {
                out.append('>');
                for (Ast.HtmlNode child : element.children()) html(child, out);
                out.append("</").append(element.name()).append('>');
            }
        }
    }

    /** Emits all page files under the views directory. */
    public void emitAll(List<Ast.PageDecl> pages, java.nio.file.Path directory, String signInUrl) throws java.io.IOException {
        java.nio.file.Files.createDirectories(directory);
        for (Ast.PageDecl page : pages) {
            java.nio.file.Files.writeString(directory.resolve(page.name() + ".php"), emit(page, signInUrl));
            java.nio.file.Path route = directory.getParent().resolve(page.name().toLowerCase(java.util.Locale.ROOT)).resolve("index.php");
            java.nio.file.Files.createDirectories(route.getParent());
            java.nio.file.Files.writeString(route, "<?php require __DIR__ . '/../views/" + page.name() + ".php'; ?>\n");
        }
    }

    private String escapeHtml(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#039;");
    }
}
