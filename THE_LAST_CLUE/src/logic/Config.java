package logic;

public final class Config {
    private Config() { }
    /** Score model (max 100): 50 for the right culprit + 30 for evidence + 4 per question (max 5 counted). */
    public static final int POINTS_CORRECT = 50;
    public static final int POINTS_EVIDENCE = 30;
    public static final int POINTS_PER_QUESTION = 4;
    public static final int MAX_SCORED_QUESTIONS = 5;
    public static final int HINT_PENALTY = 5;
    public static final int MAX_HINTS = 3;
}
