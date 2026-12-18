package gui.components;

import gui.theme.Palette;
import gui.theme.Typography;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.util.List;

/** Horizontal progress steps (e.g. Booked → Checked in → In progress → Completed). */
public class Stepper extends JPanel {

    private final List<String> steps;
    private int reached;
    private boolean stopped;

    public Stepper(List<String> steps) {
        this.steps = List.copyOf(steps);
        setOpaque(false);
    }

    /**
     * @param reached index of the last step reached
     * @param stopped true when the flow ended early (cancelled, no show): drawn in coral
     */
    public void setState(int reached, boolean stopped) {
        this.reached = reached;
        this.stopped = stopped;
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < steps.size(); i++) {
            text.append(steps.get(i)).append(i <= reached ? " (done)" : "").append(i < steps.size() - 1 ? ", " : "");
        }
        getAccessibleContext().setAccessibleName("Progress: " + text);
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(260, 48);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int n = steps.size();
        float pad = 18;
        float span = (getWidth() - 2 * pad) / Math.max(1, n - 1);
        float cy = 12;
        Color on = stopped ? Palette.CORAL : Palette.TEAL;
        for (int i = 0; i < n - 1; i++) {
            float x1 = pad + i * span;
            g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(i < reached ? on : Palette.LINE);
            g2.draw(new Line2D.Float(x1 + 8, cy, x1 + span - 8, cy));
        }
        g2.setFont(Typography.TINY);
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < n; i++) {
            float x = pad + i * span;
            boolean done = i <= reached;
            g2.setColor(done ? on : Palette.WHITE);
            g2.fill(new Ellipse2D.Float(x - 7, cy - 7, 14, 14));
            g2.setStroke(new BasicStroke(1.6f));
            g2.setColor(done ? on : Palette.LINE);
            g2.draw(new Ellipse2D.Float(x - 7, cy - 7, 14, 14));
            if (i == reached) {
                g2.setColor(Palette.alpha(on, 60));
                g2.draw(new Ellipse2D.Float(x - 11, cy - 11, 22, 22));
            }
            String label = steps.get(i).toUpperCase();
            g2.setColor(done ? Palette.INK : Palette.MUTED);
            float tx = x - fm.stringWidth(label) / 2f;
            tx = Math.max(0, Math.min(tx, getWidth() - fm.stringWidth(label)));
            g2.drawString(label, tx, cy + 28);
        }
        g2.dispose();
    }
}
