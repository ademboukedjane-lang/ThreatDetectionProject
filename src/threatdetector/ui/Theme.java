package threatdetector.ui;

import threatdetector.model.RiskLevel;

import javax.swing.JButton;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.JComponent;
import javax.swing.border.LineBorder;
import javax.swing.text.JTextComponent;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.util.HashMap;
import java.util.Map;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Rectangle;

/** Colors, fonts and small painting helpers shared by all UI classes. */
public final class Theme {
    private Theme() {}

    // ------------------------------------------------------------------
    //  Colour tokens. They are plain static fields that change when the
    //  user picks another theme (see use(Palette) / remap(...)).
    // ------------------------------------------------------------------
    public static Color BG, PANEL, PANEL_DARK, FIELD, ROW_A, ROW_B, ROW_SEL, BORDER;
    public static Color ACCENT, CYAN, TEXT, MUTED;
    /** Fill of the progress bars, color of the highlighted title words, text on accent buttons. */
    public static Color BAR, HILITE, ON_ACCENT;
    /** Normal / hover / pressed fill of the secondary buttons, table header, bar track, scrollbar thumb, soft text. */
    public static Color BTN, BTN_HOVER, BTN_DOWN, HEADER, TRACK, THUMB, SOFT;
    public static boolean DARK = true;

    // Risk colors are the same in every theme.
    public static final Color OK = new Color(34, 197, 94);
    public static final Color WARN = new Color(245, 158, 11);
    public static final Color DANGER = new Color(239, 68, 68);
    public static final Color UNKNOWN = new Color(148, 163, 184);

    /** One complete color set. Order of the array = order of the TOKENS below. */
    public static final class Palette {
        public final String name;
        public final boolean dark;
        final Color[] c;

        Palette(String name, boolean dark, String... hex) {
            this.name = name;
            this.dark = dark;
            this.c = new Color[hex.length];
            for (int i = 0; i < hex.length; i++) c[i] = Color.decode(hex[i]);
            // Every token must have its own value so that colors can be swapped by value.
            for (int i = 0; i < c.length; i++) {
                for (int j = 0; j < i; j++) {
                    while (c[i].equals(c[j])) {
                        c[i] = new Color(c[i].getRed(), c[i].getGreen(), Math.min(255, c[i].getBlue() + 1));
                        if (c[i].getBlue() == 255 && c[i].equals(c[j])) {
                            c[i] = new Color(c[i].getRed(), Math.max(0, c[i].getGreen() - 1), 254);
                        }
                    }
                }
            }
        }
    }

    // BG, PANEL, ACCENT, CYAN(second accent), TEXT, BORDER, PANEL_DARK, FIELD, ROW_A, ROW_B, ROW_SEL,
    // MUTED, BAR, HILITE, ON_ACCENT, BTN, BTN_HOVER, BTN_DOWN, HEADER, TRACK, THUMB, SOFT
    public static final Palette OBSIDIAN = new Palette("Obsidian Blue", true,
            "#0B0F19", "#151C2C", "#3B82F6", "#06B6D4", "#F8FAFC", "#2A3F66", "#0F1524", "#0D1320",
            "#111828", "#17203A", "#1E3A6B", "#94A3B8", "#06B6D4", "#06B6D4", "#FFFFFF",
            "#1B2740", "#25375C", "#121B30", "#1A2540", "#243049", "#3A4D78", "#93C5FD");

    public static final Palette ALABASTER = new Palette("Alabaster Light", false,
            "#F8FAFC", "#FFFFFF", "#2563EB", "#DBEAFE", "#0F172A", "#E2E8F0", "#F1F5F9", "#FDFEFF",
            "#FFFFFF", "#F4F7FB", "#D6E6FD", "#64748B", "#2563EB", "#2563EB", "#FFFFFF",
            "#EFF6FF", "#E0ECFF", "#CFE2FF", "#E8F0FE", "#E6ECF5", "#B6C4D9", "#1D4ED8");

    public static final Palette EMERALD = new Palette("Midnight Emerald", true,
            "#090D16", "#10251F", "#00D878", "#34E6A0", "#F3F4F6", "#245443",
            "#0B1915", "#10231C", "#123027", "#183A2D", "#20513C",
            "#9CA3AF", "#00D878", "#00D878", "#042016",
            "#164B37", "#1D6548", "#103B2D", "#087F52",
            "#1F4938", "#287052", "#A7F3D0");
    public static final Palette[] PALETTES = { OBSIDIAN, ALABASTER, EMERALD };

    private static Palette current;
    private static final String PREF_KEY = "theme";

    static {
        Palette start = OBSIDIAN;
        try {
            String saved = java.util.prefs.Preferences.userNodeForPackage(Theme.class).get(PREF_KEY, OBSIDIAN.name);
            for (Palette p : PALETTES) if (p.name.equals(saved)) start = p;
        } catch (RuntimeException ignored) {
            // preferences not available: keep the default
        }
        use(start);
    }

    public static Palette current() { return current; }

    public static Palette next() {
        for (int i = 0; i < PALETTES.length; i++) {
            if (PALETTES[i] == current) return PALETTES[(i + 1) % PALETTES.length];
        }
        return PALETTES[0];
    }

    /** Switches every token to the given palette. Returns old color -> new color for remap(). */
    public static Map<Color, Color> use(Palette p) {
        Map<Color, Color> map = new HashMap<>();
        Color[] old = current == null ? null : tokens();

        BG = p.c[0]; PANEL = p.c[1]; ACCENT = p.c[2]; CYAN = p.c[3]; TEXT = p.c[4]; BORDER = p.c[5];
        PANEL_DARK = p.c[6]; FIELD = p.c[7]; ROW_A = p.c[8]; ROW_B = p.c[9]; ROW_SEL = p.c[10];
        MUTED = p.c[11]; BAR = p.c[12]; HILITE = p.c[13]; ON_ACCENT = p.c[14];
        BTN = p.c[15]; BTN_HOVER = p.c[16]; BTN_DOWN = p.c[17]; HEADER = p.c[18];
        TRACK = p.c[19]; THUMB = p.c[20]; SOFT = p.c[21];
        DARK = p.dark;

        if (old != null) {
            Color[] now = tokens();
            for (int i = 0; i < old.length; i++) map.putIfAbsent(old[i], now[i]);
            map.putIfAbsent(Color.WHITE, TEXT);       // literal white text follows the theme
        }
        current = p;
        try {
            java.util.prefs.Preferences.userNodeForPackage(Theme.class).put(PREF_KEY, p.name);
        } catch (RuntimeException ignored) {
            // not saved
        }
        return map;
    }

    private static Color[] tokens() {
        return new Color[] { BG, PANEL, ACCENT, CYAN, TEXT, BORDER, PANEL_DARK, FIELD, ROW_A, ROW_B, ROW_SEL,
                MUTED, BAR, HILITE, ON_ACCENT, BTN, BTN_HOVER, BTN_DOWN, HEADER, TRACK, THUMB, SOFT };
    }

    /** Implemented by components that keep their own copy of a theme color. */
    public interface Themed {
        void recolor(Map<Color, Color> map);
    }

    private static Color swap(Color c, Map<Color, Color> map) {
        Color n = c == null ? null : map.get(c);
        return n == null ? c : n;
    }

    /** Walks the component tree and replaces old theme colors by the new ones. */
    public static void remap(Component root, Map<Color, Color> map) {
        if (root == null) return;
        root.setForeground(swap(root.getForeground(), map));
        root.setBackground(swap(root.getBackground(), map));

        if (root instanceof Themed) ((Themed) root).recolor(map);

        if (root instanceof JTextComponent) {
            JTextComponent t = (JTextComponent) root;
            t.setCaretColor(swap(t.getCaretColor(), map));
            t.setSelectionColor(swap(t.getSelectionColor(), map));
        }
        if (root instanceof JComponent) {
            Border b = ((JComponent) root).getBorder();
            if (b instanceof LineBorder) {
                LineBorder lb = (LineBorder) b;
                ((JComponent) root).setBorder(new LineBorder(swap(lb.getLineColor(), map), lb.getThickness(), lb.getRoundedCorners()));
            }
        }
        if (root instanceof Container) {
            for (Component child : ((Container) root).getComponents()) remap(child, map);
        }
        root.repaint();
    }

    /** Blend a toward b (t = 0 gives a, t = 1 gives b). */
    public static Color mix(Color a, Color b, double t) {
        return new Color(
                (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    public static Color riskColor(RiskLevel level) {
        switch (level) {
            case LOW: return OK;
            case MEDIUM: return WARN;
            case HIGH: return DANGER;
            default: return UNKNOWN;
        }
    }

    public static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    public static Graphics2D aa(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    /** Horizontal progress bar drawn by hand (used by the table and the global bar). */
    public static void paintBar(Graphics2D g, int x, int y, int w, int h, int percent) {
        g.setColor(TRACK);
        g.fillRoundRect(x, y, w, h, h, h);
        int fill = Math.max(0, Math.min(100, percent)) * w / 100;
        if (fill > 0) {
            g.setColor(ACCENT);
            g.fillRoundRect(x, y, Math.max(fill, h), h, h, h);
        }
    }

    public static void styleScroll(JScrollPane sp) {
        sp.setBorder(null);
        sp.getViewport().setBackground(PANEL_DARK);
        sp.setBackground(PANEL_DARK);
        sp.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        sp.getHorizontalScrollBar().setUI(new DarkScrollBarUI());
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 10));
    }

    private static final class DarkScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            super.configureScrollBarColors();
            thumbColor = THUMB;
            trackColor = PANEL_DARK;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) { return zeroButton(); }

        @Override
        protected JButton createIncreaseButton(int orientation) { return zeroButton(); }

        private JButton zeroButton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, javax.swing.JComponent c, Rectangle r) {
            g.setColor(PANEL_DARK);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g, javax.swing.JComponent c, Rectangle r) {
            Graphics2D g2 = aa(g);
            g2.setColor(THUMB);
            g2.fillRoundRect(r.x + 1, r.y + 1, r.width - 2, r.height - 2, 8, 8);
            g2.dispose();
        }
    }

    public static Border pad(int t, int l, int b, int r) {
        return javax.swing.BorderFactory.createEmptyBorder(t, l, b, r);
    }
}

