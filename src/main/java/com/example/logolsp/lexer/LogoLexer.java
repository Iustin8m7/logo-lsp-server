package com.example.logolsp.lexer;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class LogoLexer {
    private static final Set<String> KEYWORDS = Set.of(
            "to",
            "end",
            "make",
            "repeat",
            "if",
            "ifelse",
            "stop",
            "output"
    );

    private static final Set<String> BUILTIN_COMMANDS = Set.of(
            "forward",
            "fd",
            "back",
            "bk",
            "left",
            "lt",
            "right",
            "rt",
            "penup",
            "pu",
            "pendown",
            "pd",
            "clearscreen",
            "cs",
            "home",
            "print",
            "show",
            "setxy",
            "setx",
            "sety",
            "setheading",
            "heading",
            "xcor",
            "ycor"
    );

    public List<LogoToken> tokenize(String text) {
        List<LogoToken> tokens = new ArrayList<>();

        int index = 0;
        int line = 0;
        int character = 0;

        while (index < text.length()) {
            char current = text.charAt(index);

            if (current == '\r') {
                index++;
                continue;
            }

            if (current == '\n') {
                tokens.add(new LogoToken(
                        LogoTokenType.NEWLINE,
                        "\n",
                        line,
                        character,
                        character + 1
                ));

                index++;
                line++;
                character = 0;
                continue;
            }

            if (Character.isWhitespace(current)) {
                index++;
                character++;
                continue;
            }

            if (current == ';') {
                int startCharacter = character;
                int startIndex = index;

                while (index < text.length() && text.charAt(index) != '\n') {
                    index++;
                    character++;
                }

                String commentText = text.substring(startIndex, index);

                tokens.add(new LogoToken(
                        LogoTokenType.COMMENT,
                        commentText,
                        line,
                        startCharacter,
                        character
                ));

                continue;
            }

            if (current == '[') {
                tokens.add(new LogoToken(
                        LogoTokenType.LEFT_BRACKET,
                        "[",
                        line,
                        character,
                        character + 1
                ));

                index++;
                character++;
                continue;
            }

            if (current == ']') {
                tokens.add(new LogoToken(
                        LogoTokenType.RIGHT_BRACKET,
                        "]",
                        line,
                        character,
                        character + 1
                ));

                index++;
                character++;
                continue;
            }

            if (isOperator(current)) {
                tokens.add(new LogoToken(
                        LogoTokenType.OPERATOR,
                        String.valueOf(current),
                        line,
                        character,
                        character + 1
                ));

                index++;
                character++;
                continue;
            }

            if (current == ':') {
                int startCharacter = character;
                int startIndex = index;

                index++;
                character++;

                while (index < text.length() && isLogoNameCharacter(text.charAt(index))) {
                    index++;
                    character++;
                }

                String variableText = text.substring(startIndex, index);

                tokens.add(new LogoToken(
                        LogoTokenType.VARIABLE,
                        variableText,
                        line,
                        startCharacter,
                        character
                ));

                continue;
            }

            if (current == '"') {
                int startCharacter = character;
                int startIndex = index;

                index++;
                character++;

                while (index < text.length() && isLogoNameCharacter(text.charAt(index))) {
                    index++;
                    character++;
                }

                String stringText = text.substring(startIndex, index);

                tokens.add(new LogoToken(
                        LogoTokenType.STRING,
                        stringText,
                        line,
                        startCharacter,
                        character
                ));

                continue;
            }

            if (Character.isDigit(current)) {
                int startCharacter = character;
                int startIndex = index;

                boolean hasDot = false;

                while (index < text.length()) {
                    char c = text.charAt(index);

                    if (Character.isDigit(c)) {
                        index++;
                        character++;
                    } else if (c == '.' && !hasDot) {
                        hasDot = true;
                        index++;
                        character++;
                    } else {
                        break;
                    }
                }

                String numberText = text.substring(startIndex, index);

                tokens.add(new LogoToken(
                        LogoTokenType.NUMBER,
                        numberText,
                        line,
                        startCharacter,
                        character
                ));

                continue;
            }

            if (isLogoNameStart(current)) {
                int startCharacter = character;
                int startIndex = index;

                while (index < text.length() && isLogoNameCharacter(text.charAt(index))) {
                    index++;
                    character++;
                }

                String word = text.substring(startIndex, index);
                LogoTokenType type = classifyWord(word);

                tokens.add(new LogoToken(
                        type,
                        word,
                        line,
                        startCharacter,
                        character
                ));

                continue;
            }

            tokens.add(new LogoToken(
                    LogoTokenType.UNKNOWN,
                    String.valueOf(current),
                    line,
                    character,
                    character + 1
            ));

            index++;
            character++;
        }

        return tokens;
    }

    private LogoTokenType classifyWord(String word) {
        String lowerCaseWord = word.toLowerCase();

        if (KEYWORDS.contains(lowerCaseWord)) {
            return LogoTokenType.KEYWORD;
        }

        if (BUILTIN_COMMANDS.contains(lowerCaseWord)) {
            return LogoTokenType.BUILTIN_COMMAND;
        }

        return LogoTokenType.IDENTIFIER;
    }

    private boolean isLogoNameStart(char c) {
        return Character.isLetter(c) || c == '_';
    }

    private boolean isLogoNameCharacter(char c) {
        return Character.isLetterOrDigit(c) || c == '_' || c == '-';
    }

    private boolean isOperator(char c) {
        return c == '+'
                || c == '-'
                || c == '*'
                || c == '/'
                || c == '='
                || c == '<'
                || c == '>';
    }
}