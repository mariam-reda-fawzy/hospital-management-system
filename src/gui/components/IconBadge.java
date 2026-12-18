package gui.components;

import gui.theme.Palette;

import javax.swing.Icon;
import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/** An icon sitting on a soft coloured circle or rounded square. */
public class IconBadge extends JComponent {

    private String icon;
    private final int size;
    private Color background;
    private Color foreground;
    private final boolean circle;
    private boolean halo;

    public IconBadge(String icon, int size, Color background, Color foreground, boolean circle) {
        this.icon = icon;
        this.size = size;
        this.background = background;
        this.foreground = foreground;
        this.circle = circle;
        setOpaque(false);
        Dimension d = new Dimension(size, size);
        setPreferredSize(d);
        setMinimumSize(d);
        setMaximumSize(d);
    }

    /** Adds a faint outer ring, used for empty-state illustrations. */
    public IconBadge withHalo() {
        halo = true;
        return this;
    }

    public void setIcon(String icon) {
        this.icon = icon;
        repaint();
    }

    public void setColors(Color background, Color foreground) {
        this.background = background;
        this.foreground = foreground;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int x = (getWidth() - size) / 2;
        int y = (getHeight() - size) / 2;
        int inner = size;
        int offset = 0;
        if (halo) {
            g2.setColor(Palette.alpha(background, 110));
            g2.fill(new Ellipse2D.Float(x, y, size, size));
            inner = (int) (size * 0.72);
            offset = (size - inner) / 2;
        }
        g2.setColor(background);
        if (circle || halo) {
            g2.fill(new Ellipse2D.Float(x + offset, y + offset, inner, inner));
        } else {
            g2.fill(new RoundRectangle2D.Float(x, y, size, size, size * 0.34f, size * 0.34f));
        }
        int iconSize = (int) (inner * 0.5);
        Icon i = Icons.get(icon, iconSize, foreground);
        i.paintIcon(this, g2, x + offset + (inner - iconSize) / 2, y + offset + (inner - iconSize) / 2);
        g2.dispose();
    }
}
