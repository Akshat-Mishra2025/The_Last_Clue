package data;

import java.util.List;
import model.Case;
import model.ResultRecord;

/** Everything the game needs from storage: where results go, which cases exist, and a label for the screen. */
public class Storage {
    private final Repository<ResultRecord> results;
    private final List<Case> cases;
    private final String label;

    public Storage(Repository<ResultRecord> results, List<Case> cases, String label) {
        this.results = results; this.cases = cases; this.label = label;
    }

    public Repository<ResultRecord> getResults() { return results; }
    public List<Case> getCases() { return cases; }
    public String getLabel() { return label; }
}
