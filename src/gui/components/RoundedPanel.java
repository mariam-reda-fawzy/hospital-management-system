package gui.components;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;

/** A panel with rounded corners, an optional soft shadow, stroke and gradient. */
public class RoundedPanel extends JPanel {

    public static final int SHADOW = 5;

    private final int arc;
    private Color fill;
    private Color stroke;
    private Color gradientEnd;
    private boolean shadow;
    private Insets padding = new Insets(0, 0, 0, 0);

    public RoundedPanel(LayoutManager layout, Color fill, int arc) {
        super(layout);
        this.fill = fill;
        this.arc = arc;
        setOpaque(false);
    }

    public RoundedPanel withShadow() {
        shadow = true;
        applyPadding();
        return this;
    }

    public RoundedPanel withStroke(Color stroke) {
        this.stroke = stroke;
        repaint();
        return this;
    }

    public RoundedPanel withGradient(Color end) {
        this.gradientEnd = end;
        repaint();
        return this;
    }

    public RoundedPanel padding(int top, int left, int bottom, int right) {
        padding = new Insets(top, left, bottom, right);
        applyPadding();
        return this;
    }

    public RoundedPanel padding(int all) {
        return padding(all, all, all, all);
    }

    public void setFill(Color fill) {
        this.fill = fill;
        repaint();
    }

    protected int shadowSize() {
        return shadow ? SHADOW : 0;
    }

    protected int arc() {
        return arc;
    }

    /** The rounded body shape (inside the shadow area). */
    protected Shape bodyShape() {
        int s = shadowSize();
        return new RoundRectangle2D.Float(s, s, getWidth() - 2f * s - 1, getHeight() - 2f * s - 1, arc, arc);
    }

    private void applyPadding() {
        int s = shadowSize();
        setBorder(new EmptyBorder(padding.top + s, padding.left + s, padding.bottom + s, padding.right + s));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        int s = shadowSize();
        if (shadow) {
            for (int i = s; i >= 1; i--) {
                g2.setColor(new Color(13, 71, 86, 6));
                g2.fill(new RoundRectangle2D.Float(s - i, s - i + 2, w - 2f * s + 2f * i,
                        h - 2f * s + 2f * i - 2, arc + i * 2f, arc + i * 2f));
            }
        }
        Shape body = bodyShape();
        if (fill != null) {
            if (gradientEnd != null) {
                g2.setPaint(new GradientPaint(0, 0, fill, w, h, gradientEnd));
            } else {
                g2.setColor(fill);
            }
            g2.fill(body);
        }
        if (stroke != null) {
            g2.setColor(stroke);
            g2.draw(body);
        }
        g2.dispose();
    }
}
