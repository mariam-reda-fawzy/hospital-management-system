package gui.components;

import gui.theme.Palette;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/** Scroll panes with slim, modern scroll bars. */
public final class Scroll {

    private Scroll() {
    }

    public static JScrollPane of(Component view) {
        return of(view, null);
    }

    public static JScrollPane of(Component view, Color background) {
        JScrollPane pane = new JScrollPane(view);
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.setViewportBorder(null);
        if (background == null) {
            pane.setOpaque(false);
            pane.getViewport().setOpaque(false);
        } else {
            pane.setBackground(background);
            pane.getViewport().setBackground(background);
        }
        style(pane.getVerticalScrollBar());
        style(pane.getHorizontalScrollBar());
        return pane;
    }

    private static void style(JScrollBar bar) {
        bar.setUI(new SlimScrollBarUI());
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(10, 10));
        bar.setUnitIncrement(18);
    }

    private static final class SlimScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(0xC6DADF);
            trackColor = new Color(0, 0, 0, 0);
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return zeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return zeroButton();
        }

        private JButton zeroButton() {
            JButton b = new JButton();
            Dimension zero = new Dimension(0, 0);
            b.setPreferredSize(zero);
            b.setMinimumSize(zero);
            b.setMaximumSize(zero);
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle bounds) {
            // transparent track
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isThumbRollover() || isDragging ? Palette.alpha(Palette.TEAL, 140) : thumbColor);
            int arc = Math.min(r.width, r.height) - 4;
            g2.fill(new RoundRectangle2D.Float(r.x + 2, r.y + 2, r.width - 4, r.height - 4, arc, arc));
            g2.dispose();
        }
    }
}
