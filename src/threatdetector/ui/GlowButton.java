package threatdetector.ui;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;

/** Rounded button. primary = bright blue gradient (Scan), otherwise a dark outlined button. */
public class GlowButton extends JButton {
    private final boolean primary;

    public GlowButton(String text, boolean primary) {
        super(text);
        this.primary = primary;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setForeground(Theme.TEXT);
        setFont(Theme.font(Font.BOLD, primary ? 22 : 15));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.aa(g);
        boolean on = isEnabled();
        boolean hover = getModel().isRollover() && on;
        boolean down = getModel().isPressed() && on;
        int w = getWidth() - 1, h = getHeight() - 1;
        if (primary) {
            Color top = on ? Theme.mix(Theme.CYAN, Color.WHITE, 0.12) : Theme.mix(Theme.CYAN, Theme.PANEL, 0.65);
            Color bottom = on ? Theme.mix(Theme.ACCENT, Color.BLACK, 0.22) : Theme.mix(Theme.ACCENT, Theme.PANEL, 0.75);
            if (hover) { top = Theme.mix(top, Color.WHITE, 0.15); bottom = Theme.mix(bottom, Color.WHITE, 0.15); }
            if (down) { top = Theme.mix(top, Color.BLACK, 0.15); bottom = Theme.mix(bottom, Color.BLACK, 0.15); }
            g2.setPaint(new GradientPaint(0, 0, top, 0, h, bottom));
            g2.fillRoundRect(0, 0, w, h, 18, 18);
            g2.setColor(on ? Theme.mix(Theme.CYAN, Color.WHITE, 0.45) : Theme.BORDER);
            g2.drawRoundRect(0, 0, w, h, 18, 18);
            setForeground(on ? Theme.ON_ACCENT : Theme.mix(Theme.ON_ACCENT, Theme.PANEL, 0.45));
        } else {
            Color base = Theme.CYAN;

            Color fill = down
                    ? Theme.mix(base, Color.BLACK, 0.20)
                    : hover
                        ? Theme.mix(base, Color.WHITE, 0.15)
                        : base;

            g2.setColor(fill);
            g2.fillRoundRect(0, 0, w, h, 14, 14);

            g2.setColor(Theme.CYAN);
            g2.drawRoundRect(0, 0, w, h, 14, 14);

            setForeground(Theme.PANEL_DARK);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
