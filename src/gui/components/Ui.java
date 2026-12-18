package gui.components;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.LayoutManager;

/** Small layout helpers that keep screen code short and readable. */
public final class Ui {

    private Ui() {
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    public static JPanel transparent(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    /** Vertical stack, every child left aligned, with a fixed gap between children. */
    public static JPanel vstack(int gap, JComponent... items) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        for (int i = 0; i < items.length; i++) {
            items[i].setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(items[i]);
            if (gap > 0 && i < items.length - 1) {
                panel.add(gap(0, gap));
            }
        }
        return panel;
    }

    /** Horizontal row, vertically centred, with a fixed gap between children. */
    public static JPanel hstack(int gap, JComponent... items) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.setOpaque(false);
        for (int i = 0; i < items.length; i++) {
            items[i].setAlignmentY(Component.CENTER_ALIGNMENT);
            panel.add(items[i]);
            if (gap > 0 && i < items.length - 1) {
                panel.add(gap(gap, 0));
            }
        }
        return panel;
    }

    public static JComponent gap(int width, int height) {
        return (JComponent) Box.createRigidArea(new Dimension(width, height));
    }

    /** An icon, a small caps label and a value underneath, used in detail panels. */
    public static JPanel fact(String icon, String label, String value) {
        JPanel row = transparent(new java.awt.BorderLayout(10, 0));
        JLabel i = new JLabel(Icons.get(icon, 16, gui.theme.Palette.TEAL));
        i.setVerticalAlignment(JLabel.TOP);
        i.setBorder(new javax.swing.border.EmptyBorder(2, 0, 0, 0));
        row.add(i, java.awt.BorderLayout.WEST);
        row.add(vstack(0, label(label.toUpperCase(), gui.theme.Typography.TINY, gui.theme.Palette.MUTED),
                label(value, gui.theme.Typography.BODY, gui.theme.Palette.INK)), java.awt.BorderLayout.CENTER);
        return row;
    }

    public static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** Wraps text in HTML so a JLabel word-wraps at the given width. */
    public static String wrap(String text, int width) {
        return "<html><div style='width:" + width + "px'>" + escape(text) + "</div></html>";
    }

    public static String wrapCentered(String text, int width) {
        return "<html><div style='text-align:center;width:" + width + "px'>" + escape(text) + "</div></html>";
    }
}
