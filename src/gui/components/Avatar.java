package gui.components;

import gui.theme.Palette;
import gui.theme.Typography;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;

/** Circular avatar showing a person's initials on a colour derived from their name. */
public class Avatar extends JComponent {

    private String person;
    private final int size;

    public Avatar(String person, int size) {
        this.person = person;
        this.size = size;
        Dimension d = new Dimension(size, size);
        setPreferredSize(d);
        setMinimumSize(d);
        setMaximumSize(d);
        setOpaque(false);
    }

    public void setPerson(String person) {
        this.person = person;
        repaint();
    }

    public static String initials(String name) {
        if (name == null || name.isBlank()) {
            return "?";
        }
        String[] parts = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length && sb.length() < 2; i++) {
            if (!parts[i].isEmpty() && Character.isLetter(parts[i].charAt(0))) {
                sb.append(Character.toUpperCase(parts[i].charAt(0)));
            }
        }
        return sb.length() == 0 ? "?" : sb.toString();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int x = (getWidth() - size) / 2;
        int y = (getHeight() - size) / 2;
        Color c = Palette.accentFor(person);
        g2.setPaint(new GradientPaint(x, y, Palette.mix(c, Palette.WHITE, 0.22), x + size, y + size, c));
        g2.fill(new Ellipse2D.Float(x, y, size, size));
        g2.setFont(Typography.font(Font.BOLD, Math.max(10, (int) (size * 0.38))));
        g2.setColor(Palette.WHITE);
        FontMetrics fm = g2.getFontMetrics();
        String text = initials(person);
        g2.drawString(text, x + (size - fm.stringWidth(text)) / 2, y + (size - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
