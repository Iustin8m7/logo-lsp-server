package com.example.logolsp.features;

import com.example.logolsp.lexer.LogoToken;
import com.example.logolsp.lexer.LogoTokenType;
import org.eclipse.lsp4j.SemanticTokens;

import java.util.ArrayList;
import java.util.List;

public class SemanticTokensProvider {
    public static final List<String> TOKEN_TYPES = List.of(
            "keyword",
            "function",
            "variable",
            "string",
            "number",
            "comment",
            "operator"
    );

    private static final int KEYWORD_INDEX = 0;
    private static final int FUNCTION_INDEX = 1;
    private static final int VARIABLE_INDEX = 2;
    private static final int STRING_INDEX = 3;
    private static final int NUMBER_INDEX = 4;
    private static final int COMMENT_INDEX = 5;
    private static final int OPERATOR_INDEX = 6;

    public SemanticTokens getSemanticTokens(List<LogoToken> tokens) {
        List<Integer> data = new ArrayList<>();

        int previousLine = 0;
        int previousStartCharacter = 0;
        boolean firstToken = true;

        for (LogoToken token : tokens) {
            Integer semanticType = getSemanticType(token);

            if (semanticType == null) {
                continue;
            }

            int line = token.getLine();
            int startCharacter = token.getStartCharacter();
            int length = token.getEndCharacter() - token.getStartCharacter();

            if (length <= 0) {
                continue;
            }

            int deltaLine;
            int deltaStartCharacter;

            if (firstToken) {
                deltaLine = line;
                deltaStartCharacter = startCharacter;
                firstToken = false;
            } else {
                deltaLine = line - previousLine;

                if (deltaLine == 0) {
                    deltaStartCharacter = startCharacter - previousStartCharacter;
                } else {
                    deltaStartCharacter = startCharacter;
                }
            }

            data.add(deltaLine);
            data.add(deltaStartCharacter);
            data.add(length);
            data.add(semanticType);
            data.add(0);

            previousLine = line;
            previousStartCharacter = startCharacter;
        }

        return new SemanticTokens(data);
    }

    private Integer getSemanticType(LogoToken token) {
        LogoTokenType tokenType = token.getType();

        return switch (tokenType) {
            case KEYWORD -> KEYWORD_INDEX;
            case BUILTIN_COMMAND, IDENTIFIER -> FUNCTION_INDEX;
            case VARIABLE -> VARIABLE_INDEX;
            case STRING -> STRING_INDEX;
            case NUMBER -> NUMBER_INDEX;
            case COMMENT -> COMMENT_INDEX;
            case OPERATOR -> OPERATOR_INDEX;
            default -> null;
        };
    }
}