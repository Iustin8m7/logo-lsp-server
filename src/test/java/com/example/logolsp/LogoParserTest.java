package com.example.logolsp;

import com.example.logolsp.parser.LogoDocument;
import com.example.logolsp.parser.LogoParser;
import com.example.logolsp.parser.ProcedureSymbol;
import com.example.logolsp.parser.VariableSymbol;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LogoParserTest {
    @Test
    void shouldParseProcedureWithParameter() {
        LogoParser parser = new LogoParser();

        String text = """
                to square :size
                  repeat 4 [
                    forward :size
                    right 90
                  ]
                end
                """;

        LogoDocument document = parser.parse("file:///test.logo", text);

        ProcedureSymbol procedure = document.findProcedure("square");

        assertNotNull(procedure);
        assertEquals("square", procedure.getName());
        assertEquals(1, procedure.getParameters().size());

        VariableSymbol parameter = procedure.findVariable("size");

        assertNotNull(parameter);
        assertEquals("size", parameter.getName());
        assertTrue(parameter.isParameter());
    }

    @Test
    void shouldReportMissingEndDiagnostic() {
        LogoParser parser = new LogoParser();

        String text = """
                to square :size
                  forward :size
                """;

        LogoDocument document = parser.parse("file:///test.logo", text);

        assertEquals(1, document.getDiagnostics().size());
        assertEquals(
                "Missing END for procedure 'square'.",
                document.getDiagnostics().get(0).getMessage()
        );
    }

    @Test
    void shouldReportUnknownVariableDiagnostic() {
        LogoParser parser = new LogoParser();

        String text = """
                to square :size
                  forward :length
                end
                """;

        LogoDocument document = parser.parse("file:///test.logo", text);

        assertEquals(1, document.getDiagnostics().size());
        assertEquals(
                "Unknown variable ':length'.",
                document.getDiagnostics().get(0).getMessage()
        );
    }

    @Test
    void shouldParseGlobalVariableCreatedWithMake() {
        LogoParser parser = new LogoParser();

        String text = """
                make "angle 90
                right :angle
                """;

        LogoDocument document = parser.parse("file:///test.logo", text);

        VariableSymbol globalVariable = document.findGlobalVariable("angle");

        assertNotNull(globalVariable);
        assertEquals("angle", globalVariable.getName());
        assertTrue(globalVariable.isGlobal());
        assertTrue(document.getDiagnostics().isEmpty());
    }
}