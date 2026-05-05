package com.example.logolsp.parser;

import org.eclipse.lsp4j.Range;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class ProcedureSymbol {
    private final String name;
    private final String normalizedName;
    private final Range declarationRange;
    private final Range nameRange;
    private final int startLine;
    private int endLine;

    private final Map<String, VariableSymbol> parameters = new LinkedHashMap<>();
    private final Map<String, VariableSymbol> localVariables = new LinkedHashMap<>();

    public ProcedureSymbol(String name, Range declarationRange, Range nameRange, int startLine) {
        this.name = name;
        this.normalizedName = normalize(name);
        this.declarationRange = declarationRange;
        this.nameRange = nameRange;
        this.startLine = startLine;
        this.endLine = startLine;
    }

    public String getName() {
        return name;
    }

    public String getNormalizedName() {
        return normalizedName;
    }

    public Range getDeclarationRange() {
        return declarationRange;
    }

    public Range getNameRange() {
        return nameRange;
    }

    public int getStartLine() {
        return startLine;
    }

    public int getEndLine() {
        return endLine;
    }

    public void setEndLine(int endLine) {
        this.endLine = endLine;
    }

    public void addParameter(VariableSymbol variableSymbol) {
        parameters.put(variableSymbol.getNormalizedName(), variableSymbol);
    }

    public void addLocalVariable(VariableSymbol variableSymbol) {
        localVariables.put(variableSymbol.getNormalizedName(), variableSymbol);
    }

    public VariableSymbol findVariable(String name) {
        String normalized = normalize(name);

        VariableSymbol localVariable = localVariables.get(normalized);
        if (localVariable != null) {
            return localVariable;
        }

        return parameters.get(normalized);
    }

    public Collection<VariableSymbol> getParameters() {
        return parameters.values();
    }

    public Collection<VariableSymbol> getLocalVariables() {
        return localVariables.values();
    }

    public Map<String, VariableSymbol> getParameterMap() {
        return parameters;
    }

    public Map<String, VariableSymbol> getLocalVariableMap() {
        return localVariables;
    }

    public boolean containsLine(int line) {
        return line >= startLine && line <= endLine;
    }

    private static String normalize(String value) {
        return value.toLowerCase();
    }
}