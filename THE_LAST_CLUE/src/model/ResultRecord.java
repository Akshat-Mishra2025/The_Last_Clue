package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ResultRecord {
    private final int id;
    private final String detective, caseTitle, playedAt;
    private final int score;
    private final boolean solved;

    public ResultRecord(int id, String detective, String caseTitle, int score, boolean solved, String playedAt) {
        this.id = id; this.detective = detective; this.caseTitle = caseTitle;
        this.score = score; this.solved = solved; this.playedAt = playedAt;
    }

    /** New result (no id yet, time = now). */
    public ResultRecord(String detective, String caseTitle, int score, boolean solved) {
        this(0, detective, caseTitle, score, solved,
             LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
    }

    public int getId() { return id; }
    public String getDetective() { return detective; }
    public String getCaseTitle() { return caseTitle; }
    public int getScore() { return score; }
    public boolean isSolved() { return solved; }
    public String getPlayedAt() { return playedAt; }
}
