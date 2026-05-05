package com.example.logolsp.parser;

import org.eclipse.lsp4j.Range;

public class VariableSymbol {
    private final String name;
    private final String normalizedName;
    private final String scopeProcedureName;
    private final Range declarationRange;
    private final Range nameRange;
    private final boolean parameter;

    public VariableSymbol(
            String name,
            String scopeProcedureName,
            Range declarationRange,
            Range nameRange,
            boolean parameter
    ) {
        this.name = normalizeVariableName(name);
        this.normalizedName = this.name.toLowerCase();
        this.scopeProcedureName = scopeProcedureName;
        this.declarationRange = declarationRange;
        this.nameRange = nameRange;
        this.parameter = parameter;
    }

    public String getName() {
        return name;
    }

    public String getNormalizedName() {
        return normalizedName;
    }

    public String getScopeProcedureName() {
        return scopeProcedureName;
    }

    public Range getDeclarationRange() {
        return declarationRange;
    }

    public Range getNameRange() {
        return nameRange;
    }

    public boolean isParameter() {
        return parameter;
    }

    public boolean isGlobal() {
        return scopeProcedureName == null;
    }

    public static String normalizeVariableName(String rawName) {
        if (rawName == null || rawName.isBlank()) {
            return "";
        }

        String result = rawName.trim();

        if (result.startsWith(":") || result.startsWith("\"")) {
            result = result.substring(1);
        }

        return result.toLowerCase();
    }
}