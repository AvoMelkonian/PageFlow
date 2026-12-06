package com.pageflow.dsl;

import com.pageflow.dsl.grammar.DslLexer;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.Token;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LexerTokenTest {
    private List<Token> lex(String source) {
        DslLexer lexer = new DslLexer(CharStreams.fromString(source));
        List<Token> tokens = new ArrayList<>();
        Token token;
        do {
            token = lexer.nextToken();
            tokens.add(token);
        } while (token.getType() != Token.EOF);
        return tokens;
    }

    @Test
    void keywordsWinOverNamesAndNamesRemainIdentifiers() {
        List<Token> tokens = lex("page pageName");
        assertEquals(DslLexer.PAGE, tokens.get(0).getType());
        assertEquals(DslLexer.NAME, tokens.get(1).getType());
    }

    @Test
    void stringsAcceptEscapedQuoteAndBackslash() {
        assertEquals(DslLexer.STRING, lex("\"a\\\"b\\\\c\"").get(0).getType());
    }

    @Test
    void commentsUseHiddenChannel() {
        List<Token> tokens = lex("// line\n/* block */ page");
        assertEquals(Token.HIDDEN_CHANNEL, tokens.get(0).getChannel());
        assertEquals(Token.HIDDEN_CHANNEL, tokens.get(1).getChannel());
        assertEquals(DslLexer.PAGE, tokens.get(2).getType());
    }

    @Test
    void bodyUsesHtmlTokensAndExpressionReturnsToHtmlMode() {
        List<Token> tokens = lex("page P { body { <div>Hello {name}</div> } }");
        assertTrue(tokens.stream().anyMatch(token -> token.getType() == DslLexer.HTML_OPEN));
        assertTrue(tokens.stream().anyMatch(token -> token.getType() == DslLexer.HTML_NAME && token.getText().equals("div")));
        assertTrue(tokens.stream().anyMatch(token -> token.getType() == DslLexer.HTML_TEXT && token.getText().contains("Hello")));
        assertTrue(tokens.stream().anyMatch(token -> token.getType() == DslLexer.NAME && token.getText().equals("name")));
    }
}
