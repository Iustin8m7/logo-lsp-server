# LOGO LSP Server

This project implements a lightweight Language Server Protocol server for the LOGO programming language.

The server is written in Java and uses [LSP4J](https://github.com/eclipse-lsp4j/lsp4j) to communicate with generic LSP clients through standard input and standard output.

The implementation focuses on a practical subset of LOGO and supports:

- syntax highlighting through semantic tokens
- go-to-declaration for procedure references
- go-to-declaration for variable references
- diagnostics for common LOGO mistakes
- completion suggestions for keywords, built-in commands, procedures, and variables

## Supported LOGO Features

The server recognizes the following LOGO constructs:

- procedure declarations using `to ... end`
- procedure parameters such as `:size`
- variable creation using `make "name value`
- variable references such as `:name`
- built-in turtle commands such as `forward`, `right`, `left`, `penup`, `pendown`
- comments starting with `;`
- numbers, strings, operators, and brackets

Example:

```logo
to square :size
  repeat 4 [
    forward :size
    right 90
  ]
end

make "angle 90
square 100
right :angle
```

In this example:

- `square` is a user-defined procedure
- `:size` is a procedure parameter
- `make "angle 90` creates a variable named `angle`
- `square 100` is a procedure call
- `:angle` is a variable reference

## Implemented LSP Features

### Syntax Highlighting

Syntax highlighting is implemented using LSP semantic tokens.

The server classifies LOGO tokens into semantic categories such as:

- `keyword`
- `function`
- `variable`
- `string`
- `number`
- `comment`
- `operator`

For example:

```logo
to square :size
```

is classified as:

```text
to      -> keyword
square  -> function
:size   -> variable
```

The language server only sends semantic token information. The actual colors are decided by the LSP client or IDE theme.

### Go-to-Declaration for Procedures

The server supports go-to-declaration for procedure calls.

Example:

```logo
to square :size
  forward :size
end

square 100
```

When the user invokes go-to-declaration on `square` in `square 100`, the server resolves it to the procedure declaration:

```logo
to square :size
```

This is implemented by storing procedure declarations in the parsed document model and resolving identifiers against that procedure table.

### Go-to-Declaration for Variables

The server also supports go-to-declaration for variables.

Example with procedure parameters:

```logo
to square :size
  forward :size
end
```

When go-to-declaration is used on `:size` inside the procedure body, the server navigates to the parameter declaration in the procedure header.

Example with variables created using `make`:

```logo
make "angle 90
right :angle
```

When go-to-declaration is used on `:angle`, the server navigates to the variable declaration:

```logo
make "angle 90
```

The implementation distinguishes between:

- procedure parameters
- local variables created inside procedures
- global variables created outside procedures

### Diagnostics

Diagnostics are implemented as an additional useful LSP feature.

The server reports common LOGO mistakes, including:

- missing procedure name after `to`
- missing `end` for a procedure
- `end` without a matching `to`
- duplicate procedure declarations
- unknown variables
- unknown procedure calls
- invalid `make` usage

Example:

```logo
to square :size
  forward :length
end
```

The server reports:

```text
Unknown variable ':length'.
```

Another example:

```logo
to square :size
  forward :size
```

The server reports:

```text
Missing END for procedure 'square'.
```

Diagnostics are published automatically when a document is opened, changed, saved, or closed.

### Completion

Completion is also implemented as an additional LSP feature.

The server suggests:

- LOGO keywords, such as `to`, `end`, `repeat`, `make`
- built-in commands, such as `forward`, `right`, `left`, `penup`, `pendown`
- user-defined procedures
- variables available in the current scope

Example:

```logo
to square :size
  fo
end
```

The client may suggest:

```text
forward
```

Example:

```logo
to square :size
  forward :
end
```

The client may suggest:

```text
:size
```

## Requirements

The project requires:

- Java 21
- Gradle Wrapper

Gradle does not need to be installed separately because the project includes the Gradle Wrapper files:

```text
gradlew
gradlew.bat
gradle/
```

To check the Java version:

```bash
java -version
```

The project is configured to use Java 21 through the Gradle toolchain.

## Build

From the project root, run:

```bash
./gradlew clean build
```

On Windows:

```bash
gradlew.bat clean build
```

This command:

- compiles the Java source code
- compiles the tests
- runs the unit tests
- creates the build output

A successful build should end with:

```text
BUILD SUCCESSFUL
```

## Run

The server communicates over standard input and standard output.

Run it with:

```bash
./gradlew run
```

On Windows:

```bash
gradlew.bat run
```

When started manually, the server does not print a normal startup message. This is expected because LSP messages are exchanged over standard input and standard output.

Printing regular text to standard output could break the LSP communication.

To stop the server manually, press:

```text
Ctrl + C
```

## Create a Runnable Distribution

To generate a runnable distribution, run:

```bash
./gradlew installDist
```

This creates the distribution folder:

```text
build/install/logo-lsp-server/
```

The executable script is generated at:

```text
build/install/logo-lsp-server/bin/logo-lsp-server
```

On Windows, the generated script is:

```text
build/install/logo-lsp-server/bin/logo-lsp-server.bat
```

This script is useful when configuring the server in an external LSP client.

## Connect to an LSP Client

The project does not include a custom LSP client.

Any generic LSP client that can start a language server over standard input and standard output can be used.

One possible client is LSP4IJ for IntelliJ IDEA.

### Example Setup with LSP4IJ

First, build the distribution:

```bash
./gradlew installDist
```

Then open IntelliJ IDEA and install the LSP4IJ plugin if it is not already installed.

After that, configure a new language server.

A typical configuration should include:

```text
Language ID: logo
File extension: .logo
Server command: /absolute/path/to/logo-lsp-server/build/install/logo-lsp-server/bin/logo-lsp-server
```

On Windows, the server command should point to:

```text
C:\absolute\path\to\logo-lsp-server\build\install\logo-lsp-server\bin\logo-lsp-server.bat
```

Then open a `.logo` file, for example:

```text
examples/square.logo
```

The LSP client should be able to request:

- semantic tokens
- diagnostics
- completion
- go-to-declaration

## Project Layout

```text
logo-lsp-server/
├── build.gradle
├── settings.gradle
├── README.md
├── examples/
│   └── square.logo
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/example/logolsp/
│   │           ├── Main.java
│   │           ├── LogoLanguageServer.java
│   │           ├── LogoTextDocumentService.java
│   │           ├── LogoWorkspaceService.java
│   │           ├── features/
│   │           │   ├── CompletionProvider.java
│   │           │   ├── DefinitionProvider.java
│   │           │   ├── DiagnosticsProvider.java
│   │           │   └── SemanticTokensProvider.java
│   │           ├── lexer/
│   │           │   ├── LogoLexer.java
│   │           │   ├── LogoToken.java
│   │           │   └── LogoTokenType.java
│   │           └── parser/
│   │               ├── LogoDocument.java
│   │               ├── LogoParser.java
│   │               ├── ProcedureSymbol.java
│   │               └── VariableSymbol.java
│   └── test/
│       └── java/
│           └── com/example/logolsp/
│               ├── LogoLexerTest.java
│               └── LogoParserTest.java
```

## Architecture Overview

The implementation is split into four main layers:

```text
Lexer -> Parser -> Feature Providers -> LSP Protocol Layer
```

This separation keeps the project easier to understand, test, and explain.

## Lexer Layer

Package:

```text
com.example.logolsp.lexer
```

Main classes:

- `LogoLexer`
- `LogoToken`
- `LogoTokenType`

The lexer transforms raw LOGO source code into a list of tokens.

For example:

```logo
to square :size
```

becomes:

```text
KEYWORD(to)
IDENTIFIER(square)
VARIABLE(:size)
```

The lexer recognizes:

- keywords
- built-in commands
- identifiers
- variables
- strings
- numbers
- comments
- operators
- brackets
- unknown characters

This layer does not depend on the LSP protocol.

## Parser Layer

Package:

```text
com.example.logolsp.parser
```

Main classes:

- `LogoParser`
- `LogoDocument`
- `ProcedureSymbol`
- `VariableSymbol`

The parser receives tokens from the lexer and builds a semantic representation of the document.

The main output is a `LogoDocument`.

A `LogoDocument` contains:

- the original document URI
- the source text
- the token list
- declared procedures
- global variables
- diagnostics

The parser detects procedure declarations such as:

```logo
to square :size
  forward :size
end
```

It stores `square` as a `ProcedureSymbol` and `size` as a parameter represented by `VariableSymbol`.

The parser also handles variables created with `make`:

```logo
make "angle 90
```

This is stored as a variable declaration named `angle`.

## Feature Provider Layer

Package:

```text
com.example.logolsp.features
```

Main classes:

- `SemanticTokensProvider`
- `DefinitionProvider`
- `DiagnosticsProvider`
- `CompletionProvider`

Each provider implements one editor feature.

### SemanticTokensProvider

Converts LOGO tokens into LSP semantic token data.

This powers syntax highlighting in the client.

### DefinitionProvider

Resolves references to declarations.

It handles:

- procedure call to procedure declaration
- variable reference to parameter declaration
- variable reference to local or global `make` declaration

### DiagnosticsProvider

Returns diagnostics generated by the parser.

This keeps diagnostics logic separated from the LSP transport logic.

### CompletionProvider

Builds completion suggestions from:

- static LOGO keywords
- static built-in commands
- parsed user-defined procedures
- parsed variables available in scope

## LSP Protocol Layer

Package:

```text
com.example.logolsp
```

Main classes:

- `Main`
- `LogoLanguageServer`
- `LogoTextDocumentService`
- `LogoWorkspaceService`

### Main

Starts the language server over standard input and standard output using LSP4J.

It creates a `LogoLanguageServer`, connects it to the client proxy, and starts listening for JSON-RPC messages.

### LogoLanguageServer

Declares the server capabilities during initialization.

The server advertises support for:

- full text document synchronization
- definition provider
- completion provider
- semantic tokens provider

Diagnostics are sent using `publishDiagnostics`.

### LogoTextDocumentService

Handles text document events and LSP requests.

It supports:

- `didOpen`
- `didChange`
- `didClose`
- `didSave`
- `definition`
- `semanticTokensFull`
- `completion`

When a document is opened or changed, this service:

1. stores the latest document text
2. parses the document
3. stores the parsed result
4. publishes diagnostics to the client

### LogoWorkspaceService

Provides the minimal workspace service required by LSP4J.

The current implementation does not need workspace-specific behavior, so the methods are intentionally empty.

## Design Decisions

### Full Document Synchronization

The server uses full text document synchronization:

```text
TextDocumentSyncKind.Full
```

This means the client sends the full document content after changes.

This is simpler than incremental synchronization and is acceptable for this assignment because LOGO source files are usually small.

### Simple In-Memory Document Store

The server keeps documents in memory using maps keyed by document URI.

This allows fast access to the latest parsed version of each opened document.

### Permissive LOGO Interpretation

Since LOGO has multiple dialects and does not have one strict universal semantics, the parser is intentionally permissive.

The goal is to provide useful editor assistance without rejecting valid LOGO code too aggressively.

### Clear Layer Separation

The lexer and parser are independent from LSP4J.

This makes the core language logic easier to test and easier to explain during the interview.

## Testing

The project includes unit tests for the lexer and parser.

Run tests with:

```bash
./gradlew test
```

The tests cover:

- tokenizing a procedure declaration
- tokenizing built-in commands
- tokenizing comments
- parsing procedures
- parsing parameters
- detecting missing `end`
- detecting unknown variables
- parsing variables created with `make`

The full build command also runs the tests:

```bash
./gradlew clean build
```

## Limitations

This project implements a practical subset of LOGO and does not attempt to cover every dialect or every advanced language feature.

Current limitations include:

- no complete LOGO interpreter
- no turtle graphics execution
- no cross-file procedure resolution
- no incremental document synchronization
- no advanced type checking
- no full grammar-based parser

These limitations are acceptable for this assignment because the focus is on implementing an LSP server, not a complete LOGO runtime.

## Future Improvements

Possible future improvements include:

- support for cross-file symbols
- document symbols outline
- hover information
- rename symbol
- references provider
- incremental parsing
- more complete LOGO grammar support
- configurable built-in command list
- better diagnostics for malformed expressions

## Summary

This project provides a functional LOGO language server with the required assignment features and additional editor support.

Implemented features include:

- syntax highlighting
- go-to-declaration for procedures
- go-to-declaration for variables
- diagnostics
- completion
