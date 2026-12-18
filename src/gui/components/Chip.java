package gui.components;

import gui.theme.Palette;
import gui.theme.Typography;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/** A small pill used for statuses (Paid, Low stock, Active...). */
public class Chip extends JComponent {

    public enum Kind {
        SUCCESS(Palette.ICE, Palette.TEAL_DARK),
        WARNING(Palette.BLUSH, Palette.CORAL_DARK),
        DANGER(Palette.CORAL, Palette.WHITE),
        INFO(Palette.ICE_SOFT, Palette.TEAL_DEEP),
        NEUTRAL(new Color(0xECF1F2), Palette.MUTED),
        SOLID(Palette.TEAL, Palette.WHITE);

        private final Color background;
        private final Color foreground;

        Kind(Color background, Color foreground) {
            this.background = background;
            this.foreground = foreground;
        }

        public Color background() {
            return background;
        }

        public Color foreground() {
            return foreground;
        }
    }

    private static final Font FONT = Typography.font(Font.BOLD, 11);

    private String text;
    private Kind kind;

    public Chip(String text, Kind kind) {
        this.text = text;
        this.kind = kind;
        setFont(FONT);
        setOpaque(false);
        getAccessibleContext().setAccessibleName(text);
    }

    public void setChip(String text, Kind kind) {
        this.text = text;
        this.kind = kind;
        getAccessibleContext().setAccessibleName(text);
        revalidate();
        repaint();
    }

    /** A bare JComponent has no accessible context, so give the chip one that reads as a label. */
    @Override
    public javax.accessibility.AccessibleContext getAccessibleContext() {
        if (accessibleContext == null) {
            accessibleContext = new AccessibleJComponent() {
                @Override
                public javax.accessibility.AccessibleRole getAccessibleRole() {
                    return javax.accessibility.AccessibleRole.LABEL;
                }
            };
        }
        return accessibleContext;
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(text) + 30, fm.getHeight() + 8);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Dimension p = getPreferredSize();
        int ch = p.height;
        int y = (getHeight() - ch) / 2;
        g2.setColor(kind.background());
        g2.fill(new RoundRectangle2D.Float(0, y, p.width, ch, ch, ch));
        g2.setColor(kind.foreground());
        g2.fill(new Ellipse2D.Float(9, y + ch / 2f - 3, 6, 6));
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, 20, y + (ch - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
