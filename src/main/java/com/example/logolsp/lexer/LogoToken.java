package com.example.logolsp.lexer;

import org.eclipse.lsp4j.Position;
import org.eclipse.lsp4j.Range;

public class LogoToken {
    private final LogoTokenType type;
    private final String text;
    private final int line;
    private final int startCharacter;
    private final int endCharacter;

    public LogoToken(
            LogoTokenType type,
            String text,
            int line,
            int startCharacter,
            int endCharacter
    ) {
        this.type = type;
        this.text = text;
        this.line = line;
        this.startCharacter = startCharacter;
        this.endCharacter = endCharacter;
    }

    public LogoTokenType getType() {
        return type;
    }

    public String getText() {
        return text;
    }

    public int getLine() {
        return line;
    }

    public int getStartCharacter() {
        return startCharacter;
    }

    public int getEndCharacter() {
        return endCharacter;
    }

    public Range toRange() {
        return new Range(
                new Position(line, startCharacter),
                new Position(line, endCharacter)
        );
    }

    public boolean isType(LogoTokenType expectedType) {
        return type == expectedType;
    }

    public boolean hasText(String expectedText) {
        return text.equalsIgnoreCase(expectedText);
    }

    @Override
    public String toString() {
        return "LogoToken{" +
                "type=" + type +
                ", text='" + text + '\'' +
                ", line=" + line +
                ", startCharacter=" + startCharacter +
                ", endCharacter=" + endCharacter +
                '}';
    }
}