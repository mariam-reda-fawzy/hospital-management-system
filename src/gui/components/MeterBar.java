package gui.components;

import gui.theme.Palette;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/** Thin rounded progress meter (payment progress, stock levels...). */
public class MeterBar extends JComponent {

    private double fraction;
    private Color color = Palette.TEAL;
    private Double marker;

    public MeterBar(int height) {
        setPreferredSize(new Dimension(120, height));
        setMinimumSize(new Dimension(40, height));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        setOpaque(false);
    }

    public void setValue(double fraction, Color color) {
        this.fraction = Math.max(0, Math.min(1, fraction));
        this.color = color;
        repaint();
    }

    /** Optional vertical tick (for example the reorder level). */
    public void setMarker(Double marker) {
        this.marker = marker;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g2.setColor(Palette.ICE_SOFT);
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));
        if (fraction > 0) {
            float fw = (float) Math.max(h, w * fraction);
            g2.setPaint(new GradientPaint(0, 0, Palette.mix(color, Palette.WHITE, 0.25), fw, 0, color));
            g2.fill(new RoundRectangle2D.Float(0, 0, fw, h, h, h));
        }
        if (marker != null) {
            int mx = (int) (w * Math.max(0, Math.min(1, marker)));
            g2.setColor(Palette.alpha(Palette.TEAL_DEEP, 120));
            g2.fillRect(Math.min(mx, w - 2), 0, 2, h);
        }
        g2.dispose();
    }
}
