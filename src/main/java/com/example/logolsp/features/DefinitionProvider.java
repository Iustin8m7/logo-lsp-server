package com.example.logolsp.features;

import com.example.logolsp.lexer.LogoToken;
import com.example.logolsp.lexer.LogoTokenType;
import com.example.logolsp.parser.LogoDocument;
import com.example.logolsp.parser.ProcedureSymbol;
import com.example.logolsp.parser.VariableSymbol;
import org.eclipse.lsp4j.Location;

public class DefinitionProvider {
    public Location findDefinition(LogoDocument document, int line, int character) {
        if (document == null) {
            return null;
        }

        LogoToken token = document.findTokenAt(line, character);

        if (token == null) {
            return null;
        }

        if (token.isType(LogoTokenType.VARIABLE)) {
            return findVariableDefinition(document, token);
        }

        if (token.isType(LogoTokenType.IDENTIFIER)
                || token.isType(LogoTokenType.BUILTIN_COMMAND)) {
            return findProcedureDefinition(document, token);
        }

        return null;
    }

    private Location findVariableDefinition(LogoDocument document, LogoToken token) {
        ProcedureSymbol currentProcedure = document.findProcedureContainingLine(token.getLine());
        VariableSymbol variableSymbol = document.resolveVariable(token.getText(), currentProcedure);

        if (variableSymbol == null) {
            return null;
        }

        return new Location(
                document.getUri(),
                variableSymbol.getNameRange()
        );
    }

    private Location findProcedureDefinition(LogoDocument document, LogoToken token) {
        ProcedureSymbol procedureSymbol = document.findProcedure(token.getText());

        if (procedureSymbol == null) {
            return null;
        }

        return new Location(
                document.getUri(),
                procedureSymbol.getNameRange()
        );
    }
}