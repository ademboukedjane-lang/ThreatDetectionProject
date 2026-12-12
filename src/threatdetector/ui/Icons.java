package threatdetector.ui;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/** All icons are painted with Java2D so no image files are needed. */
public final class Icons {
    private Icons() {}

    /** Shield with a padlock or a check mark inside. */
    public static final class Shield implements Icon {
        private final int w, h;
        private final boolean lock;

        public Shield(int w, int h, boolean lock) {
            this.w = w;
            this.h = h;
            this.lock = lock;
        }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = Theme.aa(g);
            g2.translate(x, y);
            Path2D p = new Path2D.Double();
            p.moveTo(w / 2.0, 1);
            p.lineTo(w - 2, h * 0.14);
            p.lineTo(w - 2, h * 0.52);
            p.quadTo(w - 3, h * 0.84, w / 2.0, h - 1);
            p.quadTo(3, h * 0.84, 2, h * 0.52);
            p.lineTo(2, h * 0.14);
            p.closePath();
            g2.setPaint(new GradientPaint(0, 0, new Color(10, 60, 150), 0, h, new Color(5, 25, 80)));
            g2.fill(p);
            g2.setColor(Theme.ACCENT);
            g2.setStroke(new BasicStroke(Math.max(2f, w / 18f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(p);
            g2.setColor(Theme.CYAN);
            if (lock) {
                double bw = w * 0.38, bh = h * 0.26;
                double bx = (w - bw) / 2, by = h * 0.42;
                g2.fill(new RoundRectangle2D.Double(bx, by, bw, bh, 6, 6));
                g2.setStroke(new BasicStroke(w / 14f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Arc2D.Double(bx + bw * 0.15, by - bh * 0.7, bw * 0.7, bh * 1.1, 0, 180, Arc2D.OPEN));
                g2.setColor(Theme.PANEL_DARK);
                g2.fill(new Ellipse2D.Double(w / 2.0 - 3, by + bh * 0.3, 6, 6));
            } else {
                g2.setStroke(new BasicStroke(w / 8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new java.awt.geom.Line2D.Double(w * 0.30, h * 0.46, w * 0.45, h * 0.60));
                g2.draw(new java.awt.geom.Line2D.Double(w * 0.45, h * 0.60, w * 0.72, h * 0.32));
            }
            g2.dispose();
        }
    }

    public enum Nav { HOME, HISTORY, SETTINGS, ABOUT }

    /** Small white icons for the sidebar buttons. */
    public static final class NavIcon implements Icon {
        private final Nav kind;

        public NavIcon(Nav kind) { this.kind = kind; }

        @Override public int getIconWidth() { return 26; }
        @Override public int getIconHeight() { return 26; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = Theme.aa(g);
            g2.translate(x, y);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (kind) {
                case HOME: {
                    Path2D roof = new Path2D.Double();
                    roof.moveTo(2, 13); roof.lineTo(13, 3); roof.lineTo(24, 13);
                    g2.draw(roof);
                    g2.fillRect(6, 13, 14, 10);
                    break;
                }
                case HISTORY:
                    g2.draw(new Ellipse2D.Double(3, 3, 20, 20));
                    g2.draw(new java.awt.geom.Line2D.Double(13, 7, 13, 13));
                    g2.draw(new java.awt.geom.Line2D.Double(13, 13, 18, 16));
                    break;
                case SETTINGS:
                    g2.draw(new Ellipse2D.Double(8, 8, 10, 10));
                    for (int i = 0; i < 8; i++) {
                        double a = Math.PI * i / 4;
                        g2.draw(new java.awt.geom.Line2D.Double(13 + Math.cos(a) * 8, 13 + Math.sin(a) * 8,
                                13 + Math.cos(a) * 11.5, 13 + Math.sin(a) * 11.5));
                    }
                    break;
                default:
                    g2.fill(new Ellipse2D.Double(2, 2, 22, 22));
                    g2.setColor(Theme.PANEL);
                    g2.fillOval(11, 6, 4, 4);
                    g2.fillRect(11, 11, 4, 8);
                    break;
            }
            g2.dispose();
        }
    }

    public static final class Magnifier implements Icon {
        @Override public int getIconWidth() { return 28; }
        @Override public int getIconHeight() { return 28; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = Theme.aa(g);
            g2.translate(x, y);
            g2.setColor(Theme.ON_ACCENT);
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new Ellipse2D.Double(3, 3, 16, 16));
            g2.draw(new java.awt.geom.Line2D.Double(17, 17, 25, 25));
            g2.dispose();
        }
    }


    /**
     * Logo: a small security robot aiming a blaster at a target (the threat).
     * Drawn on a 100 x 72 grid and scaled to w x h.
     */
    public static final class Robot implements Icon {
        private final int w, h;
        private double phase;   // animation time

        /** Advances the guard animation by one frame. */
        public void tick() { phase += 0.07; }

        public Robot(int w, int h) {
            this.w = w;
            this.h = h;
        }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = Theme.aa(g);
            g2.translate(x, y);
            double s = Math.min(w / 100.0, h / 72.0) * 0.95;
            g2.translate((w - 100 * s) / 2, (h - 72 * s) / 2);
            g2.scale(s, s);

            Color metal = Theme.DARK ? Theme.mix(Theme.ACCENT, Theme.PANEL, 0.55) : Theme.mix(Theme.ACCENT, Color.WHITE, 0.25);
            Color metalDark = Theme.DARK ? Theme.mix(Theme.ACCENT, Theme.BG, 0.75) : Theme.mix(Theme.ACCENT, Color.BLACK, 0.35);
            Color edge = Theme.ACCENT;
            Color glow = Theme.HILITE;
            Color gun = Theme.DARK ? Theme.mix(Theme.MUTED, Theme.BG, 0.35) : new Color(51, 65, 85);
            Color hot = Theme.DANGER;

            BasicStroke thin = new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);

            double look = Math.sin(phase) * 2.2;          // head looks left / right
            double aim = Math.sin(phase * 0.7) * 0.13;    // weapon sweeps up / down
            java.awt.geom.AffineTransform still = g2.getTransform();

            // ---- target + laser (drawn first, behind the robot) ----
            g2.rotate(aim, 45, 38);
            g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[] {3f, 2.5f}, 0f));
            g2.setColor(new Color(hot.getRed(), hot.getGreen(), hot.getBlue(), 230));
            g2.draw(new java.awt.geom.Line2D.Double(73, 29, 88, 22));
            g2.setStroke(thin);
            g2.setColor(hot);
            g2.draw(new Ellipse2D.Double(85.5, 15.5, 13, 13));
            g2.draw(new Ellipse2D.Double(89.5, 19.5, 5, 5));
            g2.draw(new java.awt.geom.Line2D.Double(92, 12, 92, 16));
            g2.draw(new java.awt.geom.Line2D.Double(92, 28, 92, 32));
            g2.draw(new java.awt.geom.Line2D.Double(82, 22, 86, 22));
            g2.draw(new java.awt.geom.Line2D.Double(98, 22, 100, 22));
            g2.fill(new Ellipse2D.Double(91, 21, 2, 2));

            g2.setTransform(still);

            // ---- legs ----
            g2.setColor(metalDark);
            g2.fill(new RoundRectangle2D.Double(21, 56, 8, 14, 3, 3));
            g2.fill(new RoundRectangle2D.Double(35, 56, 8, 14, 3, 3));
            g2.fill(new RoundRectangle2D.Double(18, 67, 14, 5, 3, 3));
            g2.fill(new RoundRectangle2D.Double(32, 67, 14, 5, 3, 3));

            // ---- back arm (hangs down) ----
            g2.setColor(metalDark);
            g2.fill(new RoundRectangle2D.Double(10, 36, 7, 18, 5, 5));

            // ---- body ----
            g2.setPaint(new GradientPaint(0, 32, metal, 0, 58, metalDark));
            g2.fill(new RoundRectangle2D.Double(15, 32, 34, 27, 9, 9));
            g2.setColor(edge);
            g2.setStroke(thin);
            g2.draw(new RoundRectangle2D.Double(15, 32, 34, 27, 9, 9));
            // chest lamp
            g2.setColor(glow);
            g2.fill(new Ellipse2D.Double(29, 40, 6, 6));
            g2.setColor(new Color(glow.getRed(), glow.getGreen(), glow.getBlue(), 90));
            g2.fill(new Ellipse2D.Double(26.5, 37.5, 11, 11));
            g2.setColor(edge);
            g2.draw(new java.awt.geom.Line2D.Double(22, 52, 42, 52));

            // ---- neck + head ----
            g2.setColor(metalDark);
            g2.fill(new RoundRectangle2D.Double(28, 27, 8, 6, 2, 2));
            java.awt.geom.AffineTransform body0 = g2.getTransform();
            g2.translate(look * 0.6, 0);
            g2.setPaint(new GradientPaint(0, 8, metal, 0, 28, metalDark));
            g2.fill(new RoundRectangle2D.Double(17, 8, 30, 20, 9, 9));
            g2.setColor(edge);
            g2.draw(new RoundRectangle2D.Double(17, 8, 30, 20, 9, 9));
            // antenna
            g2.draw(new java.awt.geom.Line2D.Double(32, 8, 32, 2.5));
            g2.setColor(hot);
            g2.fill(new Ellipse2D.Double(29.8, 0, 4.4, 4.4));
            // visor + eyes
            g2.setColor(Theme.DARK ? Theme.BG : new Color(15, 23, 42));
            g2.fill(new RoundRectangle2D.Double(21, 13, 22, 9, 6, 6));
            g2.setColor(glow);
            g2.fill(new Ellipse2D.Double(25 + look, 15.2, 4.6, 4.6));
            g2.fill(new Ellipse2D.Double(34.4 + look, 15.2, 4.6, 4.6));
            // ear bolts
            g2.setColor(edge);
            g2.fill(new RoundRectangle2D.Double(13.5, 15, 3.5, 6, 2, 2));
            g2.fill(new RoundRectangle2D.Double(47, 15, 3.5, 6, 2, 2));

            g2.setTransform(body0);
            g2.rotate(aim, 45, 38);

            // ---- shooting arm (straight, aiming at the target) ----
            Path2D arm = new Path2D.Double();
            arm.moveTo(44, 36);
            arm.lineTo(57, 33.5);
            arm.lineTo(58.5, 38.5);
            arm.lineTo(45, 42);
            arm.closePath();
            g2.setColor(metalDark);
            g2.fill(arm);
            g2.setColor(edge);
            g2.draw(arm);
            g2.setColor(metal);
            g2.fill(new Ellipse2D.Double(41, 34, 8, 8));       // shoulder joint
            g2.setColor(edge);
            g2.draw(new Ellipse2D.Double(41, 34, 8, 8));

            // ---- blaster ----
            Path2D body = new Path2D.Double();
            body.moveTo(55, 30);
            body.lineTo(70, 27.5);
            body.lineTo(72, 31);
            body.lineTo(70.5, 34.5);
            body.lineTo(56, 37.5);
            body.closePath();
            g2.setColor(gun);
            g2.fill(body);
            g2.setColor(edge);
            g2.draw(body);
            // grip
            Path2D grip = new Path2D.Double();
            grip.moveTo(57, 36.5);
            grip.lineTo(62.5, 35.5);
            grip.lineTo(61, 45);
            grip.lineTo(56, 45.5);
            grip.closePath();
            g2.setColor(gun);
            g2.fill(grip);
            g2.setColor(edge);
            g2.draw(grip);
            // barrel tip + muzzle flash
            g2.setColor(glow);
            g2.fill(new RoundRectangle2D.Double(69.5, 28, 4, 5, 2, 2));
            g2.setColor(new Color(hot.getRed(), hot.getGreen(), hot.getBlue(), 120));
            g2.fill(new Ellipse2D.Double(71.5, 26.5, 7, 7));
            g2.setColor(hot);
            g2.fill(new Ellipse2D.Double(73.3, 28.3, 3.4, 3.4));

            g2.dispose();
        }
    }

    /** Small "paint palette" icon for the theme button. */
    public static final class ThemeIcon implements Icon {
        private final int size;

        public ThemeIcon(int size) { this.size = size; }

        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = Theme.aa(g);
            g2.translate(x, y);
            double d = size - 4;
            Ellipse2D circle = new Ellipse2D.Double(2, 2, d, d);
            // left half = dark, right half = light  (dark / light theme symbol)
            g2.setColor(Theme.TEXT);
            g2.fill(new Arc2D.Double(2, 2, d, d, 90, 180, Arc2D.PIE));
            g2.setColor(Theme.ACCENT);
            g2.fill(new Arc2D.Double(2, 2, d, d, 270, 180, Arc2D.PIE));
            g2.setColor(Theme.TEXT);
            g2.setStroke(new BasicStroke(1.6f));
            g2.draw(circle);
            g2.dispose();
        }
    }

    /** Round radio indicator that follows the button's selected state. */
    public static final class Radio implements Icon {
        @Override public int getIconWidth() { return 24; }
        @Override public int getIconHeight() { return 24; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = Theme.aa(g);
            g2.translate(x, y);
            boolean sel = c instanceof javax.swing.AbstractButton && ((javax.swing.AbstractButton) c).isSelected();
            g2.setColor(Theme.ACCENT);
            g2.setStroke(new BasicStroke(2.2f));
            g2.draw(new Ellipse2D.Double(2, 2, 20, 20));
            if (sel) {
                g2.fill(new Ellipse2D.Double(7, 7, 10, 10));
            }
            g2.dispose();
        }
    }

    public static final class Dot implements Icon {
        private final Color color;

        public Dot(Color color) { this.color = color; }

        @Override public int getIconWidth() { return 14; }
        @Override public int getIconHeight() { return 14; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = Theme.aa(g);
            g2.setColor(color);
            g2.fill(new Ellipse2D.Double(x + 1, y + 1, 12, 12));
            g2.dispose();
        }
    }
}

