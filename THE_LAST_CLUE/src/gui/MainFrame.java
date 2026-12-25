package gui;

import data.Repository;
import data.Storage;
import java.awt.CardLayout;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import logic.Investigation;
import model.*;

public class MainFrame extends JFrame implements Navigator {
    public static final String WELCOME = "welcome", CASES = "cases", INVEST = "invest",
                               VERDICT = "verdict", HISTORY = "history";

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final Map<String, JPanel> screens = new HashMap<>();
    private final Storage storage;
    private Detective detective;
    private Investigation investigation;

    public MainFrame(Storage storage) {
        super("THE LAST CLUE");
        this.storage = storage;
        add(root);
        register(WELCOME, new WelcomePanel(this));
        register(CASES, new CasePanel(this));
        register(INVEST, new InvestigationPanel(this));
        register(VERDICT, new VerdictPanel(this));
        register(HISTORY, new HistoryPanel(this));
        setSize(900, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        show(WELCOME);
    }

    private void register(String name, JPanel panel) { screens.put(name, panel); root.add(panel, name); }

    @Override public void show(String name) {
        JPanel p = screens.get(name);
        if (p instanceof Refreshable) ((Refreshable) p).onShow();
        cards.show(root, name);
    }

    public void login(String name) { detective = new Detective(name); show(CASES); }
    public void startCase(Case c) { investigation = new Investigation(c); show(INVEST); }

    public Detective getDetective() { return detective; }
    public Investigation getInvestigation() { return investigation; }
    public Repository<ResultRecord> getRepository() { return storage.getResults(); }
    public Storage getStorage() { return storage; }
    public List<Case> getCases() { return storage.getCases(); }
}
