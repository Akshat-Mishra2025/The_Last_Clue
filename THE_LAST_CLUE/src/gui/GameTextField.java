package gui;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Custom rounded text field with placeholder text, animated focus glow/border,
 * optional search icon, clear-search button, custom caret & selection colours, and shake feedback.
 */
public class GameTextField extends JPanel {
    private final JTextField field = new JTextField();
    private final IconButton clearBtn = new IconButton(IconButton.IconType.CLEAR, "Clear text");
    private String placeholder = "";
    private boolean searchMode = false;
    private float focusAmt = 0f;
    private boolean focused = false;
    private boolean errorState = false;
    private Timer anim;

    public GameTextField() {
        this("", false);
    }

    public GameTextField(String placeholder) {
        this(placeholder, false);
    }

    public GameTextField(String placeholder, boolean searchMode) {
        super(new BorderLayout(4, 0));
        this.placeholder = placeholder == null ? "" : placeholder;
        this.searchMode = searchMode;
        setOpaque(false);
        setPreferredSize(new Dimension(240, Theme.FIELD_HEIGHT));
        setMinimumSize(new Dimension(120, Theme.FIELD_HEIGHT));

        int leftPad = searchMode ? 34 : 14;
        setBorder(BorderFactory.createEmptyBorder(4, leftPad, 4, 6));

        field.setOpaque(false);
        field.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        field.setForeground(Theme.TEXT);
        field.setCaretColor(Theme.ACCENT_BRIGHT);
        field.setSelectionColor(Theme.alpha(Theme.ACCENT, 160));
        field.setSelectedTextColor(Color.WHITE);
        field.setFont(Theme.fontBody(14));
        field.getAccessibleContext().setAccessibleName(placeholder);
        add(field, BorderLayout.CENTER);

        clearBtn.setButtonSize(26);
        clearBtn.setVisible(false);
        clearBtn.addActionListener(e -> {
            field.setText("");
            field.requestFocusInWindow();
        });
        add(clearBtn, BorderLayout.EAST);

        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { focused = true; errorState = false; startAnim(); }
            @Override public void focusLost(FocusEvent e) { focused = false; startAnim(); }
        });

        field.getDocument().addDocumentListener(new DocumentListener() {
            private void upd() {
                clearBtn.setVisible(searchMode && field.getText().length() > 0);
                repaint();
            }
            @Override public void insertUpdate(DocumentEvent e) { upd(); }
            @Override public void removeUpdate(DocumentEvent e) { upd(); }
            @Override public void changedUpdate(DocumentEvent e) { upd(); }
        });
    }

    public JTextField getTextField() { return field; }
    public String getText() { return field.getText(); }
    public void setText(String t) { field.setText(t); }
    public void setPlaceholder(String p) { this.placeholder = p == null ? "" : p; repaint(); }
    public void setErrorState(boolean err) { this.errorState = err; repaint(); }
    public void addActionListener(ActionListener l) { field.addActionListener(l); }
    public void triggerErrorShake() { setErrorState(true); AnimationTimer.shake(this, 6, 360); }
    @Override public boolean requestFocusInWindow() { return field.requestFocusInWindow(); }

    public void addChangeListener(Runnable r) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { r.run(); }
            @Override public void removeUpdate(DocumentEvent e) { r.run(); }
            @Override public void changedUpdate(DocumentEvent e) { r.run(); }
        });
    }

    private void startAnim() {
        if (!Theme.isAnimationsEnabled()) { focusAmt = focused ? 1f : 0f; repaint(); return; }
        if (anim != null && anim.isRunning()) return;
        anim = new Timer(16, e -> {
            float target = focused ? 1f : 0f;
            focusAmt += (target - focusAmt) * 0.25f;
            if (Math.abs(target - focusAmt) < 0.02f) { focusAmt = target; ((Timer) e.getSource()).stop(); }
            repaint();
        });
        anim.start();
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.setupQuality(g2);
        int w = getWidth(), h = getHeight();
        int inset = 2;

        Color glow = errorState ? Theme.ERROR : Theme.ACCENT_BRIGHT;
        if (focusAmt > 0.02f || errorState) {
            float ga = errorState ? 0.9f : focusAmt;
            g2.setColor(Theme.alpha(glow, (int) (60 * ga)));
            g2.setStroke(new BasicStroke(4.5f));
            g2.draw(new RoundRectangle2D.Float(inset, inset, w - inset * 2 - 1, h - inset * 2 - 1, Theme.RADIUS_MD, Theme.RADIUS_MD));
        }

        Color bg = Theme.interpolate(Theme.PANEL, Theme.PANEL_ELEVATED, focusAmt);
        g2.setColor(bg);
        g2.fill(new RoundRectangle2D.Float(inset, inset, w - inset * 2 - 1, h - inset * 2 - 1, Theme.RADIUS_MD, Theme.RADIUS_MD));

        Color bc = errorState ? Theme.ERROR : Theme.interpolate(Theme.BORDER, Theme.GOLD, focusAmt);
        g2.setColor(bc);
        g2.setStroke(new BasicStroke(Theme.BORDER_THIN + focusAmt * 0.6f));
        g2.draw(new RoundRectangle2D.Float(inset, inset, w - inset * 2 - 1, h - inset * 2 - 1, Theme.RADIUS_MD, Theme.RADIUS_MD));

        if (searchMode) {
            g2.setColor(Theme.interpolate(Theme.TEXT_MUTED, Theme.GOLD, focusAmt));
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int cy = h / 2;
            g2.drawOval(13, cy - 6, 9, 9);
            g2.drawLine(21, cy + 2, 25, cy + 6);
        }

        if (field.getText().isEmpty() && !placeholder.isEmpty()) {
            g2.setColor(Theme.TEXT_DIM);
            g2.setFont(field.getFont());
            FontMetrics fm = g2.getFontMetrics();
            int px = searchMode ? 34 : 14;
            g2.drawString(placeholder, px, (h - fm.getHeight()) / 2 + fm.getAscent());
        }

        field.setForeground(Theme.TEXT);
        field.setCaretColor(Theme.ACCENT_BRIGHT);
        g2.dispose();
        super.paintComponent(g);
    }
}
