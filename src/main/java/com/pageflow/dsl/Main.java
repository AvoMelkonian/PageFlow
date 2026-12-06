package com.pageflow.dsl;

import com.pageflow.dsl.frontend.ParserFacade;
import com.pageflow.dsl.frontend.SyntaxErrorListener;
import com.pageflow.dsl.grammar.DslLexer;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;

import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws Exception {
        boolean dumpTokens = false;
        String file = null;
        for (String arg : args) {
            if (arg.equals("--tokens")) dumpTokens = true;
            else if (file == null) file = arg;
        }
        if (file == null) {
            System.err.println("Usage: Main [--tokens] <file.dsl>");
            System.exit(2);
        }

        String source = Files.readString(Path.of(file));
        if (dumpTokens) printTokens(source);

        ParserFacade.ParseResult result = ParserFacade.parse(source);
        if (!result.syntaxIssues().isEmpty()) {
            for (SyntaxErrorListener.SyntaxIssue issue : result.syntaxIssues()) {
                System.err.printf("%d:%d: %s%n", issue.line(), issue.column(), issue.message());
            }
            System.exit(1);
        }
        System.out.println(result.parseTreeText());
        // TODO: Add --check-only, --graph, and output directory flags.
    }

    private static void printTokens(String source) {
        DslLexer lexer = new DslLexer(CharStreams.fromString(source));
        for (Token token = lexer.nextToken(); token.getType() != Token.EOF; token = lexer.nextToken()) {
            String type = lexer.getVocabulary().getSymbolicName(token.getType());
            System.out.printf("%s\t%s\t%d:%d%n", type, token.getText(), token.getLine(), token.getCharPositionInLine());
        }
    }
}
