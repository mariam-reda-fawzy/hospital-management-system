package gui.components;

import gui.theme.Palette;
import gui.theme.Typography;

import javax.swing.JComponent;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.function.DoubleFunction;

/** Animated vertical bar chart drawn with Java2D. */
public class BarChart extends JComponent {

    public record Bar(String label, double value, Color color) {
    }

    private List<Bar> bars = List.of();
    private DoubleFunction<String> formatter = v -> String.format("%,.0f", v);
    private String emptyText = "Nothing to chart yet";
    private float progress = 1f;
    private Timer timer;

    public BarChart() {
        setOpaque(false);
        setPreferredSize(new Dimension(360, 220));
        setFont(Typography.SMALL);
    }

    public void setBars(List<Bar> bars) {
        this.bars = List.copyOf(bars);
        animate();
    }

    public void setFormatter(DoubleFunction<String> formatter) {
        this.formatter = formatter;
    }

    public void setEmptyText(String emptyText) {
        this.emptyText = emptyText;
    }

    private void animate() {
        if (timer != null) {
            timer.stop();
        }
        progress = 0f;
        timer = new Timer(15, e -> {
            progress = Math.min(1f, progress + 0.05f);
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
        double max = bars.stream().mapToDouble(Bar::value).max().orElse(0);
        if (bars.isEmpty() || max <= 0) {
            g2.setFont(Typography.SMALL);
            g2.setColor(Palette.MUTED);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(emptyText, (w - fm.stringWidth(emptyText)) / 2, h / 2);
            g2.dispose();
            return;
        }

        int top = 24;
        int bottom = 30;
        int side = 4;
        int chartH = h - top - bottom;

        g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{4, 4}, 0));
        g2.setColor(Palette.LINE);
        for (int i = 0; i <= 3; i++) {
            int y = top + chartH * i / 3;
            g2.drawLine(side, y, w - side, y);
        }
        g2.setStroke(new BasicStroke(1f));

        double eased = 1 - Math.pow(1 - progress, 3);
        int n = bars.size();
        double slot = (w - side * 2) / (double) n;
        double barW = Math.min(46, slot * 0.56);

        for (int i = 0; i < n; i++) {
            Bar bar = bars.get(i);
            double bh = chartH * (bar.value() / max) * eased;
            if (bar.value() > 0) {
                bh = Math.max(bh, 4);
            }
            double x = side + slot * i + (slot - barW) / 2;
            double y = top + chartH - bh;
            if (bh > 0) {
                g2.setPaint(new GradientPaint((float) x, (float) y, bar.color(),
                        (float) x, top + chartH, Palette.mix(bar.color(), Palette.WHITE, 0.35)));
                g2.fill(new RoundRectangle2D.Double(x, y, barW, bh, 12, 12));
                if (bh > 12) {
                    g2.fill(new Rectangle2D.Double(x, y + bh / 2, barW, bh / 2));
                }
            }

            g2.setFont(Typography.SMALL_BOLD);
            g2.setColor(Palette.alpha(Palette.INK, (int) (255 * eased)));
            FontMetrics fm = g2.getFontMetrics();
            String value = formatter.apply(bar.value());
            g2.drawString(value, (float) (x + (barW - fm.stringWidth(value)) / 2), (float) (y - 7));

            g2.setFont(Typography.SMALL);
            g2.setColor(Palette.MUTED);
            fm = g2.getFontMetrics();
            String label = ellipsize(bar.label(), fm, (int) slot - 4);
            g2.drawString(label, (float) (side + slot * i + (slot - fm.stringWidth(label)) / 2), top + chartH + 20);
        }
        g2.dispose();
    }

    static String ellipsize(String text, FontMetrics fm, int width) {
        if (fm.stringWidth(text) <= width) {
            return text;
        }
        String dots = "…";
        int end = text.length();
        while (end > 0 && fm.stringWidth(text.substring(0, end) + dots) > width) {
            end--;
        }
        return text.substring(0, end) + dots;
    }
}
