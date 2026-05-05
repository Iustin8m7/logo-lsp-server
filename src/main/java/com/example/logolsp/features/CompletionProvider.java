package com.example.logolsp.features;

import com.example.logolsp.parser.LogoDocument;
import com.example.logolsp.parser.ProcedureSymbol;
import com.example.logolsp.parser.VariableSymbol;
import org.eclipse.lsp4j.CompletionItem;
import org.eclipse.lsp4j.CompletionItemKind;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class CompletionProvider {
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

    public List<CompletionItem> getCompletions(LogoDocument document, int line, int character) {
        List<CompletionItem> completions = new ArrayList<>();

        addKeywordCompletions(completions);
        addBuiltinCommandCompletions(completions);

        if (document != null) {
            addProcedureCompletions(document, completions);
            addVariableCompletions(document, line, completions);
        }

        return completions;
    }

    private void addKeywordCompletions(List<CompletionItem> completions) {
        for (String keyword : KEYWORDS) {
            CompletionItem item = new CompletionItem(keyword);
            item.setKind(CompletionItemKind.Keyword);
            item.setDetail("LOGO keyword");
            completions.add(item);
        }
    }

    private void addBuiltinCommandCompletions(List<CompletionItem> completions) {
        for (String command : BUILTIN_COMMANDS) {
            CompletionItem item = new CompletionItem(command);
            item.setKind(CompletionItemKind.Function);
            item.setDetail("LOGO built-in command");
            completions.add(item);
        }
    }

    private void addProcedureCompletions(
            LogoDocument document,
            List<CompletionItem> completions
    ) {
        for (ProcedureSymbol procedureSymbol : document.getProcedures()) {
            CompletionItem item = new CompletionItem(procedureSymbol.getName());
            item.setKind(CompletionItemKind.Function);
            item.setDetail("User-defined LOGO procedure");
            completions.add(item);
        }
    }

    private void addVariableCompletions(
            LogoDocument document,
            int line,
            List<CompletionItem> completions
    ) {
        ProcedureSymbol currentProcedure = document.findProcedureContainingLine(line);

        if (currentProcedure != null) {
            for (VariableSymbol parameter : currentProcedure.getParameters()) {
                CompletionItem item = new CompletionItem(":" + parameter.getName());
                item.setKind(CompletionItemKind.Variable);
                item.setDetail("Procedure parameter");
                completions.add(item);
            }

            for (VariableSymbol localVariable : currentProcedure.getLocalVariables()) {
                CompletionItem item = new CompletionItem(":" + localVariable.getName());
                item.setKind(CompletionItemKind.Variable);
                item.setDetail("Local variable");
                completions.add(item);
            }
        }

        for (VariableSymbol globalVariable : document.getGlobalVariables()) {
            CompletionItem item = new CompletionItem(":" + globalVariable.getName());
            item.setKind(CompletionItemKind.Variable);
            item.setDetail("Global variable");
            completions.add(item);
        }
    }
}