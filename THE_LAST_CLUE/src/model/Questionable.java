package model;

import java.util.List;

/** Anyone the detective can question. */
public interface Questionable {
    String getName();
    List<String> getQuestions();
    String answer(String question);
}
