package com.example.logolsp.features;

import com.example.logolsp.parser.LogoDocument;
import org.eclipse.lsp4j.Diagnostic;

import java.util.Collections;
import java.util.List;

public class DiagnosticsProvider {
    public List<Diagnostic> getDiagnostics(LogoDocument document) {
        if (document == null) {
            return Collections.emptyList();
        }

        return document.getDiagnostics();
    }
}