package com.pageflow.dsl.navigation;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Tests stable Graphviz output for a small in-memory navigation graph. */
class GraphvizExporterTest {
    @Test
    void exportsNodesAndLabeledEdge() {
        var result = new NavigationPass.Result(List.of(new NavigationPass.Edge("ctrl_Login", "page_Home", "valid user")), List.of(), Set.of("page_Home", "ctrl_Login"));
        assertEquals("digraph navigation {\n  ctrl_Login;\n  page_Home;\n  ctrl_Login -> page_Home [label=\"valid user\"];\n}\n", new GraphvizExporter().export(result));
    }
}
