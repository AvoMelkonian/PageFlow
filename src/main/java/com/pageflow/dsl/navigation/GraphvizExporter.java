package com.pageflow.dsl.navigation;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Serializes navigation results as a Graphviz DOT directed graph. */
public final class GraphvizExporter {
    /** Creates a DOT exporter. */
    public GraphvizExporter() { }

    /** Returns the deterministic DOT text for the supplied navigation result. */
    public String export(NavigationPass.Result result) {
        StringBuilder out = new StringBuilder("digraph navigation {\n");
        result.nodes().stream().sorted().forEach(node -> out.append("  ").append(node).append(";\n"));
        for (NavigationPass.Edge edge : result.edges())
            out.append("  ").append(edge.from()).append(" -> ").append(edge.to()).append(" [label=\"")
                    .append(escape(edge.label())).append("\"];\n");
        return out.append("}\n").toString();
    }

    /** Writes the DOT graph to the requested file. */
    public void write(NavigationPass.Result result, Path path) throws IOException {
        Files.writeString(path, export(result));
    }

    private String escape(String label) { return label.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n"); }
}
