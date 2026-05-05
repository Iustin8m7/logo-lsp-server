package com.example.logolsp.parser;

import com.example.logolsp.lexer.LogoLexer;
import com.example.logolsp.lexer.LogoToken;
import com.example.logolsp.lexer.LogoTokenType;
import org.eclipse.lsp4j.Diagnostic;
import org.eclipse.lsp4j.DiagnosticSeverity;
import org.eclipse.lsp4j.Range;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LogoParser {
    private final LogoLexer lexer = new LogoLexer();

    public LogoDocument parse(String uri, String text) {
        List<LogoToken> tokens = lexer.tokenize(text);
        LogoDocument document = new LogoDocument(uri, text, tokens);

        Set<LogoToken> declarationTokens = new HashSet<>();

        parseDeclarations(document, tokens, declarationTokens);
        validateVariableReferences(document, tokens, declarationTokens);
        validateProcedureReferences(document, tokens);

        return document;
    }

    private void parseDeclarations(
            LogoDocument document,
            List<LogoToken> tokens,
            Set<LogoToken> declarationTokens
    ) {
        ProcedureSymbol currentProcedure = null;

        for (int i = 0; i < tokens.size(); i++) {
            LogoToken token = tokens.get(i);

            if (token.isType(LogoTokenType.KEYWORD) && token.hasText("to")) {
                LogoToken procedureNameToken = nextSignificantToken(tokens, i + 1);

                if (procedureNameToken == null || !isProcedureNameToken(procedureNameToken)) {
                    document.addDiagnostic(createDiagnostic(
                            token.toRange(),
                            "Missing procedure name after TO.",
                            DiagnosticSeverity.Error
                    ));
                    continue;
                }

                ProcedureSymbol existingProcedure = document.findProcedure(procedureNameToken.getText());
                if (existingProcedure != null) {
                    document.addDiagnostic(createDiagnostic(
                            procedureNameToken.toRange(),
                            "Duplicate procedure '" + procedureNameToken.getText() + "'.",
                            DiagnosticSeverity.Error
                    ));
                }

                currentProcedure = new ProcedureSymbol(
                        procedureNameToken.getText(),
                        token.toRange(),
                        procedureNameToken.toRange(),
                        token.getLine()
                );

                document.addProcedure(currentProcedure);

                declarationTokens.add(procedureNameToken);

                int parameterIndex = indexOf(tokens, procedureNameToken) + 1;

                while (parameterIndex < tokens.size()) {
                    LogoToken parameterToken = tokens.get(parameterIndex);

                    if (parameterToken.isType(LogoTokenType.NEWLINE)) {
                        break;
                    }

                    if (parameterToken.isType(LogoTokenType.VARIABLE)) {
                        VariableSymbol parameter = new VariableSymbol(
                                parameterToken.getText(),
                                currentProcedure.getName(),
                                parameterToken.toRange(),
                                parameterToken.toRange(),
                                true
                        );

                        currentProcedure.addParameter(parameter);
                        declarationTokens.add(parameterToken);
                    }

                    parameterIndex++;
                }

                i = parameterIndex;
                continue;
            }

            if (token.isType(LogoTokenType.KEYWORD) && token.hasText("end")) {
                if (currentProcedure == null) {
                    document.addDiagnostic(createDiagnostic(
                            token.toRange(),
                            "END found without matching TO.",
                            DiagnosticSeverity.Warning
                    ));
                } else {
                    currentProcedure.setEndLine(token.getLine());
                    currentProcedure = null;
                }

                continue;
            }

            if (token.isType(LogoTokenType.KEYWORD) && token.hasText("make")) {
                LogoToken variableNameToken = nextSignificantToken(tokens, i + 1);

                if (variableNameToken == null || !variableNameToken.isType(LogoTokenType.STRING)) {
                    document.addDiagnostic(createDiagnostic(
                            token.toRange(),
                            "MAKE expects a variable name written as \"name.",
                            DiagnosticSeverity.Warning
                    ));
                    continue;
                }

                VariableSymbol variableSymbol = new VariableSymbol(
                        variableNameToken.getText(),
                        currentProcedure != null ? currentProcedure.getName() : null,
                        variableNameToken.toRange(),
                        variableNameToken.toRange(),
                        false
                );

                if (currentProcedure != null) {
                    currentProcedure.addLocalVariable(variableSymbol);
                } else {
                    document.addGlobalVariable(variableSymbol);
                }

                declarationTokens.add(variableNameToken);
            }
        }

        if (currentProcedure != null) {
            int lastLine = findLastTokenLine(tokens);
            currentProcedure.setEndLine(lastLine);

            document.addDiagnostic(createDiagnostic(
                    currentProcedure.getNameRange(),
                    "Missing END for procedure '" + currentProcedure.getName() + "'.",
                    DiagnosticSeverity.Error
            ));
        }
    }

    private void validateVariableReferences(
            LogoDocument document,
            List<LogoToken> tokens,
            Set<LogoToken> declarationTokens
    ) {
        for (LogoToken token : tokens) {
            if (!token.isType(LogoTokenType.VARIABLE)) {
                continue;
            }

            if (declarationTokens.contains(token)) {
                continue;
            }

            ProcedureSymbol currentProcedure = document.findProcedureContainingLine(token.getLine());
            VariableSymbol resolvedVariable = document.resolveVariable(token.getText(), currentProcedure);

            if (resolvedVariable == null) {
                document.addDiagnostic(createDiagnostic(
                        token.toRange(),
                        "Unknown variable '" + token.getText() + "'.",
                        DiagnosticSeverity.Warning
                ));
            }
        }
    }

    private void validateProcedureReferences(LogoDocument document, List<LogoToken> tokens) {
        for (int i = 0; i < tokens.size(); i++) {
            LogoToken token = tokens.get(i);

            if (!token.isType(LogoTokenType.IDENTIFIER)) {
                continue;
            }

            if (isProcedureDeclarationName(tokens, i)) {
                continue;
            }

            if (!isInstructionStart(tokens, i)) {
                continue;
            }

            ProcedureSymbol procedureSymbol = document.findProcedure(token.getText());
            if (procedureSymbol == null) {
                document.addDiagnostic(createDiagnostic(
                        token.toRange(),
                        "Unknown procedure '" + token.getText() + "'.",
                        DiagnosticSeverity.Warning
                ));
            }
        }
    }

    private boolean isProcedureDeclarationName(List<LogoToken> tokens, int index) {
        LogoToken previousToken = previousSignificantToken(tokens, index - 1);

        return previousToken != null
                && previousToken.isType(LogoTokenType.KEYWORD)
                && previousToken.hasText("to");
    }

    private boolean isInstructionStart(List<LogoToken> tokens, int index) {
        LogoToken token = tokens.get(index);
        LogoToken previousToken = previousSignificantToken(tokens, index - 1);

        if (previousToken == null) {
            return true;
        }

        if (previousToken.isType(LogoTokenType.NEWLINE)) {
            return true;
        }

        if (previousToken.isType(LogoTokenType.LEFT_BRACKET)) {
            return true;
        }

        return previousToken.getLine() < token.getLine();
    }

    private LogoToken nextSignificantToken(List<LogoToken> tokens, int startIndex) {
        for (int i = startIndex; i < tokens.size(); i++) {
            LogoToken token = tokens.get(i);

            if (!token.isType(LogoTokenType.NEWLINE)
                    && !token.isType(LogoTokenType.COMMENT)) {
                return token;
            }
        }

        return null;
    }

    private LogoToken previousSignificantToken(List<LogoToken> tokens, int startIndex) {
        for (int i = startIndex; i >= 0; i--) {
            LogoToken token = tokens.get(i);

            if (!token.isType(LogoTokenType.COMMENT)) {
                return token;
            }
        }

        return null;
    }

    private boolean isProcedureNameToken(LogoToken token) {
        return token.isType(LogoTokenType.IDENTIFIER)
                || token.isType(LogoTokenType.BUILTIN_COMMAND);
    }

    private int indexOf(List<LogoToken> tokens, LogoToken searchedToken) {
        for (int i = 0; i < tokens.size(); i++) {
            if (tokens.get(i) == searchedToken) {
                return i;
            }
        }

        return -1;
    }

    private int findLastTokenLine(List<LogoToken> tokens) {
        if (tokens.isEmpty()) {
            return 0;
        }

        return tokens.get(tokens.size() - 1).getLine();
    }

    private Diagnostic createDiagnostic(
            Range range,
            String message,
            DiagnosticSeverity severity
    ) {
        Diagnostic diagnostic = new Diagnostic();
        diagnostic.setRange(range);
        diagnostic.setMessage(message);
        diagnostic.setSeverity(severity);
        diagnostic.setSource("logo-lsp");

        return diagnostic;
    }
}