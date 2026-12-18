package gui.components;

import gui.theme.Palette;

import javax.swing.JComponent;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/** The "Mediora" logo: a teal tile with a white cross and a coral pulse dot. */
public class BrandMark extends JComponent {

    private final int size;

    public BrandMark(int size) {
        this.size = size;
        Dimension d = new Dimension(size, size);
        setPreferredSize(d);
        setMinimumSize(d);
        setMaximumSize(d);
        setOpaque(false);
    }

    public static Image image(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        paintMark(g2, 0, 0, size);
        g2.dispose();
        return img;
    }

    static void paintMark(Graphics2D g2, int x, int y, int size) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(x, y, Palette.TEAL, x + size, y + size, Palette.TEAL_DEEP));
        g2.fill(new RoundRectangle2D.Float(x, y, size, size, size * 0.36f, size * 0.36f));
        g2.setColor(Palette.WHITE);
        float bar = size * 0.2f;
        float len = size * 0.56f;
        float c = size / 2f;
        g2.fill(new RoundRectangle2D.Float(x + c - bar / 2, y + c - len / 2, bar, len, bar * 0.6f, bar * 0.6f));
        g2.fill(new RoundRectangle2D.Float(x + c - len / 2, y + c - bar / 2, len, bar, bar * 0.6f, bar * 0.6f));
        float dot = size * 0.22f;
        g2.setColor(Palette.CORAL);
        g2.fill(new Ellipse2D.Float(x + size - dot * 1.25f, y + dot * 0.25f, dot, dot));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        paintMark(g2, (getWidth() - size) / 2, (getHeight() - size) / 2, size);
        g2.dispose();
    }
}
