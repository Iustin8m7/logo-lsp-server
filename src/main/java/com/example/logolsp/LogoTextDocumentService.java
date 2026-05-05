package com.example.logolsp;

import com.example.logolsp.features.CompletionProvider;
import com.example.logolsp.features.DefinitionProvider;
import com.example.logolsp.features.DiagnosticsProvider;
import com.example.logolsp.features.SemanticTokensProvider;
import com.example.logolsp.parser.LogoDocument;
import com.example.logolsp.parser.LogoParser;
import org.eclipse.lsp4j.CompletionItem;
import org.eclipse.lsp4j.CompletionList;
import org.eclipse.lsp4j.CompletionParams;
import org.eclipse.lsp4j.DefinitionParams;
import org.eclipse.lsp4j.Diagnostic;
import org.eclipse.lsp4j.DidChangeTextDocumentParams;
import org.eclipse.lsp4j.DidCloseTextDocumentParams;
import org.eclipse.lsp4j.DidOpenTextDocumentParams;
import org.eclipse.lsp4j.DidSaveTextDocumentParams;
import org.eclipse.lsp4j.Location;
import org.eclipse.lsp4j.LocationLink;
import org.eclipse.lsp4j.Position;
import org.eclipse.lsp4j.PublishDiagnosticsParams;
import org.eclipse.lsp4j.SemanticTokens;
import org.eclipse.lsp4j.SemanticTokensParams;
import org.eclipse.lsp4j.TextDocumentContentChangeEvent;
import org.eclipse.lsp4j.services.LanguageClient;
import org.eclipse.lsp4j.services.TextDocumentService;
import org.eclipse.lsp4j.jsonrpc.messages.Either;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class LogoTextDocumentService implements TextDocumentService {
    private final LogoParser parser = new LogoParser();
    private final DiagnosticsProvider diagnosticsProvider = new DiagnosticsProvider();
    private final DefinitionProvider definitionProvider = new DefinitionProvider();
    private final SemanticTokensProvider semanticTokensProvider = new SemanticTokensProvider();
    private final CompletionProvider completionProvider = new CompletionProvider();

    private final Map<String, String> documentTexts = new HashMap<>();
    private final Map<String, LogoDocument> parsedDocuments = new HashMap<>();

    private LanguageClient client;

    public void setClient(LanguageClient client) {
        this.client = client;
    }

    @Override
    public void didOpen(DidOpenTextDocumentParams params) {
        String uri = params.getTextDocument().getUri();
        String text = params.getTextDocument().getText();

        updateDocument(uri, text);
    }

    @Override
    public void didChange(DidChangeTextDocumentParams params) {
        String uri = params.getTextDocument().getUri();

        List<TextDocumentContentChangeEvent> changes = params.getContentChanges();

        if (changes == null || changes.isEmpty()) {
            return;
        }

        TextDocumentContentChangeEvent latestChange = changes.get(changes.size() - 1);
        String newText = latestChange.getText();

        updateDocument(uri, newText);
    }

    @Override
    public void didClose(DidCloseTextDocumentParams params) {
        String uri = params.getTextDocument().getUri();

        documentTexts.remove(uri);
        parsedDocuments.remove(uri);

        if (client != null) {
            client.publishDiagnostics(new PublishDiagnosticsParams(uri, Collections.emptyList()));
        }
    }

    @Override
    public void didSave(DidSaveTextDocumentParams params) {
        String uri = params.getTextDocument().getUri();
        String text = documentTexts.get(uri);

        if (text != null) {
            updateDocument(uri, text);
        }
    }

    @Override
    public CompletableFuture<Either<List<? extends Location>, List<? extends LocationLink>>> definition(
            DefinitionParams params
    ) {
        String uri = params.getTextDocument().getUri();
        Position position = params.getPosition();

        LogoDocument document = parsedDocuments.get(uri);

        Location location = definitionProvider.findDefinition(
                document,
                position.getLine(),
                position.getCharacter()
        );

        if (location == null) {
            return CompletableFuture.completedFuture(Either.forLeft(Collections.emptyList()));
        }

        return CompletableFuture.completedFuture(Either.forLeft(List.of(location)));
    }

    @Override
    public CompletableFuture<SemanticTokens> semanticTokensFull(SemanticTokensParams params) {
        String uri = params.getTextDocument().getUri();
        LogoDocument document = parsedDocuments.get(uri);

        if (document == null) {
            return CompletableFuture.completedFuture(new SemanticTokens(Collections.emptyList()));
        }

        SemanticTokens semanticTokens = semanticTokensProvider.getSemanticTokens(document.getTokens());

        return CompletableFuture.completedFuture(semanticTokens);
    }

    @Override
    public CompletableFuture<Either<List<CompletionItem>, CompletionList>> completion(
            CompletionParams params
    ) {
        String uri = params.getTextDocument().getUri();
        Position position = params.getPosition();

        LogoDocument document = parsedDocuments.get(uri);

        List<CompletionItem> completions = completionProvider.getCompletions(
                document,
                position.getLine(),
                position.getCharacter()
        );

        return CompletableFuture.completedFuture(Either.forLeft(completions));
    }

    private void updateDocument(String uri, String text) {
        documentTexts.put(uri, text);

        LogoDocument document = parser.parse(uri, text);
        parsedDocuments.put(uri, document);

        publishDiagnostics(document);
    }

    private void publishDiagnostics(LogoDocument document) {
        if (client == null || document == null) {
            return;
        }

        List<Diagnostic> diagnostics = diagnosticsProvider.getDiagnostics(document);

        PublishDiagnosticsParams params = new PublishDiagnosticsParams(
                document.getUri(),
                diagnostics
        );

        client.publishDiagnostics(params);
    }
}