package model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public abstract class Interviewee extends Person implements Questionable {
    private final Map<String, String> answers = new LinkedHashMap<>();

    protected Interviewee(String name) { super(name); }

    public void ask(String question, String answer) { answers.put(question, answer); }
    @Override public List<String> getQuestions() { return new ArrayList<>(answers.keySet()); }
    @Override public String answer(String question) { return answers.get(question); }
}
