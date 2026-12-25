package gui;

import java.awt.*;
import javax.swing.*;

/**
 * Appearance, accessibility, and preference controls:
 * multiple detective themes, light/dark toggle, custom accent swatches,
 * high-contrast mode, adjustable font scaling, and animation toggle.
 */
public class SettingsPanel extends JPanel implements Refreshable {
    private final MainFrame frame;
    private final JComboBox<Theme.ThemeMode> themeBox = new JComboBox<>(Theme.ThemeMode.values());
    private final JCheckBox contrastCheck = new JCheckBox("Enable High-Contrast Accessibility Mode");
    private final JCheckBox animCheck = new JCheckBox("Enable UI Animations & Transitions");
    private final JSlider fontSlider = new JSlider(85, 130, 100);
    private final JLabel fontLbl = new JLabel("100%");

    public SettingsPanel(MainFrame frame) {
        super(new BorderLayout(16, 16));
        this.frame = frame;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 26, 20, 26));

        GamePanel head = new GamePanel(new BorderLayout());
        head.setTopAccentLine(true);
        head.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JPanel hl = new JPanel(new GridLayout(2, 1, 0, 2));
        hl.setOpaque(false);
        hl.add(Theme.caption("SYSTEM PREFERENCES  •  APPEARANCE & ACCESSIBILITY"));
        hl.add(Theme.heading("Settings", 24));
        GameButton back = new GameButton("Back", GameButton.Style.SECONDARY).setIconKind("back");
        back.addActionListener(e -> frame.show(frame.getDetective() != null ? MainFrame.CASES : MainFrame.WELCOME));
        head.add(hl, BorderLayout.WEST);
        head.add(back, BorderLayout.EAST);

        JPanel grid = new JPanel(new GridLayout(1, 2, 16, 0));
        grid.setOpaque(false);

        // Left: Themes & Accent colors
        GamePanel themeCard = new GamePanel();
        themeCard.setLayout(new BoxLayout(themeCard, BoxLayout.Y_AXIS));
        themeCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        themeCard.add(Theme.sectionHeader("01", "Detective Colour Theme", null));
        themeCard.add(Box.createVerticalStrut(14));

        Theme.styleComboBox(themeBox);
        themeBox.setAlignmentX(LEFT_ALIGNMENT);
        themeBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        themeBox.addActionListener(e -> {
            if (!isShowing()) return;
            Theme.ThemeMode m = (Theme.ThemeMode) themeBox.getSelectedItem();
            if (m != null) { Theme.setCustomAccent(null); Theme.setMode(m); frame.refreshTheme(); }
        });
        themeCard.add(themeBox);
        themeCard.add(Box.createVerticalStrut(12));

        GameButton toggleLD = new GameButton("Toggle Light / Dark Mode", GameButton.Style.GOLD);
        toggleLD.setAlignmentX(LEFT_ALIGNMENT);
        toggleLD.addActionListener(e -> {
            Theme.toggleLightDark();
            themeBox.setSelectedItem(Theme.getMode());
            frame.refreshTheme();
        });
        themeCard.add(toggleLD);
        themeCard.add(Box.createVerticalStrut(20));

        themeCard.add(Theme.caption("CUSTOM ACCENT COLOUR"));
        themeCard.add(Box.createVerticalStrut(8));
        JPanel swatches = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        swatches.setOpaque(false);
        swatches.setAlignmentX(LEFT_ALIGNMENT);
        for (Color c : Theme.ACCENT_PRESETS) {
            JButton sw = new JButton() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    Theme.setupQuality(g2);
                    g2.setColor(c);
                    g2.fillOval(2, 2, 28, 28);
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(c.equals(Theme.getCustomAccent()) ? 2.6f : 1f));
                    g2.drawOval(2, 2, 28, 28);
                    g2.dispose();
                }
            };
            sw.setPreferredSize(new Dimension(32, 32));
            sw.setOpaque(false);
            sw.setContentAreaFilled(false);
            sw.setBorderPainted(false);
            sw.setCursor(Theme.handCursor());
            sw.addActionListener(e -> {
                Theme.setCustomAccent(c);
                frame.refreshTheme();
                frame.notifyInfo("Accent colour updated.");
            });
            swatches.add(sw);
        }
        themeCard.add(swatches);

        // Right: Accessibility & Performance
        GamePanel accessCard = new GamePanel();
        accessCard.setLayout(new BoxLayout(accessCard, BoxLayout.Y_AXIS));
        accessCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        accessCard.add(Theme.sectionHeader("02", "Accessibility & Display", null));
        accessCard.add(Box.createVerticalStrut(14));

        contrastCheck.setOpaque(false);
        contrastCheck.setForeground(Theme.TEXT);
        contrastCheck.setFont(Theme.fontBodyBold(13));
        contrastCheck.setAlignmentX(LEFT_ALIGNMENT);
        contrastCheck.addActionListener(e -> { Theme.setHighContrast(contrastCheck.isSelected()); frame.refreshTheme(); });

        animCheck.setOpaque(false);
        animCheck.setForeground(Theme.TEXT);
        animCheck.setFont(Theme.fontBodyBold(13));
        animCheck.setAlignmentX(LEFT_ALIGNMENT);
        animCheck.addActionListener(e -> Theme.setAnimationsEnabled(animCheck.isSelected()));

        JLabel fCap = Theme.caption("FONT SIZE SCALE");
        fCap.setAlignmentX(LEFT_ALIGNMENT);
        fontSlider.setOpaque(false);
        fontSlider.setAlignmentX(LEFT_ALIGNMENT);
        fontLbl.setFont(Theme.fontMonoBold(12));
        fontLbl.setForeground(Theme.GOLD);
        fontLbl.setAlignmentX(LEFT_ALIGNMENT);
        fontSlider.addChangeListener(e -> {
            int val = fontSlider.getValue();
            fontLbl.setText(val + "%");
            if (!fontSlider.getValueIsAdjusting()) {
                Theme.setFontScale(val / 100f);
                frame.refreshTheme();
            }
        });

        accessCard.add(contrastCheck);
        accessCard.add(Box.createVerticalStrut(10));
        accessCard.add(animCheck);
        accessCard.add(Box.createVerticalStrut(20));
        accessCard.add(fCap);
        accessCard.add(Box.createVerticalStrut(6));
        accessCard.add(fontSlider);
        accessCard.add(fontLbl);
        accessCard.add(Box.createVerticalStrut(20));
        accessCard.add(Theme.caption("KEYBOARD SHORTCUTS"));
        accessCard.add(Box.createVerticalStrut(6));
        JTextArea keys = Theme.area();
        keys.setText("F11      Toggle Full-Screen Mode\n"
                   + "Esc      Return / Close Dialog\n"
                   + "Ctrl+H   Open Case History\n"
                   + "Ctrl+T   Toggle Light / Dark Theme\n"
                   + "Ctrl+,   Open Settings");
        accessCard.add(keys);

        grid.add(themeCard);
        grid.add(accessCard);
        add(head, BorderLayout.NORTH);
        add(grid, BorderLayout.CENTER);
        onShow();
    }

    @Override public void onShow() {
        themeBox.setSelectedItem(Theme.getMode());
        contrastCheck.setSelected(Theme.isHighContrast());
        animCheck.setSelected(Theme.isAnimationsEnabled());
        fontSlider.setValue(Math.round(Theme.getFontScale() * 100f));
        fontLbl.setText(fontSlider.getValue() + "%");
    }
}
