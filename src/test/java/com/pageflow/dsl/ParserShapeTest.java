package com.pageflow.dsl;

import com.pageflow.dsl.frontend.ParserFacade;
import com.pageflow.dsl.grammar.DslParser;
import org.antlr.v4.runtime.tree.ParseTree;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParserShapeTest {
    @Test
    void smallPageHasPageDeclarationContext() {
        ParserFacade.ParseResult result = ParserFacade.parse("page P { body { <p>Hi</p> } }");
        assertTrue(result.syntaxIssues().isEmpty(), result.syntaxIssues().toString());
        assertEquals(1, count(result.parseTree(), DslParser.PageDeclContext.class));
    }

    @Test
    void smallControllerHasControllerDeclarationContext() {
        ParserFacade.ParseResult result = ParserFacade.parse(
                "controller C reads user { if (user == \"a\") go A; otherwise go B; }");
        assertTrue(result.syntaxIssues().isEmpty(), result.syntaxIssues().toString());
        assertEquals(1, count(result.parseTree(), DslParser.ControllerDeclContext.class));
    }

    private int count(ParseTree tree, Class<?> contextType) {
        int count = contextType.isInstance(tree) ? 1 : 0;
        for (int i = 0; i < tree.getChildCount(); i++) count += count(tree.getChild(i), contextType);
        return count;
    }
}
