package gui.components;

import gui.theme.Palette;
import gui.theme.Typography;

import javax.swing.JComponent;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/** Animated donut chart with a legend on the right. */
public class DonutChart extends JComponent {

    public record Slice(String label, double value, Color color) {
    }

    private List<Slice> slices = List.of();
    private String centerValue = "";
    private String centerLabel = "";
    private float progress = 1f;
    private Timer timer;

    public DonutChart() {
        setOpaque(false);
        setPreferredSize(new Dimension(340, 220));
    }

    public void setData(List<Slice> slices, String centerValue, String centerLabel) {
        this.slices = List.copyOf(slices);
        this.centerValue = centerValue;
        this.centerLabel = centerLabel;
        if (timer != null) {
            timer.stop();
        }
        progress = 0f;
        timer = new Timer(15, e -> {
            progress = Math.min(1f, progress + 0.045f);
            repaint();
            if (progress >= 1f) {
                timer.stop();
            }
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        boolean legendRight = w >= 330;
        int areaW = legendRight ? (int) (w * 0.5) : w;
        double diameter = Math.max(60, Math.min(areaW - 16, h - 16));
        double thickness = diameter * 0.17;
        double cx = areaW / 2.0;
        double cy = h / 2.0;
        double r = diameter / 2 - thickness / 2;

        g2.setStroke(new BasicStroke((float) thickness));
        g2.setColor(Palette.ICE_SOFT);
        g2.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));

        double total = slices.stream().mapToDouble(Slice::value).sum();
        double eased = 1 - Math.pow(1 - progress, 3);
        if (total > 0) {
            double start = 90;
            g2.setStroke(new BasicStroke((float) thickness, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
            for (Slice s : slices) {
                double extent = -360 * (s.value() / total) * eased;
                if (s.value() > 0) {
                    g2.setColor(s.color());
                    g2.draw(new Arc2D.Double(cx - r, cy - r, r * 2, r * 2, start, extent, Arc2D.OPEN));
                }
                start += extent;
            }
        }

        g2.setFont(Typography.H1);
        g2.setColor(Palette.INK);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(centerValue, (float) (cx - fm.stringWidth(centerValue) / 2.0), (float) (cy + 4));
        g2.setFont(Typography.SMALL);
        g2.setColor(Palette.MUTED);
        fm = g2.getFontMetrics();
        g2.drawString(centerLabel, (float) (cx - fm.stringWidth(centerLabel) / 2.0), (float) (cy + 22));

        if (legendRight) {
            int x = areaW + 8;
            int rowH = 40;
            int y = (int) (cy - slices.size() * rowH / 2.0);
            for (Slice s : slices) {
                g2.setColor(s.color());
                g2.fill(new RoundRectangle2D.Float(x, y + 4, 12, 12, 5, 5));
                g2.setFont(Typography.BODY_BOLD);
                g2.setColor(Palette.INK);
                g2.drawString(s.label(), x + 22, y + 15);
                g2.setFont(Typography.SMALL);
                g2.setColor(Palette.MUTED);
                double pct = total > 0 ? s.value() * 100 / total : 0;
                g2.drawString(String.format("%,.0f  ·  %.0f%%", s.value(), pct), x + 22, y + 32);
                y += rowH;
            }
        }
        g2.dispose();
    }
}
