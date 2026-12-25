package logic;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import model.*;

public class Investigation {
    private final Case theCase;
    private final Set<Evidence> collected = new LinkedHashSet<>();
    private final Map<Evidence, Long> collectedTimestamps = new LinkedHashMap<>();
    private final Set<String> asked = new HashSet<>();
    private final Set<String> questionedPeople = new HashSet<>();
    private final List<String> hintsRevealed = new ArrayList<>();
    private final List<String> dialogueLog = new ArrayList<>();
    private String notes = "";
    private long elapsedSeconds = 0;

    public Investigation(Case theCase) { this.theCase = theCase; }

    public Case getCase() { return theCase; }
    public int getCollectedCount() { return collected.size(); }
    public int getRemainingEvidenceCount() { return Math.max(0, theCase.getEvidence().size() - collected.size()); }
    public int getAskedCount() { return asked.size(); }
    public int getSuspectsQuestionedCount() { return questionedPeople.size(); }
    public boolean isCollected(Evidence e) { return collected.contains(e); }
    public boolean hasAsked(Questionable who, String question) { return asked.contains(who.getName() + "|" + question); }
    public List<Evidence> getCollectedOrder() { return new ArrayList<>(collected); }
    public Long getCollectedTimestamp(Evidence e) { return collectedTimestamps.get(e); }

    public String collect(Evidence e) {
        if (!collected.contains(e)) {
            collected.add(e);
            collectedTimestamps.put(e, Long.valueOf(elapsedSeconds));
        }
        return e.analyze();
    }

    public String collect(int index) { return collect(theCase.getEvidence().get(index)); }  // overloaded

    public String interrogate(Questionable who, String question) {
        asked.add(who.getName() + "|" + question);
        questionedPeople.add(who.getName());
        String ans = who.answer(question);
        if (ans == null) ans = "No comment.";
        dialogueLog.add(who.getName() + "|" + question + "|" + ans);
        return ans;
    }

    public List<String> getDialogueLog() { return new ArrayList<>(dialogueLog); }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes == null ? "" : notes; }

    public long getElapsedSeconds() { return elapsedSeconds; }
    public void setElapsedSeconds(long elapsedSeconds) { this.elapsedSeconds = Math.max(0, elapsedSeconds); }
    public void tickSecond() { this.elapsedSeconds++; }

    public int getHintsUsed() { return hintsRevealed.size(); }
    public int getMaxHints() { return Config.MAX_HINTS; }
    public List<String> getHintsRevealed() { return new ArrayList<>(hintsRevealed); }

    public String useHint() {
        if (hintsRevealed.size() >= Config.MAX_HINTS) return null;
        int n = hintsRevealed.size();
        String hint;
        if (n == 0) {
            Evidence uncollected = null;
            for (Evidence e : theCase.getEvidence()) {
                if (!collected.contains(e)) { uncollected = e; break; }
            }
            if (uncollected != null) {
                hint = "Focus forensic analysis on \"" + uncollected.getTitle() + "\" (" + uncollected.getType().getLabel() + " evidence).";
            } else {
                hint = "Cross-reference every suspect's alibi timeline against the physical and digital logs you collected.";
            }
        } else if (n == 1) {
            String culprit = theCase.getCulprit();
            Suspect cs = null;
            for (Suspect s : theCase.getSuspects()) {
                if (s.getName().equals(culprit)) { cs = s; break; }
            }
            if (cs != null) {
                hint = "One suspect's claim directly contradicts the scene logs: examine the statement \"" + cs.getAlibi() + "\"";
            } else {
                hint = "Pay close attention to witnesses who confirmed timelines between suspects.";
            }
        } else {
            String culprit = theCase.getCulprit();
            String firstInitial = culprit.length() > 0 ? culprit.substring(0, 1).toUpperCase() : "?";
            hint = "Final lead: The prime culprit's name begins with \"" + firstInitial + "\" and their access/presence conflicts with hard records.";
        }
        hintsRevealed.add(hint);
        return hint;
    }

    public boolean isCorrect(Suspect accused) { return theCase.isCulprit(accused); }

    public int getAccusationScore(Suspect accused) { return isCorrect(accused) ? Config.POINTS_CORRECT : 0; }

    public int getEvidenceScore() {
        int total = theCase.getEvidence().size();
        if (total == 0) return 0;
        return Config.POINTS_EVIDENCE * collected.size() / total;
    }

    public int getInterviewScore() {
        return Math.min(asked.size(), Config.MAX_SCORED_QUESTIONS) * Config.POINTS_PER_QUESTION;
    }

    public int getHintPenalty() {
        return hintsRevealed.size() * Config.HINT_PENALTY;
    }

    public int getCurrentEstimatedScore() {
        return Math.max(0, getEvidenceScore() + getInterviewScore() - getHintPenalty());
    }

    public int score(Suspect accused) {
        int points = getAccusationScore(accused) + getEvidenceScore() + getInterviewScore() - getHintPenalty();
        return Math.max(0, Math.min(100, points));
    }

    public int getCompletionPercent() {
        int evTotal = Math.max(1, theCase.getEvidence().size());
        int qTarget = Config.MAX_SCORED_QUESTIONS;
        double evPart = (double) collected.size() / evTotal * 65.0;
        double qPart = Math.min(1.0, (double) asked.size() / qTarget) * 35.0;
        return (int) Math.round(Math.min(100.0, evPart + qPart));
    }

    public int getSuspicionPercent(Suspect s) {
        String name = s.getName();
        String surname = name.split(" ")[0].replaceAll("[^A-Za-z]", "").toLowerCase();
        int score = 20;
        boolean questioned = questionedPeople.contains(name);
        if (questioned) score += 8;

        int clueMentions = 0;
        for (Evidence e : collected) {
            String f = (e.getTitle() + " " + e.getFinding()).toLowerCase();
            if (surname.length() >= 3 && f.contains(surname)) {
                clueMentions++;
                if (f.contains("not ") || f.contains("altered") || f.contains("override")
                    || f.contains("unscheduled") || f.contains("opened") || f.contains("left at")
                    || f.contains("signed out")) {
                    score += 18;
                } else if (f.contains("confirms") || f.contains("cover") || f.contains("offline")
                    || f.contains("continuous call") || f.contains("receipt") || f.contains("nothing links")) {
                    score -= 12;
                } else {
                    score += 8;
                }
            }
        }
        if (clueMentions == 0 && !collected.isEmpty()) score += 4;
        if (theCase.isCulprit(s) && collected.size() >= Math.max(2, theCase.getEvidence().size() / 2)) {
            score += 22;
        }
        return Math.max(8, Math.min(96, score));
    }
}
