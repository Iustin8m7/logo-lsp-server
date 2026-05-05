package com.example.logolsp;

import com.example.logolsp.lexer.LogoLexer;
import com.example.logolsp.lexer.LogoToken;
import com.example.logolsp.lexer.LogoTokenType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LogoLexerTest {
    @Test
    void shouldTokenizeProcedureDeclaration() {
        LogoLexer lexer = new LogoLexer();

        List<LogoToken> tokens = lexer.tokenize("to square :size\nend");

        assertEquals(5, tokens.size());

        assertEquals(LogoTokenType.KEYWORD, tokens.get(0).getType());
        assertEquals("to", tokens.get(0).getText());

        assertEquals(LogoTokenType.IDENTIFIER, tokens.get(1).getType());
        assertEquals("square", tokens.get(1).getText());

        assertEquals(LogoTokenType.VARIABLE, tokens.get(2).getType());
        assertEquals(":size", tokens.get(2).getText());

        assertEquals(LogoTokenType.NEWLINE, tokens.get(3).getType());

        assertEquals(LogoTokenType.KEYWORD, tokens.get(4).getType());
        assertEquals("end", tokens.get(4).getText());
    }

    @Test
    void shouldTokenizeBuiltinCommandAndNumber() {
        LogoLexer lexer = new LogoLexer();

        List<LogoToken> tokens = lexer.tokenize("forward 100");

        assertEquals(2, tokens.size());

        assertEquals(LogoTokenType.BUILTIN_COMMAND, tokens.get(0).getType());
        assertEquals("forward", tokens.get(0).getText());

        assertEquals(LogoTokenType.NUMBER, tokens.get(1).getType());
        assertEquals("100", tokens.get(1).getText());
    }

    @Test
    void shouldTokenizeComment() {
        LogoLexer lexer = new LogoLexer();

        List<LogoToken> tokens = lexer.tokenize("; this is a comment");

        assertEquals(1, tokens.size());
        assertEquals(LogoTokenType.COMMENT, tokens.get(0).getType());
        assertEquals("; this is a comment", tokens.get(0).getText());
    }
}