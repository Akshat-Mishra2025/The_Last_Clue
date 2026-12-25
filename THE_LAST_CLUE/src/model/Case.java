package model;

import java.util.ArrayList;
import java.util.List;

public class Case {
    private final int id;
    private final String title, story, culprit;
    private final Difficulty difficulty;
    private final List<Suspect> suspects;
    private final List<Witness> witnesses;
    private final List<Evidence> evidence;

    public Case(int id, String title, String story, Difficulty difficulty, List<Suspect> suspects,
                List<Witness> witnesses, List<Evidence> evidence, String culprit) {
        this.id = id; this.title = title; this.story = story; this.difficulty = difficulty;
        this.suspects = suspects; this.witnesses = witnesses; this.evidence = evidence; this.culprit = culprit;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getStory() { return story; }
    public Difficulty getDifficulty() { return difficulty; }
    public List<Suspect> getSuspects() { return suspects; }
    public List<Evidence> getEvidence() { return evidence; }
    public List<Witness> getWitnesses() { return witnesses; }
    public String getCulprit() { return culprit; }
    public boolean isCulprit(Suspect s) { return s.getName().equals(culprit); }

    public List<Questionable> getInterviewees() {
        List<Questionable> all = new ArrayList<>(suspects);
        all.addAll(witnesses);
        return all;
    }

    @Override public String toString() { return title + "  [" + difficulty.getLabel() + "]"; }
}
