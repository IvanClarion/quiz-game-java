package com.olympus.quiz;

import com.olympus.quiz.data.QuestionRepository;
import com.olympus.quiz.model.DifficultyLevel;
import com.olympus.quiz.model.Question;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class QuestionBankTest {

    @Test
    void allThreeBanksLoadWithValidMultipleChoiceSchema() {
        QuestionRepository repo = new QuestionRepository(new Random(42));
        Set<String> seenIds = new HashSet<>();

        for (DifficultyLevel level : DifficultyLevel.values()) {
            List<Question> bank = repo.getAllQuestions(level);
            assertTrue(bank.size() >= 15, "Expected at least 15 questions for " + level);

            for (Question q : bank) {
                assertTrue(seenIds.add(q.getId()), "Duplicate question ID: " + q.getId());
                assertTrue(q.getChoices().size() >= 2 && q.getChoices().size() <= Question.MAX_CHOICES,
                        "Choices must be <= 4 for " + q.getId());
                assertTrue(q.getCorrectIndex() >= 0 && q.getCorrectIndex() < q.getChoices().size(),
                        "Valid correctIndex for " + q.getId());
                if (level == DifficultyLevel.HARD) {
                    assertTrue(q.hasCodeSnippet(), "Level 3 tracing question must include codeSnippet: " + q.getId());
                }
            }
        }
    }

    @Test
    void verifiesActualJvmOutputOfEveryLevelThreeTracingQuestion() {
        QuestionRepository repo = new QuestionRepository(new Random(7));
        Map<String, String> actualOutputs = new HashMap<>();

        // L3-01
        {
            int a = 3, b = 4;
            actualOutputs.put("L3-01", String.valueOf(a + b + "5" + a + b));
        }
        // L3-02
        {
            int x = 5;
            int y = x++ + ++x;
            actualOutputs.put("L3-02", x + " " + y);
        }
        // L3-03
        {
            int sum = 0;
            for (int i = 1; i <= 6; i++) {
                if (i % 2 == 0) continue;
                if (i == 5) break;
                sum += i;
            }
            actualOutputs.put("L3-03", String.valueOf(sum));
        }
        // L3-04
        {
            int a = 17, b = 5;
            actualOutputs.put("L3-04", (a / b) + ":" + (a % b));
        }
        // L3-05
        {
            int[] a = {2, 4, 6};
            int[] b = a;
            b[1] = 10;
            actualOutputs.put("L3-05", String.valueOf(a[1] + b[2]));
        }
        // L3-06
        {
            int n = 4;
            boolean flag = (n > 10) && (++n > 0);
            actualOutputs.put("L3-06", flag + " " + n);
        }
        // L3-07
        {
            String s = "Zeus";
            s.toUpperCase();
            s = s.concat("!");
            actualOutputs.put("L3-07", s);
        }
        // L3-08
        {
            int k = 2;
            String out = "";
            switch (k) {
                case 1: out += "A";
                case 2: out += "B";
                case 3: out += "C"; break;
                default: out += "D";
            }
            actualOutputs.put("L3-08", out);
        }
        // L3-09
        {
            int hp = 10;
            boost(hp);
            actualOutputs.put("L3-09", String.valueOf(hp));
        }
        // L3-10
        {
            actualOutputs.put("L3-10", String.valueOf(recur(5)));
        }
        // L3-11
        {
            God g = new Athena();
            actualOutputs.put("L3-11", g.power());
        }
        // L3-12
        {
            String r = "";
            try {
                r += "T";
                int x = 1 / 0;
                r += "X" + x;
            } catch (ArithmeticException e) {
                r += "C";
            } finally {
                r += "F";
            }
            actualOutputs.put("L3-12", r);
        }
        // L3-13
        {
            int count = 0;
            for (int i = 0; i < 3; i++) {
                for (int j = i; j < 3; j++) {
                    count++;
                }
            }
            actualOutputs.put("L3-13", String.valueOf(count));
        }
        // L3-14
        {
            String word = "OLYMPUS";
            String sub = word.substring(1, 5);
            actualOutputs.put("L3-14", sub + ":" + sub.length());
        }
        // L3-15
        {
            StringBuilder sb = new StringBuilder();
            new Perseus(sb);
            actualOutputs.put("L3-15", sb.toString());
        }
        // L3-16
        {
            List<String> list = new ArrayList<>(List.of("A", "B", "C", "D"));
            list.remove(1);
            list.remove(1);
            actualOutputs.put("L3-16", list.toString());
        }
        // L3-17
        {
            int a = 8, b = 3;
            int res = (a % b == 2) ? a * 2 : b * 3;
            actualOutputs.put("L3-17", String.valueOf(res));
        }
        // L3-18
        {
            int x = 1, steps = 0;
            while (x < 20) {
                x *= 2;
                steps++;
            }
            actualOutputs.put("L3-18", x + " in " + steps);
        }

        List<Question> hardBank = repo.getAllQuestions(DifficultyLevel.HARD);
        assertEquals(actualOutputs.size(), hardBank.size(), "Every Level 3 question must be output-verified");
        for (Question q : hardBank) {
            String expected = actualOutputs.get(q.getId());
            assertNotNull(expected, "Missing runtime verification for " + q.getId());
            assertEquals(expected, q.getCorrectChoiceText(),
                    "Mismatch in Level 3 output tracing answer key for " + q.getId());
        }
    }

    @Test
    void stylesheetResourceIsAccessible() {
        assertNotNull(QuestionBankTest.class.getResource("/com/olympus/quiz/ui/olympus.css"),
                "olympus.css stylesheet must exist on classpath/module path");
    }

    private static void boost(int hp) {
        hp += 5;
    }

    private static int recur(int n) {
        if (n <= 1) return 1;
        return n + recur(n - 2);
    }

    private static class God {
        String power() { return "Mortal"; }
    }

    private static class Athena extends God {
        @Override
        String power() { return "Wisdom"; }
    }

    private static class Hero {
        Hero(StringBuilder sb) { sb.append("H"); }
    }

    private static class Perseus extends Hero {
        Perseus(StringBuilder sb) {
            super(sb);
            sb.append("P");
        }
    }
}
