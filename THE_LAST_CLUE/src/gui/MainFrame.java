package gui;

import data.Repository;
import data.Storage;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import logic.Investigation;
import model.*;

/**
 * Custom undecorated Swing application shell using JLayeredPane:
 * - Custom draggable title bar with app icon, theme toggle, help, settings, minimize, fullscreen, close
 * - Full-screen mode (F11)
 * - Atmospheric animated BackgroundPanel layer
 * - TransitionPanel with smooth fade/slide screen transitions
 * - Floating NotificationPanel toast layer
 * - Animated LoadingPanel overlay layer
 * - Keyboard shortcuts & live theme refresh
 */
public class MainFrame extends JFrame implements Navigator {
    public static final String WELCOME = "welcome", CASES = "cases", INVEST = "invest",
                               VERDICT = "verdict", HISTORY = "history",
                               SETTINGS = "settings", HOW_TO_PLAY = "howto", ACHIEVEMENTS = "achievements";

    private final JLayeredPane layered = new JLayeredPane();
    private final BackgroundPanel background = new BackgroundPanel(new BorderLayout());
    private final JPanel shell = new JPanel(new BorderLayout());
    private final TransitionPanel transitions = new TransitionPanel();
    private final NotificationPanel notifications = new NotificationPanel();
    private final LoadingPanel loadingOverlay = new LoadingPanel();
    private final Map<String, JPanel> screens = new HashMap<>();

    private final Storage storage;
    private Detective detective;
    private Investigation investigation;
    private String currentScreen = WELCOME;
    private boolean fullscreen = false;
    private Rectangle windowedBounds = null;
    private Point dragOffset = null;

    public MainFrame(Storage storage) {
        super("THE LAST CLUE");
        this.storage = storage;
        setUndecorated(true);
        setIconImage(CaseAssets.createAppIcon(64));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1080, 680));
        setSize(1280, 780);
        setLocationRelativeTo(null);

        TooltipPanel.installGlobalTooltipStyle();

        // Build layered UI stack
        shell.setOpaque(false);
        shell.add(buildTitleBar(), BorderLayout.NORTH);
        shell.add(transitions, BorderLayout.CENTER);
        background.add(shell, BorderLayout.CENTER);
        background.setBorder(BorderFactory.createLineBorder(Theme.alpha(Theme.GOLD, 90), 1));

        layered.setLayout(null);
        layered.add(background, JLayeredPane.DEFAULT_LAYER);
        layered.add(notifications, JLayeredPane.POPUP_LAYER);
        layered.add(loadingOverlay, JLayeredPane.MODAL_LAYER);
        setContentPane(layered);

        layered.addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) { layoutLayers(); }
        });

        // Register all screens
        register(WELCOME, new DashboardPanel(this));
        register(CASES, new CaseArchivePanel(this));
        register(INVEST, new InvestigationPanel(this));
        register(VERDICT, new VerdictPanel(this));
        register(HISTORY, new HistoryPanel(this));
        register(SETTINGS, new SettingsPanel(this));
        register(HOW_TO_PLAY, new HowToPlayPanel(this));
        register(ACHIEVEMENTS, new AchievementPanel(this));

        installShortcuts();
        layoutLayers();

        // Opening fade-in + welcome toast
        try {
            setOpacity(0f);
            AnimationTimer.animate(380, p -> {
                try { setOpacity(AnimationTimer.easeOutCubic(p)); } catch (Exception ignored) { }
            });
        } catch (Exception ignored) { }

        show(WELCOME);
        AnimationTimer.delay(450, () -> notifyInfo("Archive ready • " + storage.getLabel()));
    }

    private JPanel buildTitleBar() {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.setupQuality(g2);
                g2.setColor(Theme.alpha(Theme.BG, 218));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(Theme.alpha(Theme.GOLD, 70));
                g2.fillRect(0, getHeight() - 1, getWidth(), 1);
                g2.dispose();
            }
        };
        bar.setPreferredSize(new Dimension(0, Theme.TITLE_BAR_HEIGHT));
        bar.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 8));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        left.setOpaque(false);
        JLabel icon = new JLabel(new ImageIcon(CaseAssets.createAppIcon(22)));
        JLabel title = new JLabel("THE LAST CLUE");
        title.setFont(Theme.fontMonoBold(12));
        title.setForeground(Theme.GOLD);
        JLabel sep = new JLabel("•");
        sep.setForeground(Theme.TEXT_DIM);
        JLabel sub = new JLabel("DETECTIVE INVESTIGATION BUREAU");
        sub.setFont(Theme.fontMono(10));
        sub.setForeground(Theme.TEXT_MUTED);
        left.add(icon);
        left.add(title);
        left.add(sep);
        left.add(sub);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 5));
        right.setOpaque(false);
        IconButton themeBtn = new IconButton(IconButton.IconType.SUN_MOON, "Toggle Light / Dark Theme (Ctrl+T)");
        IconButton helpBtn = new IconButton(IconButton.IconType.HELP, "How to Play");
        IconButton setBtn = new IconButton(IconButton.IconType.SETTINGS, "Settings (Ctrl+,)");
        IconButton minBtn = new IconButton(IconButton.IconType.MINIMIZE, "Minimise");
        IconButton maxBtn = new IconButton(IconButton.IconType.MAXIMIZE, "Toggle Fullscreen (F11)");
        IconButton closeBtn = new IconButton(IconButton.IconType.CLOSE, "Close Application");

        themeBtn.addActionListener(e -> { Theme.toggleLightDark(); refreshTheme(); notifyInfo("Switched to " + Theme.getMode().getLabel()); });
        helpBtn.addActionListener(e -> show(HOW_TO_PLAY));
        setBtn.addActionListener(e -> show(SETTINGS));
        minBtn.addActionListener(e -> setState(Frame.ICONIFIED));
        maxBtn.addActionListener(e -> toggleFullscreen());
        closeBtn.addActionListener(e -> confirmExit());

        right.add(themeBtn);
        right.add(helpBtn);
        right.add(setBtn);
        right.add(Theme.separator(true));
        right.add(minBtn);
        right.add(maxBtn);
        right.add(closeBtn);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);

        // Drag window by title bar
        MouseAdapter dragger = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                if (!fullscreen) dragOffset = e.getPoint();
            }
            @Override public void mouseDragged(MouseEvent e) {
                if (!fullscreen && dragOffset != null) {
                    setLocation(e.getXOnScreen() - dragOffset.x, e.getYOnScreen() - dragOffset.y);
                }
            }
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) toggleFullscreen();
            }
        };
        bar.addMouseListener(dragger);
        bar.addMouseMotionListener(dragger);
        return bar;
    }

    private void layoutLayers() {
        int w = layered.getWidth(), h = layered.getHeight();
        background.setBounds(0, 0, w, h);
        notifications.setBounds(0, 0, w, h);
        loadingOverlay.setBounds(0, 0, w, h);
        background.revalidate();
    }

    private void installShortcuts() {
        JComponent root = getRootPane();
        Theme.attachShortcut(root, KeyStroke.getKeyStroke("F11"), "fullscreen", this::toggleFullscreen);
        Theme.attachShortcut(root, KeyStroke.getKeyStroke(KeyEvent.VK_H, InputEvent.CTRL_DOWN_MASK), "history", () -> show(HISTORY));
        Theme.attachShortcut(root, KeyStroke.getKeyStroke(KeyEvent.VK_T, InputEvent.CTRL_DOWN_MASK), "theme", () -> {
            Theme.toggleLightDark();
            refreshTheme();
            notifyInfo("Theme: " + Theme.getMode().getLabel());
        });
        Theme.attachShortcut(root, KeyStroke.getKeyStroke(KeyEvent.VK_COMMA, InputEvent.CTRL_DOWN_MASK), "settings", () -> show(SETTINGS));
        Theme.attachShortcut(root, KeyStroke.getKeyStroke("ESCAPE"), "escape", () -> {
            if (SETTINGS.equals(currentScreen) || HOW_TO_PLAY.equals(currentScreen)
                || ACHIEVEMENTS.equals(currentScreen) || HISTORY.equals(currentScreen)) {
                show(detective != null ? CASES : WELCOME);
            }
        });
    }

    public void toggleFullscreen() {
        fullscreen = !fullscreen;
        if (fullscreen) {
            windowedBounds = getBounds();
            Rectangle maxBounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            setBounds(maxBounds);
        } else if (windowedBounds != null) {
            setBounds(windowedBounds);
        }
        layoutLayers();
        repaint();
    }

    private void confirmExit() {
        if (GameDialog.confirm(this, "Exit Investigation Bureau", "Close THE LAST CLUE? Unsaved notes in the current session will be cleared.", "Exit", "Stay")) {
            dispose();
            System.exit(0);
        }
    }

    private void register(String name, JPanel panel) {
        screens.put(name, panel);
        transitions.addScreen(name, panel);
    }

    @Override public void show(String name) {
        JPanel p = screens.get(name);
        if (p == null) return;
        TransitionPanel.Effect fx = WELCOME.equals(name) ? TransitionPanel.Effect.SLIDE_RIGHT : TransitionPanel.Effect.CROSSFADE;
        currentScreen = name;
        if (p instanceof Refreshable) ((Refreshable) p).onShow();
        transitions.showScreen(name, fx);
        repaint();
    }

    public void showLoading(String title, String subtitle, int durationMs, Runnable onDone) {
        loadingOverlay.playSequence(title, subtitle, durationMs, onDone);
    }

    public void refreshTheme() {
        TooltipPanel.installGlobalTooltipStyle();
        background.setBorder(BorderFactory.createLineBorder(Theme.alpha(Theme.GOLD, 90), 1));
        SwingUtilities.updateComponentTreeUI(this);
        repaint();
    }

    public void notifySuccess(String msg) { notifications.success(msg); }
    public void notifyWarning(String msg) { notifications.warning(msg); }
    public void notifyError(String msg) { notifications.error(msg); }
    public void notifyInfo(String msg) { notifications.info(msg); }

    public void login(String name) { detective = new Detective(name); show(CASES); }
    public void startCase(Case c) { investigation = new Investigation(c); show(INVEST); }

    public Detective getDetective() { return detective; }
    public Investigation getInvestigation() { return investigation; }
    public Repository<ResultRecord> getRepository() { return storage.getResults(); }
    public Storage getStorage() { return storage; }
    public List<Case> getCases() { return storage.getCases(); }
}
