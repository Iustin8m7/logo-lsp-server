package com.example.logolsp.lexer;

public enum LogoTokenType {
    KEYWORD,
    BUILTIN_COMMAND,
    IDENTIFIER,
    VARIABLE,
    STRING,
    NUMBER,
    COMMENT,
    OPERATOR,
    LEFT_BRACKET,
    RIGHT_BRACKET,
    NEWLINE,
    UNKNOWN
}