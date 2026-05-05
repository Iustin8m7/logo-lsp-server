package com.example.logolsp.parser;

import com.example.logolsp.lexer.LogoToken;
import org.eclipse.lsp4j.Diagnostic;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LogoDocument {
    private final String uri;
    private final String text;
    private final List<LogoToken> tokens;
    private final Map<String, ProcedureSymbol> procedures = new LinkedHashMap<>();
    private final Map<String, VariableSymbol> globalVariables = new LinkedHashMap<>();
    private final List<Diagnostic> diagnostics = new ArrayList<>();

    public LogoDocument(String uri, String text, List<LogoToken> tokens) {
        this.uri = uri;
        this.text = text;
        this.tokens = tokens;
    }

    public String getUri() {
        return uri;
    }

    public String getText() {
        return text;
    }

    public List<LogoToken> getTokens() {
        return tokens;
    }

    public void addProcedure(ProcedureSymbol procedureSymbol) {
        procedures.put(procedureSymbol.getNormalizedName(), procedureSymbol);
    }

    public ProcedureSymbol findProcedure(String name) {
        if (name == null) {
            return null;
        }

        return procedures.get(name.toLowerCase());
    }

    public Collection<ProcedureSymbol> getProcedures() {
        return procedures.values();
    }

    public Map<String, ProcedureSymbol> getProcedureMap() {
        return procedures;
    }

    public void addGlobalVariable(VariableSymbol variableSymbol) {
        globalVariables.put(variableSymbol.getNormalizedName(), variableSymbol);
    }

    public VariableSymbol findGlobalVariable(String name) {
        if (name == null) {
            return null;
        }

        return globalVariables.get(name.toLowerCase());
    }

    public Collection<VariableSymbol> getGlobalVariables() {
        return globalVariables.values();
    }

    public VariableSymbol resolveVariable(String rawName, ProcedureSymbol currentProcedure) {
        String normalizedName = VariableSymbol.normalizeVariableName(rawName);

        if (currentProcedure != null) {
            VariableSymbol localVariable = currentProcedure.findVariable(normalizedName);
            if (localVariable != null) {
                return localVariable;
            }
        }

        return findGlobalVariable(normalizedName);
    }

    public ProcedureSymbol findProcedureContainingLine(int line) {
        for (ProcedureSymbol procedureSymbol : procedures.values()) {
            if (procedureSymbol.containsLine(line)) {
                return procedureSymbol;
            }
        }

        return null;
    }

    public void addDiagnostic(Diagnostic diagnostic) {
        diagnostics.add(diagnostic);
    }

    public List<Diagnostic> getDiagnostics() {
        return diagnostics;
    }

    public LogoToken findTokenAt(int line, int character) {
        for (LogoToken token : tokens) {
            if (token.getLine() == line
                    && character >= token.getStartCharacter()
                    && character <= token.getEndCharacter()) {
                return token;
            }
        }

        return null;
    }
}