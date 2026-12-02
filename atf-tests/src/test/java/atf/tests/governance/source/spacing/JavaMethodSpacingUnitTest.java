package atf.tests.governance.source.spacing;

import atf.testkit.AtfUnitTest;
import atf.tests.jvm.JavaMethodSpacing;
import atf.tests.jvm.JavaSourceParser;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfUnitTest
class JavaMethodSpacingUnitTest {
    @Test
    void methodsAndConstructorsAreSeparatedInEveryTypeOfClass() {
        for (String source : List.of("class C { C() {} void next() {} }",
                "interface C { void first(); void next(); }",
                "record C(int value) { C {} int next() { return value; } }",
                "class C { class Inner { void first() {} void next() {} } }",
                "class C { Object value = new Object() { void first() {} void next() {} }; }",
                "enum C { ONE { void first() {} void next() {} }; }")) {
            assertEquals(1, JavaMethodSpacing.inspect(source).size(), source);
        }
    }

    @Test
    void commentsAndAnnotationsDoNotReplaceARealBlankLine() {
        for (String gap : List.of("\n", "\n /** owner */\n ", " // previous owner\n ",
                "\n /* a comment\n\n with whitespace */\n ", "\n @Deprecated\n ", "\n /** owner */\n\n ")) {
            assertEquals(1, JavaMethodSpacing.inspect("class C {\n void first() {}" + gap
                    + "void next() {}\n}").size(), gap);
        }
    }

    @Test
    void blankLinesAreAcceptedWithAllLineEndingsBeforeCommentsAndAnnotations() {
        for (String newline : List.of("\n", "\r\n", "\r")) {
            String source = "class C {" + newline + " void first() {}" + newline + " \t" + newline
                    + " /** next owner */" + newline + " @Deprecated void next() {}" + newline + "}";
            assertEquals(List.of(), JavaMethodSpacing.inspect(source));
        }
    }

    @Test
    void bodiesLambdasAndExamplesCannotInventSiblingDeclarations() {
        String source = "class C {\n void first() { String s = \"\"\"\n"
                + "void fake() {} void other() {}\n\"\"\"; Runnable r = () -> {}; }\n\n"
                + " void next() { /* void fake() {} */ if (true) {} }\n}";
        assertEquals(List.of(), JavaMethodSpacing.inspect(source));
        assertEquals(List.of(), JavaMethodSpacing.inspect("class C { void first() {} int field; void next() {} }"));
    }

    @Test
    void repairOffsetsPreserveCommentsAnnotationsUnicodeAndSourceContent() {
        String source = "class C {\n String name = \"♠😀\";\n void first() {}\n /** next owner */\n"
                + " @Deprecated\n void next() {}\n void last() {}\n}";
        var findings = JavaMethodSpacing.inspect(source);
        assertEquals(2, findings.size());
        assertEquals(5, findings.getFirst().line());
        String repaired = source;
        for (var finding : findings.reversed()) {
            int offset = finding.insertionOffset();
            repaired = repaired.substring(0, offset) + "\n" + repaired.substring(offset);
        }
        assertEquals(List.of(), JavaMethodSpacing.inspect(repaired));
        try (var parser = new JavaSourceParser()) {
            assertEquals(parser.parse(source).toString(), parser.parse(repaired).toString());
        }
    }

    @Test
    void malformedSourceAndClosedParserFailInsteadOfProducingAnEmptySuccess() {
        var failure = assertThrows(IllegalArgumentException.class,
                () -> JavaMethodSpacing.inspect("class C { void broken( }"));
        assertTrue(failure.getMessage().contains("GOV-JAVA-SYNTAX"));
        var parser = new JavaSourceParser();
        parser.close();
        assertThrows(IllegalStateException.class, () -> parser.parseSource("class C {}"));
    }
}
