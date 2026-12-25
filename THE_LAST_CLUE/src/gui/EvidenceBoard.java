package gui;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.QuadCurve2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import logic.Investigation;
import model.Case;
import model.Evidence;
import model.Suspect;

/**
 * Interactive detective evidence board featuring:
 * custom textured cork/noir board background, suspect portraits, evidence cards,
 * decorative push pins, draggable cards, clickable selection, red connecting strings,
 * animated connection pulses, highlighted connected nodes, zoom controls, reset button,
 * drag-pan navigation, and custom hover tooltips.
 */
public class EvidenceBoard extends JPanel {
    private static class Node {
        final String id;
        final String title;
        final String subtitle;
        final String detail;
        final boolean isSuspect;
        final ImageIcon icon;
        double x, y, homeX, homeY;
        final int w = 138, h = 92;
        boolean analysed = true;

        Node(String id, String title, String subtitle, String detail, boolean isSuspect, ImageIcon icon, double x, double y, boolean analysed) {
            this.id = id; this.title = title; this.subtitle = subtitle; this.detail = detail;
            this.isSuspect = isSuspect; this.icon = icon;
            this.x = x; this.y = y; this.homeX = x; this.homeY = y;
            this.analysed = analysed;
        }
    }

    private static class Edge {
        final Node a, b;
        final String label;
        Edge(Node a, Node b, String label) { this.a = a; this.b = b; this.label = label; }
    }

    private final List<Node> nodes = new ArrayList<>();
    private final List<Edge> edges = new ArrayList<>();
    private Node selectedNode = null;
    private Node hoveredNode = null;
    private Node draggingNode = null;
    private Edge selectedEdge = null;
    private Point dragOffset = new Point();
    private Point panStart = null;
    private double panX = 0, panY = 0;
    private double zoom = 1.0;
    private float pulsePhase = 0f;
    private final Timer pulseTimer;

    public EvidenceBoard() {
        setLayout(new BorderLayout());
        setOpaque(true);
        setCursor(Theme.handCursor());

        // Toolbar with zoom & reset controls
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 6));
        controls.setOpaque(false);
        JLabel hint = new JLabel("Drag cards to arrange  •  Drag empty space to pan  •  Click pins to trace links");
        hint.setFont(Theme.fontMono(10));
        hint.setForeground(Theme.TEXT_MUTED);
        IconButton zoomOut = new IconButton(IconButton.IconType.ZOOM_OUT, "Zoom out");
        IconButton zoomIn = new IconButton(IconButton.IconType.ZOOM_IN, "Zoom in");
        IconButton reset = new IconButton(IconButton.IconType.RESET, "Reset board layout");
        zoomOut.addActionListener(e -> { zoom = Math.max(0.6, zoom - 0.12); repaint(); });
        zoomIn.addActionListener(e -> { zoom = Math.min(1.65, zoom + 0.12); repaint(); });
        reset.addActionListener(e -> resetLayout());
        controls.add(hint);
        controls.add(Box.createHorizontalStrut(10));
        controls.add(zoomOut);
        controls.add(zoomIn);
        controls.add(reset);
        add(controls, BorderLayout.NORTH);

        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                Point world = toWorld(e.getPoint());
                Node hit = hitNode(world);
                if (hit != null) {
                    draggingNode = hit;
                    selectedNode = hit;
                    selectedEdge = null;
                    dragOffset = new Point((int) (world.x - hit.x), (int) (world.y - hit.y));
                    repaint();
                    return;
                }
                Edge eh = hitEdge(world);
                if (eh != null) {
                    selectedEdge = eh;
                    selectedNode = null;
                    repaint();
                    return;
                }
                selectedNode = null;
                selectedEdge = null;
                panStart = e.getPoint();
                repaint();
            }

            @Override public void mouseDragged(MouseEvent e) {
                if (draggingNode != null) {
                    Point world = toWorld(e.getPoint());
                    draggingNode.x = world.x - dragOffset.x;
                    draggingNode.y = world.y - dragOffset.y;
                    repaint();
                } else if (panStart != null) {
                    panX += (e.getX() - panStart.x);
                    panY += (e.getY() - panStart.y);
                    panStart = e.getPoint();
                    repaint();
                }
            }

            @Override public void mouseReleased(MouseEvent e) {
                draggingNode = null;
                panStart = null;
            }

            @Override public void mouseMoved(MouseEvent e) {
                Node h = hitNode(toWorld(e.getPoint()));
                if (h != hoveredNode) {
                    hoveredNode = h;
                    setCursor(h != null ? Theme.magnifierCursor() : Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                    repaint();
                }
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addMouseWheelListener(e -> {
            zoom = Math.max(0.6, Math.min(1.65, zoom - e.getWheelRotation() * 0.08));
            repaint();
        });

        pulseTimer = new Timer(40, e -> {
            if (!isShowing() || !Theme.isAnimationsEnabled()) return;
            pulsePhase = (pulsePhase + 0.025f) % 1.0f;
            repaint();
        });
        pulseTimer.start();
    }

    public void loadInvestigation(Investigation inv) {
        nodes.clear();
        edges.clear();
        selectedNode = null;
        selectedEdge = null;
        panX = 0; panY = 0; zoom = 1.0;
        if (inv == null) { repaint(); return; }

        Case c = inv.getCase();
        List<Suspect> suspects = c.getSuspects();
        List<Evidence> evidence = c.getEvidence();

        int sCount = suspects.size();
        for (int i = 0; i < sCount; i++) {
            Suspect s = suspects.get(i);
            double x = 90 + i * 215;
            double y = 78 + (i % 2 == 1 ? 20 : 0);
            Node n = new Node("S" + i, CaseAssets.cleanName(s.getName()),
                CaseAssets.extractOccupation(s.getName()),
                "Alibi: " + s.getAlibi(), true,
                CaseAssets.portrait(s.getName(), 46, true), x, y, true);
            nodes.add(n);
        }

        int eCount = evidence.size();
        for (int i = 0; i < eCount; i++) {
            Evidence ev = evidence.get(i);
            boolean anal = inv.isCollected(ev);
            double x = 60 + (i % 3) * 210 + (i >= 3 ? 85 : 0);
            double y = 245 + (i / 3) * 126;
            Node n = new Node("E" + i, ev.getTitle(),
                ev.getType().getLabel().toUpperCase(),
                anal ? ev.getFinding() : "Not yet analysed.", false,
                CaseAssets.evidencePhoto(ev, 50, 38, anal), x, y, anal);
            nodes.add(n);
        }

        // Auto-link suspects and evidence matching surname keywords or type
        for (Node evNode : nodes) {
            if (evNode.isSuspect) continue;
            String text = (evNode.title + " " + evNode.detail).toLowerCase();
            boolean linked = false;
            for (Node sNode : nodes) {
                if (!sNode.isSuspect) continue;
                String first = sNode.title.split(" ")[0].toLowerCase();
                if (first.length() >= 3 && text.contains(first)) {
                    edges.add(new Edge(sNode, evNode, "Direct Mention"));
                    linked = true;
                }
            }
            if (!linked && sCount > 0) {
                Node fallback = nodes.get(Math.abs(evNode.title.hashCode()) % sCount);
                edges.add(new Edge(fallback, evNode, "Lead Thread"));
            }
        }
        repaint();
    }

    public void resetLayout() {
        panX = 0; panY = 0; zoom = 1.0;
        for (Node n : nodes) { n.x = n.homeX; n.y = n.homeY; }
        repaint();
    }

    private Point toWorld(Point p) {
        return new Point((int) Math.round((p.x - panX) / zoom), (int) Math.round((p.y - panY) / zoom));
    }

    private Node hitNode(Point world) {
        for (int i = nodes.size() - 1; i >= 0; i--) {
            Node n = nodes.get(i);
            if (world.x >= n.x && world.x <= n.x + n.w && world.y >= n.y && world.y <= n.y + n.h) return n;
        }
        return null;
    }

    private Edge hitEdge(Point world) {
        for (Edge e : edges) {
            double x1 = e.a.x + e.a.w / 2.0, y1 = e.a.y + 10;
            double x2 = e.b.x + e.b.w / 2.0, y2 = e.b.y + 10;
            double mx = (x1 + x2) / 2.0, my = (y1 + y2) / 2.0 + 18;
            if (Math.hypot(world.x - mx, world.y - my) < 22) return e;
        }
        return null;
    }

    private boolean isConnected(Node n) {
        if (selectedNode == null) return false;
        if (n == selectedNode) return true;
        for (Edge e : edges) {
            if ((e.a == selectedNode && e.b == n) || (e.b == selectedNode && e.a == n)) return true;
        }
        return false;
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.setupQuality(g2);
        int w = getWidth(), h = getHeight();

        // Cork/slate textured detective board background
        g2.setPaint(new GradientPaint(0, 0, Theme.BOARD_BG, w, h, Theme.darken(Theme.BOARD_BG, 0.25f)));
        g2.fillRect(0, 0, w, h);
        g2.setColor(Theme.alpha(Theme.GOLD, 16));
        for (int x = 0; x < w; x += 28) g2.drawLine(x, 0, x, h);
        for (int y = 0; y < h; y += 28) g2.drawLine(0, y, w, y);

        g2.translate(panX, panY);
        g2.scale(zoom, zoom);

        // Red connecting strings
        for (Edge e : edges) {
            double x1 = e.a.x + e.a.w / 2.0, y1 = e.a.y + 10;
            double x2 = e.b.x + e.b.w / 2.0, y2 = e.b.y + 10;
            double cx = (x1 + x2) / 2.0, cy = (y1 + y2) / 2.0 + 22;

            boolean active = (selectedEdge == e) || (selectedNode != null && (e.a == selectedNode || e.b == selectedNode));
            Color strCol = active ? Theme.ACCENT_BRIGHT : Theme.alpha(Theme.ACCENT, 145);
            g2.setColor(Theme.alpha(strCol, active ? 70 : 0));
            g2.setStroke(new BasicStroke(active ? 5.5f : 2f));
            g2.draw(new QuadCurve2D.Double(x1, y1, cx, cy, x2, y2));

            g2.setColor(strCol);
            g2.setStroke(new BasicStroke(active ? 2.4f : 1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new QuadCurve2D.Double(x1, y1, cx, cy, x2, y2));

            // Animated travelling pulse dot on string
            if (Theme.isAnimationsEnabled()) {
                double t = pulsePhase;
                double px = (1 - t) * (1 - t) * x1 + 2 * (1 - t) * t * cx + t * t * x2;
                double py = (1 - t) * (1 - t) * y1 + 2 * (1 - t) * t * cy + t * t * y2;
                g2.setColor(active ? Theme.GOLD : Theme.alpha(Theme.ACCENT_BRIGHT, 190));
                g2.fillOval((int) px - 3, (int) py - 3, 6, 6);
            }

            if (active) {
                g2.setFont(Theme.fontMonoBold(9));
                FontMetrics fm = g2.getFontMetrics();
                int lw = fm.stringWidth(e.label) + 10;
                g2.setColor(Theme.alpha(Theme.PANEL_ELEVATED, 235));
                g2.fillRoundRect((int) cx - lw / 2, (int) cy - 9, lw, 16, 6, 6);
                g2.setColor(Theme.GOLD);
                g2.drawString(e.label, (int) cx - lw / 2 + 5, (int) cy + 3);
            }
        }

        // Draw cards
        for (Node n : nodes) {
            boolean sel = (n == selectedNode);
            boolean hov = (n == hoveredNode);
            boolean conn = isConnected(n);
            float dim = (selectedNode != null && !conn) ? 0.55f : 1f;
            int x = (int) Math.round(n.x), y = (int) Math.round(n.y);

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, dim));
            // Drop shadow
            g2.setColor(Theme.alpha(Color.BLACK, 120));
            g2.fillRoundRect(x + 4, y + 6, n.w, n.h, 8, 8);

            // Card surface
            Color base = n.isSuspect ? Theme.PANEL_ELEVATED : Theme.PANEL;
            g2.setColor(base);
            g2.fillRoundRect(x, y, n.w, n.h, 8, 8);
            Color border = sel ? Theme.ACCENT_BRIGHT : (hov || conn ? Theme.GOLD : (n.analysed ? Theme.BORDER_STRONG : Theme.WARNING));
            g2.setColor(border);
            g2.setStroke(new BasicStroke(sel ? 2.2f : 1.2f));
            g2.drawRoundRect(x, y, n.w, n.h, 8, 8);

            // Thumbnail/portrait
            if (n.icon != null) g2.drawImage(n.icon.getImage(), x + 8, y + 20, null);

            // Text
            g2.setFont(Theme.fontMonoBold(8));
            g2.setColor(n.isSuspect ? Theme.ACCENT_BRIGHT : (n.analysed ? Theme.SUCCESS : Theme.WARNING));
            g2.drawString(n.isSuspect ? "SUSPECT" : (n.analysed ? "CLUE" : "NEW CLUE"), x + 64, y + 30);

            g2.setFont(Theme.fontBodyBold(11));
            g2.setColor(Theme.TEXT);
            String title = n.title.length() > 12 ? n.title.substring(0, 11) + "…" : n.title;
            g2.drawString(title, x + 64, y + 48);

            g2.setFont(Theme.fontBody(9));
            g2.setColor(Theme.TEXT_MUTED);
            String sub = n.subtitle.length() > 14 ? n.subtitle.substring(0, 13) + "…" : n.subtitle;
            g2.drawString(sub, x + 64, y + 63);

            // Decorative push pin
            int pinX = x + n.w / 2, pinY = y + 8;
            g2.setColor(Color.BLACK);
            g2.fillOval(pinX - 5, pinY - 4, 11, 11);
            g2.setColor(n.isSuspect ? Theme.ACCENT_BRIGHT : Theme.GOLD);
            g2.fillOval(pinX - 6, pinY - 6, 11, 11);
            g2.setColor(Theme.alpha(Color.WHITE, 180));
            g2.fillOval(pinX - 3, pinY - 4, 4, 4);

            g2.setComposite(AlphaComposite.SrcOver);
        }

        // Custom floating board tooltip for hovered node
        if (hoveredNode != null) {
            int tx = (int) Math.round(hoveredNode.x) + hoveredNode.w + 10;
            int ty = (int) Math.round(hoveredNode.y);
            String det = hoveredNode.detail;
            if (det.length() > 54) det = det.substring(0, 51) + "...";
            g2.setFont(Theme.fontBody(11));
            FontMetrics fm = g2.getFontMetrics();
            int bw = Math.max(180, Math.min(280, fm.stringWidth(det) + 24));
            int bh = 54;
            g2.setColor(Theme.alpha(Theme.PANEL_ELEVATED, 245));
            g2.fillRoundRect(tx, ty, bw, bh, 8, 8);
            g2.setColor(Theme.GOLD_DIM);
            g2.drawRoundRect(tx, ty, bw, bh, 8, 8);
            g2.setFont(Theme.fontMonoBold(10));
            g2.setColor(Theme.GOLD);
            g2.drawString(hoveredNode.title, tx + 10, ty + 18);
            g2.setFont(Theme.fontBody(11));
            g2.setColor(Theme.TEXT_MUTED);
            g2.drawString(det, tx + 10, ty + 38);
        }

        g2.dispose();
    }
}
