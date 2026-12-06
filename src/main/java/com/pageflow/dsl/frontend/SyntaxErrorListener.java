package com.pageflow.dsl.frontend;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.Token;

import java.util.ArrayList;
import java.util.List;

public class SyntaxErrorListener extends BaseErrorListener {
    private final List<SyntaxIssue> issues = new ArrayList<>();

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int line,
                            int charPositionInLine, String message, RecognitionException exception) {
        String text = offendingSymbol instanceof Token token ? token.getText() : "";
        if (text.isEmpty() && recognizer instanceof Lexer lexer) {
            int index = lexer.getCharIndex() - 1;
            if (index >= 0 && index < lexer.getInputStream().size()) {
                text = lexer.getInputStream().getText(org.antlr.v4.runtime.misc.Interval.of(index, index));
            }
        }
        issues.add(new SyntaxIssue(line, charPositionInLine, message, text));
    }

    public List<SyntaxIssue> getIssues() {
        return List.copyOf(issues);
    }

    public boolean hasErrors() {
        return !issues.isEmpty();
    }

    // TODO: Convert SyntaxIssue to the shared Diagnostic class once it exists.
    public record SyntaxIssue(int line, int column, String message, String offendingTokenText) { }
}
