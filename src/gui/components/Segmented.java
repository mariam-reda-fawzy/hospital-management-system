package gui.components;

import gui.theme.Palette;
import gui.theme.Typography;

import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.border.EmptyBorder;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Segmented control: a row of mutually exclusive options.
 *
 * @param <T> type of the option values (usually an enum)
 */
public class Segmented<T> extends JPanel {

    private final Function<T, String> labeler;
    private final Map<T, JToggleButton> buttons = new LinkedHashMap<>();
    private final List<Consumer<T>> listeners = new ArrayList<>();
    private final ButtonGroup group = new ButtonGroup();
    private T selected;

    public Segmented(List<T> values, Function<T, String> labeler) {
        this.labeler = labeler;
        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        setOpaque(false);
        setBorder(new EmptyBorder(3, 3, 3, 3));
        for (T value : values) {
            addOption(value);
        }
        if (!values.isEmpty()) {
            setSelected(values.get(0));
        }
    }

    private void addOption(T value) {
        JToggleButton b = new JToggleButton(labeler.apply(value)) {
            @Override
            protected void paintComponent(Graphics g) {
                if (isSelected()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Palette.WHITE);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
                    g2.setColor(Palette.alpha(Palette.TEAL, 60));
                    g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
                    g2.dispose();
                }
                super.paintComponent(g);
            }
        };
        b.setFont(Typography.SMALL_BOLD);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setBorder(new EmptyBorder(6, 12, 6, 12));
        b.setMinimumSize(b.getPreferredSize());
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> select(value, true));
        group.add(b);
        if (!buttons.isEmpty()) {
            add(Ui.gap(2, 0));
        }
        buttons.put(value, b);
        add(b);
    }

    public void setSelected(T value) {
        select(value, false);
    }

    private void select(T value, boolean notify) {
        selected = value;
        JToggleButton b = buttons.get(value);
        if (b != null) {
            b.setSelected(true);
        }
        buttons.forEach((key, button) ->
                button.setForeground(Objects.equals(key, value) ? Palette.TEAL_DEEP : Palette.MUTED));
        repaint();
        if (notify) {
            listeners.forEach(l -> l.accept(value));
        }
    }

    public T getSelected() {
        return selected;
    }

    public void onChange(Consumer<T> listener) {
        listeners.add(listener);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    /** Never squeeze the options below their labels' width ("Acti..."). */
    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Palette.ICE_SOFT);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 13, 13));
        g2.dispose();
    }
}
