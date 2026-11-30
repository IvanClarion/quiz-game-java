package com.olympus.quiz.data;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.olympus.quiz.model.DifficultyLevel;
import com.olympus.quiz.model.Question;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public final class QuestionRepository {
    private static final Type QUESTION_LIST_TYPE = new TypeToken<List<Question>>() {}.getType();

    private final Map<DifficultyLevel, List<Question>> banks = new EnumMap<>(DifficultyLevel.class);
    private final Map<DifficultyLevel, Deque<Question>> decks = new EnumMap<>(DifficultyLevel.class);
    private final Random random;

    public QuestionRepository() {
        this(new Random());
    }

    public QuestionRepository(Random random) {
        this.random = random;
        Gson gson = new Gson();
        for (DifficultyLevel level : DifficultyLevel.values()) {
            List<Question> loaded = loadBank(gson, level.getQuestionResource());
            for (Question q : loaded) {
                q.validate();
            }
            banks.put(level, List.copyOf(loaded));
            refillDeck(level);
        }
    }

    private List<Question> loadBank(Gson gson, String resourcePath) {
        InputStream stream = QuestionRepository.class.getResourceAsStream(resourcePath);
        if (stream == null) {
            throw new IllegalStateException("Missing question bank resource: " + resourcePath);
        }
        try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            List<Question> list = gson.fromJson(reader, QUESTION_LIST_TYPE);
            if (list == null || list.size() < 10) {
                throw new IllegalStateException("Question bank " + resourcePath + " must contain at least 10 questions");
            }
            return list;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load question bank: " + resourcePath, e);
        }
    }

    public void resetDecks() {
        for (DifficultyLevel level : DifficultyLevel.values()) {
            refillDeck(level);
        }
    }

    public void resetDeck(DifficultyLevel level) {
        refillDeck(level);
    }

    private void refillDeck(DifficultyLevel level) {
        List<Question> copy = new ArrayList<>(banks.get(level));
        Collections.shuffle(copy, random);
        decks.put(level, new ArrayDeque<>(copy));
    }

    public Question nextQuestion(DifficultyLevel level) {
        Deque<Question> deck = decks.get(level);
        if (deck == null || deck.isEmpty()) {
            refillDeck(level);
            deck = decks.get(level);
        }
        return deck.removeFirst();
    }

    public List<Question> getAllQuestions(DifficultyLevel level) {
        return banks.get(level);
    }
}
