// Shared look & feel: navy + orange palette (#0B1A40 / #FF7A00), rounded cards, fields and buttons.
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.font.TextAttribute;
import java.awt.geom.RoundRectangle2D;
import java.util.*;

public final class Theme {
    public static final Color NAVY         = new Color(0x0B1A40);
    public static final Color NAVY_LIGHT   = new Color(0x12285C);
    public static final Color ORANGE       = new Color(0xFF7A00);
    public static final Color ORANGE_DARK  = new Color(0xE06C00);
    public static final Color ORANGE_SOFT  = new Color(0xFFD7A8);
    public static final Color PAGE_BG      = new Color(0xF8F9FC);
    public static final Color BORDER       = new Color(0xE2E8F0);
    public static final Color TEXT         = new Color(0x0F172A);
    public static final Color MUTED        = new Color(0x64748B);
    public static final Color HEADER_MUTED = new Color(0xCBD5E1);
    public static final Color ERROR        = new Color(0xDC2626);
    public static final Color SUCCESS      = new Color(0x16A34A);

    private static final int RADIUS = 12;
    private static final int SHADOW = 8;
    private static final String FAMILY = pickFamily();

    private Theme() {}

    private static String pickFamily() {
        Set<String> available = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String f : new String[]{"Roboto", "Helvetica Neue", "Segoe UI", "Arial"})
            if (available.contains(f)) return f;
        return Font.SANS_SERIF;
    }

    public static Font font(int style, int size) { return new Font(FAMILY, style, size); }

    private static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    // ---------- text inputs ----------
    private static final class RoundBorder extends AbstractBorder {
        private final Color color; private final float thickness;
        RoundBorder(Color color, float thickness) { this.color = color; this.thickness = thickness; }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = smooth(g);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            float o = thickness / 2f;
            g2.draw(new RoundRectangle2D.Float(x + o, y + o, w - thickness, h - thickness, RADIUS, RADIUS));
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(11, 14, 11, 14); }
        @Override public Insets getBorderInsets(Component c, Insets i) { i.set(11, 14, 11, 14); return i; }
    }

    private static void paintFieldBackground(JComponent c, Graphics g) {
        Graphics2D g2 = smooth(g);
        g2.setColor(c.isEnabled() ? Color.WHITE : PAGE_BG);
        g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), RADIUS, RADIUS);
        g2.dispose();
    }

    private static void styleField(JTextField f) {
        f.setOpaque(false);
        f.setFont(font(Font.PLAIN, 15));
        f.setForeground(TEXT);
        f.setCaretColor(NAVY);
        f.setSelectionColor(ORANGE_SOFT);
        f.setSelectedTextColor(TEXT);
        f.setColumns(22);
        f.setBorder(new RoundBorder(BORDER, 1));
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { f.setBorder(new RoundBorder(ORANGE, 2)); }
            @Override public void focusLost(FocusEvent e)   { f.setBorder(new RoundBorder(BORDER, 1)); }
        });
    }

    public static JTextField textField() {
        JTextField f = new JTextField() {
            @Override protected void paintComponent(Graphics g) { paintFieldBackground(this, g); super.paintComponent(g); }
        };
        styleField(f);
        return f;
    }

    public static JPasswordField passwordField() {
        JPasswordField f = new JPasswordField() {
            @Override protected void paintComponent(Graphics g) { paintFieldBackground(this, g); super.paintComponent(g); }
        };
        styleField(f);
        f.setEchoChar('•');
        return f;
    }

    // ---------- buttons ----------
    private static final class RoundButton extends JButton {
        private final Color fill, hoverFill, outline;
        private boolean hover;
        RoundButton(String text, Color fill, Color hoverFill, Color textColor, Color outline) {
            super(text);
            this.fill = fill; this.hoverFill = hoverFill; this.outline = outline;
            setForeground(textColor);
            setFont(font(Font.BOLD, 15));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(12, 22, 12, 22));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true;  repaint(); }
                @Override public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
            });
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            int w = getWidth(), h = getHeight();
            g2.setColor(!isEnabled() ? BORDER : (hover || getModel().isPressed()) ? hoverFill : fill);
            g2.fillRoundRect(0, 0, w - 1, h - 1, RADIUS, RADIUS);
            if (outline != null) {
                g2.setColor(outline);
                g2.drawRoundRect(0, 0, w - 1, h - 1, RADIUS, RADIUS);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static JButton primaryButton(String text)   { return new RoundButton(text, ORANGE, ORANGE_DARK, Color.WHITE, null); }
    public static JButton secondaryButton(String text) { return new RoundButton(text, Color.WHITE, PAGE_BG, NAVY, BORDER); }

    // ---------- labels ----------
    public static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.BOLD, 13));
        l.setForeground(NAVY);
        return l;
    }

    public static JLabel linkLabel(String text) {
        JLabel l = new JLabel(text);
        Font normal = font(Font.BOLD, 13);
        Font underlined = normal.deriveFont(Map.of(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON));
        l.setFont(normal);
        l.setForeground(ORANGE);
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        l.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { l.setFont(underlined); l.setForeground(ORANGE_DARK); }
            @Override public void mouseExited(MouseEvent e)  { l.setFont(normal);     l.setForeground(ORANGE); }
        });
        return l;
    }

    /** Status line under the form; keeps its height when empty so the layout does not jump. */
    public static JLabel statusLabel() {
        JLabel l = new JLabel(" ") {
            @Override public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                d.height = Math.max(d.height, getFontMetrics(getFont()).getHeight() + 4);
                return d;
            }
        };
        l.setFont(font(Font.PLAIN, 13));
        l.setForeground(MUTED);
        return l;
    }

    public static void setStatus(JLabel label, String text, Color color) {
        label.setForeground(color);
        if (text == null || text.isBlank()) {
            label.setText(" ");
        } else {
            String safe = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
            label.setText("<html><body style='width:330px'>" + safe + "</body></html>");
        }
        Window w = SwingUtilities.getWindowAncestor(label);
        if (w != null) { w.pack(); fitWidth(w); }
    }

    private static final int MIN_WIDTH = 460;

    private static void fitWidth(Window w) {
        int width = Math.max(w.getWidth(), MIN_WIDTH);
        w.setMinimumSize(new Dimension(width, w.getHeight()));
        w.setSize(width, w.getHeight());
        w.validate();
    }

    // ---------- layout ----------
    public static JComponent header(String title, String subtitle) {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                int w = getWidth(), h = getHeight();
                g2.setPaint(new GradientPaint(0, 0, NAVY, w, h, NAVY_LIGHT));
                g2.fillRect(0, 0, w, h);
                // soft orange glow, top-right (radial fade so it stays orange, not muddy)
                float cx = w - 30, cy = 10, rad = 170;
                g2.setPaint(new RadialGradientPaint(cx, cy, rad, new float[]{0f, 1f},
                        new Color[]{new Color(255, 122, 0, 85), new Color(255, 122, 0, 0)}));
                g2.fillOval((int) (cx - rad), (int) (cy - rad), (int) (rad * 2), (int) (rad * 2));
                g2.setColor(new Color(255, 255, 255, 10));
                g2.fillOval(w - 90, h - 46, 130, 130);
                g2.dispose();
            }
        };
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(26, 30, 24, 30));

        JComponent accent = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(ORANGE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
                g2.dispose();
            }
        };
        Dimension ad = new Dimension(36, 4);
        accent.setPreferredSize(ad); accent.setMaximumSize(ad); accent.setMinimumSize(ad);

        JLabel t = new JLabel(title);
        t.setFont(font(Font.BOLD, 24));
        t.setForeground(Color.WHITE);
        JLabel s = new JLabel(subtitle);
        s.setFont(font(Font.PLAIN, 13));
        s.setForeground(HEADER_MUTED);

        for (JComponent c : new JComponent[]{accent, t, s}) c.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(accent);
        p.add(Box.createVerticalStrut(14));
        p.add(t);
        p.add(Box.createVerticalStrut(4));
        p.add(s);
        return p;
    }

    public static JPanel card() {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                int w = getWidth(), h = getHeight(), r = 18;
                for (int i = 0; i < SHADOW; i++) {               // soft drop shadow
                    g2.setColor(new Color(11, 26, 64, 4));
                    g2.fillRoundRect(i, i + 3, w - 2 * i, h - 2 * i - 3, r + (SHADOW - i) * 2, r + (SHADOW - i) * 2);
                }
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(SHADOW, SHADOW, w - 2 * SHADOW, h - 2 * SHADOW, r, r);
                g2.setColor(BORDER);
                g2.drawRoundRect(SHADOW, SHADOW, w - 2 * SHADOW - 1, h - 2 * SHADOW - 1, r, r);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(SHADOW + 24, SHADOW + 26, SHADOW + 24, SHADOW + 26));
        return p;
    }

    /** Builds a vertical form: label/field pairs, optional link, status line and a button row. */
    public static final class Form {
        private final JPanel panel = new JPanel(new GridBagLayout());
        private int row = 0;

        public Form() { panel.setOpaque(false); }

        private Form add(JComponent c, int top, int anchor, int fill) {
            GridBagConstraints g = new GridBagConstraints();
            g.gridx = 0; g.gridy = row++; g.weightx = 1;
            g.anchor = anchor; g.fill = fill;
            g.insets = new Insets(top, 0, 0, 0);
            panel.add(c, g);
            return this;
        }

        public Form field(JLabel label, JComponent input) {
            add(label, row == 0 ? 0 : 16, GridBagConstraints.WEST, GridBagConstraints.NONE);
            return add(input, 6, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL);
        }
        public Form field(String label, JComponent input) { return field(fieldLabel(label), input); }
        public Form link(JComponent link)     { return add(link, 10, GridBagConstraints.EAST, GridBagConstraints.NONE); }
        public Form status(JComponent status) { return add(status, 14, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL); }

        public Form buttons(JButton... buttons) {
            JPanel p = new JPanel(new GridLayout(1, buttons.length, 12, 0));
            p.setOpaque(false);
            for (JButton b : buttons) p.add(b);
            return add(p, 10, GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL);
        }

        public JPanel build() { return panel; }
    }

    /** Puts header + card(form) into the frame, sizes and centres it. */
    public static void apply(JFrame frame, String windowTitle, String title, String subtitle, JComponent form) {
        frame.setTitle(windowTitle);
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(PAGE_BG);
        root.add(header(title, subtitle), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));
        JPanel card = card();
        card.add(form, BorderLayout.CENTER);
        body.add(card, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);

        frame.setContentPane(root);
        frame.pack();
        fitWidth(frame);
        frame.setLocationRelativeTo(null);
    }
}
