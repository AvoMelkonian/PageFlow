package com.pageflow.dsl.frontend;

import com.pageflow.dsl.grammar.DslLexer;
import com.pageflow.dsl.grammar.DslParser;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;

import java.util.List;
import java.util.Objects;

/** Shared entry point for parsing source strings. */
public final class ParserFacade {
    private ParserFacade() { }

    public static ParseResult parse(String source) {
        Objects.requireNonNull(source, "source");
        SyntaxErrorListener errors = new SyntaxErrorListener();
        DslLexer lexer = new DslLexer(CharStreams.fromString(source));
        lexer.removeErrorListeners();
        lexer.addErrorListener(errors);

        CommonTokenStream tokens = new CommonTokenStream(lexer);
        DslParser parser = new DslParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener(errors);
        parser.setErrorHandler(new ErrorRecoveryStrategy());
        ParseTree tree = parser.program();
        return new ParseResult(tree, errors.getIssues(), tree.toStringTree(parser));
    }

    public record ParseResult(ParseTree parseTree, List<SyntaxErrorListener.SyntaxIssue> syntaxIssues,
                              String parseTreeText) {
        public ParseResult {
            Objects.requireNonNull(parseTree, "parseTree");
            syntaxIssues = List.copyOf(syntaxIssues);
            Objects.requireNonNull(parseTreeText, "parseTreeText");
        }
    }
}
