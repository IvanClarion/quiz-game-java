package com.olympus.quiz.ui;

import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lightweight Java syntax highlighter rendering numbered, color-coded Java snippets
 * into a crisp JavaFX TextFlow — essential for Level 3 Output Tracing readability.
 */
public final class SyntaxHighlighter {
    private static final Set<String> KEYWORDS = Set.of(
            "abstract", "boolean", "break", "byte", "case", "catch", "char", "class",
            "continue", "default", "do", "double", "else", "enum", "extends", "false",
            "final", "finally", "float", "for", "if", "implements", "import", "instanceof",
            "int", "interface", "long", "new", "null", "package", "private", "protected",
            "public", "return", "short", "static", "super", "switch", "this", "throw",
            "throws", "true", "try", "void", "while"
    );

    private static final Pattern TOKEN_PATTERN = Pattern.compile(
            "(?<COMMENT>//[^\\n]*)"
                    + "|(?<STRING>\"(?:\\\\.|[^\"\\\\])*\")"
                    + "|(?<CHAR>'(?:\\\\.|[^'\\\\])*')"
                    + "|(?<NUMBER>\\b\\d+(?:\\.\\d+)?\\b)"
                    + "|(?<WORD>\\b[A-Za-z_][A-Za-z0-9_]*\\b)"
                    + "|(?<OTHER>[^A-Za-z0-9_\"'/]+|/)"
    );

    private static final Font CODE_FONT = Font.font("Consolas", FontWeight.NORMAL, 14);
    private static final Font CODE_BOLD = Font.font("Consolas", FontWeight.BOLD, 14);
    private static final Font CODE_ITALIC = Font.font("Consolas", FontPosture.ITALIC, 14);
    private static final Font LINE_NUM_FONT = Font.font("Consolas", FontWeight.NORMAL, 12);

    private SyntaxHighlighter() {}

    public static TextFlow highlight(String code) {
        TextFlow flow = new TextFlow();
        flow.setLineSpacing(3.0);
        flow.getStyleClass().addAll("code-scroll", "code-scroll-accent");

        String[] lines = code.split("\\R", -1);
        for (int i = 0; i < lines.length; i++) {
            Text lineNo = new Text(String.format("%2d │ ", i + 1));
            lineNo.setFont(LINE_NUM_FONT);
            lineNo.setFill(Color.web("#695E85"));
            flow.getChildren().add(lineNo);

            highlightLine(flow, lines[i]);

            if (i < lines.length - 1) {
                flow.getChildren().add(new Text("\n"));
            }
        }
        return flow;
    }

    private static void highlightLine(TextFlow flow, String line) {
        Matcher m = TOKEN_PATTERN.matcher(line);
        while (m.find()) {
            String token = m.group();
            Text text = new Text(token);

            if (m.group("COMMENT") != null) {
                text.setFont(CODE_ITALIC);
                text.setFill(Color.web("#8780A4"));
            } else if (m.group("STRING") != null || m.group("CHAR") != null) {
                text.setFont(CODE_FONT);
                text.setFill(Color.web("#7AE582"));
            } else if (m.group("NUMBER") != null) {
                text.setFont(CODE_FONT);
                text.setFill(Color.web("#FF9E64"));
            } else if (m.group("WORD") != null) {
                if (KEYWORDS.contains(token)) {
                    text.setFont(CODE_BOLD);
                    text.setFill(Color.web("#F5C85B"));
                } else if (Character.isUpperCase(token.charAt(0))) {
                    text.setFont(CODE_FONT);
                    text.setFill(Color.web("#66D9F2"));
                } else {
                    text.setFont(CODE_FONT);
                    text.setFill(Color.web("#F2ECE1"));
                }
            } else {
                text.setFont(CODE_FONT);
                text.setFill(Color.web("#C7BCD9"));
            }
            flow.getChildren().add(text);
        }
    }
}
