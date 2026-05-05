package com.example.logolsp;

import com.example.logolsp.features.SemanticTokensProvider;
import org.eclipse.lsp4j.CompletionOptions;
import org.eclipse.lsp4j.InitializeParams;
import org.eclipse.lsp4j.InitializeResult;
import org.eclipse.lsp4j.SemanticTokensLegend;
import org.eclipse.lsp4j.SemanticTokensWithRegistrationOptions;
import org.eclipse.lsp4j.ServerCapabilities;
import org.eclipse.lsp4j.TextDocumentSyncKind;
import org.eclipse.lsp4j.services.LanguageClient;
import org.eclipse.lsp4j.services.LanguageClientAware;
import org.eclipse.lsp4j.services.LanguageServer;
import org.eclipse.lsp4j.services.TextDocumentService;
import org.eclipse.lsp4j.services.WorkspaceService;
import org.eclipse.lsp4j.jsonrpc.messages.Either;

import java.util.Collections;
import java.util.concurrent.CompletableFuture;

public class LogoLanguageServer implements LanguageServer, LanguageClientAware {
    private final LogoTextDocumentService textDocumentService;
    private final LogoWorkspaceService workspaceService;

    private LanguageClient client;
    private int errorCode = 1;

    public LogoLanguageServer() {
        this.textDocumentService = new LogoTextDocumentService();
        this.workspaceService = new LogoWorkspaceService();
    }

    @Override
    public CompletableFuture<InitializeResult> initialize(InitializeParams params) {
        ServerCapabilities capabilities = new ServerCapabilities();

        capabilities.setTextDocumentSync(Either.forLeft(TextDocumentSyncKind.Full));

        capabilities.setDefinitionProvider(Either.forLeft(true));

        CompletionOptions completionOptions = new CompletionOptions();
        completionOptions.setResolveProvider(false);
        capabilities.setCompletionProvider(completionOptions);

        SemanticTokensWithRegistrationOptions semanticTokensOptions =
                new SemanticTokensWithRegistrationOptions();

        semanticTokensOptions.setLegend(new SemanticTokensLegend(
                SemanticTokensProvider.TOKEN_TYPES,
                Collections.emptyList()
        ));

        semanticTokensOptions.setFull(true);
        semanticTokensOptions.setRange(false);

        capabilities.setSemanticTokensProvider(semanticTokensOptions);

        InitializeResult result = new InitializeResult();
        result.setCapabilities(capabilities);

        return CompletableFuture.completedFuture(result);
    }

    @Override
    public CompletableFuture<Object> shutdown() {
        errorCode = 0;
        return CompletableFuture.completedFuture(null);
    }

    @Override
    public void exit() {
        System.exit(errorCode);
    }

    @Override
    public TextDocumentService getTextDocumentService() {
        return textDocumentService;
    }

    @Override
    public WorkspaceService getWorkspaceService() {
        return workspaceService;
    }

    @Override
    public void connect(LanguageClient client) {
        this.client = client;
        this.textDocumentService.setClient(client);
    }

    public LanguageClient getClient() {
        return client;
    }
}