package com.pageflow.dsl.navigation;

import com.pageflow.dsl.ast.Ast;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Collects controller route and page hyperlink navigation edges. */
public final class NavigationPass {
    /** One directed navigation between graph nodes. */
    public record Edge(String from, String to, String label) { }
    /** Navigation results and warnings for hrefs that do not resolve to a page. */
    public record Result(List<Edge> edges, List<String> warnings, Set<String> nodes) {
        public Result { edges = List.copyOf(edges); warnings = List.copyOf(warnings); nodes = Set.copyOf(nodes); }
    }

    /** Analyzes page links and controller routes. Links resolve as /lowercase-page-name. */
    public Result run(Ast.Program program) {
        List<Edge> edges = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        Set<String> nodes = new LinkedHashSet<>();
        java.util.Map<String, String> pageNames = new java.util.LinkedHashMap<>();
        for (Ast.Declaration declaration : program.declarations()) {
            if (declaration instanceof Ast.PageDecl page) {
                nodes.add("page_" + page.name());
                pageNames.put(page.name().toLowerCase(Locale.ROOT), page.name());
            }
            else if (declaration instanceof Ast.ControllerDecl controller) nodes.add("ctrl_" + controller.name());
        }
        for (Ast.Declaration declaration : program.declarations()) {
            if (declaration instanceof Ast.ControllerDecl controller) {
                for (Ast.Route route : controller.routes())
                    edges.add(new Edge("ctrl_" + controller.name(), "page_" + route.target(), route.condition() == null ? "route" : expressionLabel(route.condition())));
                edges.add(new Edge("ctrl_" + controller.name(), "page_" + controller.fallback().target(), "otherwise"));
            } else if (declaration instanceof Ast.PageDecl page) {
                collectLinks(page, page.body(), pageNames, edges, warnings, nodes);
            }
        }
        return new Result(edges, warnings, nodes);
    }

    private void collectLinks(Ast.PageDecl page, List<Ast.HtmlNode> html, java.util.Map<String, String> pageNames, List<Edge> edges, List<String> warnings, Set<String> nodes) {
        for (Ast.HtmlNode node : html) if (node instanceof Ast.HtmlElement element) {
            if (element.name().equalsIgnoreCase("a")) {
                String href = element.attributes().stream().filter(a -> a.name().equalsIgnoreCase("href")).map(Ast.HtmlAttribute::value).findFirst().orElse(null);
                if (href != null) {
                    String target = resolveHref(href, pageNames);
                    String label = linkText(element.children());
                    String destination = target == null ? "external_" + safeNode(href) : "page_" + target;
                    if (target == null) { nodes.add(destination); warnings.add("Unresolved link '" + href + "' on page " + page.name() + "; recorded as external node"); }
                    edges.add(new Edge("page_" + page.name(), destination, label.isBlank() ? href : label.trim()));
                }
            }
            collectLinks(page, element.children(), pageNames, edges, warnings, nodes);
        }
    }

    private String resolveHref(String href, java.util.Map<String, String> pageNames) {
        String normalized = href.trim().toLowerCase(Locale.ROOT);
        if (!normalized.startsWith("/") || normalized.length() < 2 || normalized.substring(1).contains("/")) return null;
        String page = normalized.substring(1);
        if (page.endsWith(".php")) page = page.substring(0, page.length() - 4);
        return page.matches("[a-z_][a-z0-9_]*") ? pageNames.get(page) : null;
    }
    private String safeNode(String value) { return value.replaceAll("[^A-Za-z0-9_]", "_"); }
    private String linkText(List<Ast.HtmlNode> nodes) {
        StringBuilder text = new StringBuilder();
        for (Ast.HtmlNode node : nodes) {
            if (node instanceof Ast.HtmlText t) text.append(t.text());
            else if (node instanceof Ast.HtmlElement e) text.append(linkText(e.children()));
        }
        return text.toString();
    }
    private String expressionLabel(Ast.Expression expression) {
        if (expression instanceof Ast.Identifier id) return id.name();
        if (expression instanceof Ast.BinaryExpr b) return expressionLabel(b.left()) + " " + b.operator() + " " + expressionLabel(b.right());
        if (expression instanceof Ast.Literal l) return String.valueOf(l.value());
        if (expression instanceof Ast.UnaryExpr u) return u.operator() + expressionLabel(u.operand());
        return "condition";
    }
}
