package gui.components;

import gui.theme.Palette;
import gui.theme.Typography;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicSpinnerUI;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Vector;
import java.util.function.Function;

/** Factories for styled combo boxes and spinners, plus value conversion helpers. */
public final class Inputs {

    private Inputs() {
    }

    // ---------------------------------------------------------------- combos

    public static <T> JComboBox<T> combo(List<T> items, Function<T, String> labeler) {
        JComboBox<T> box = new JComboBox<>(new Vector<>(items));
        style(box, labeler);
        return box;
    }

    public static <T> void style(JComboBox<T> box, Function<T, String> labeler) {
        box.setUI(new FlatComboUI());
        box.setFont(Typography.BODY);
        box.setBackground(Palette.WHITE);
        box.setForeground(Palette.INK);
        box.setOpaque(false);
        box.setBorder(new RoundBorder(Palette.LINE, 12, new Insets(4, 6, 4, 2)));
        box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        box.setMaximumRowCount(10);
        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                @SuppressWarnings("unchecked")
                String text = value == null ? "" : labeler.apply((T) value);
                JLabel label = (JLabel) super.getListCellRendererComponent(list, text, index, selected, false);
                label.setBorder(new EmptyBorder(7, 8, 7, 8));
                label.setFont(Typography.BODY);
                label.setBackground(selected ? Palette.ICE_SOFT : Palette.WHITE);
                label.setForeground(Palette.INK);
                return label;
            }
        });
        Dimension d = box.getPreferredSize();
        box.setPreferredSize(new Dimension(Math.max(d.width, 140), 38));
    }

    private static final class FlatComboUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton(Icons.get("chevronDown", 14, Palette.MUTED));
            b.setBorder(new EmptyBorder(0, 4, 0, 8));
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setOpaque(false);
            b.setFocusable(false);
            return b;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            g.setColor(Palette.WHITE);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = (BasicComboPopup) super.createPopup();
            popup.setBorder(BorderFactory.createLineBorder(Palette.LINE));
            return popup;
        }
    }

    // -------------------------------------------------------------- spinners

    public static JSpinner intSpinner(int value, int min, int max, int step) {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(value, min, max, step));
        style(spinner);
        return spinner;
    }

    public static JSpinner moneySpinner(double value, double min, double max, double step) {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(value, min, max, step));
        spinner.setEditor(new JSpinner.NumberEditor(spinner, "#,##0.00"));
        style(spinner);
        return spinner;
    }

    public static JSpinner dateSpinner(LocalDate date) {
        Date initial = Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
        JSpinner spinner = new JSpinner(new SpinnerDateModel(initial, null, null, Calendar.DAY_OF_MONTH));
        spinner.setEditor(new JSpinner.DateEditor(spinner, "dd MMM yyyy"));
        style(spinner);
        return spinner;
    }

    public static JSpinner timeSpinner(LocalTime time) {
        Date initial = Date.from(time.atDate(LocalDate.now()).atZone(ZoneId.systemDefault()).toInstant());
        JSpinner spinner = new JSpinner(new SpinnerDateModel(initial, null, null, Calendar.MINUTE));
        spinner.setEditor(new JSpinner.DateEditor(spinner, "HH:mm"));
        style(spinner);
        return spinner;
    }

    public static void style(JSpinner spinner) {
        spinner.setUI(new FlatSpinnerUI());
        spinner.setOpaque(false);
        spinner.setBorder(new RoundBorder(Palette.LINE, 12, new Insets(3, 10, 3, 4)));
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor defaultEditor) {
            JFormattedTextField field = defaultEditor.getTextField();
            field.setBorder(new EmptyBorder(6, 2, 6, 2));
            field.setFont(Typography.BODY);
            field.setForeground(Palette.INK);
            field.setBackground(Palette.WHITE);
            field.setHorizontalAlignment(JFormattedTextField.LEFT);
            field.setSelectionColor(Palette.ICE);
            field.setCaretColor(Palette.TEAL_DARK);
        }
        Dimension d = spinner.getPreferredSize();
        spinner.setPreferredSize(new Dimension(Math.max(d.width, 120), 38));
    }

    private static final class FlatSpinnerUI extends BasicSpinnerUI {
        @Override
        protected Component createNextButton() {
            JButton b = arrow("chevronUp");
            b.setName("Spinner.nextButton");
            installNextButtonListeners(b);
            return b;
        }

        @Override
        protected Component createPreviousButton() {
            JButton b = arrow("chevronDown");
            b.setName("Spinner.previousButton");
            installPreviousButtonListeners(b);
            return b;
        }

        private JButton arrow(String icon) {
            JButton b = new JButton(Icons.get(icon, 11, Palette.MUTED));
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setOpaque(false);
            b.setFocusable(false);
            b.setBorder(new EmptyBorder(0, 6, 0, 8));
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            return b;
        }
    }

    // ---------------------------------------------------- value conversions

    private static void commit(JSpinner spinner) {
        try {
            spinner.commitEdit();
        } catch (ParseException e) {
            throw new IllegalArgumentException("Please enter a valid value.");
        }
    }

    public static int intOf(JSpinner spinner) {
        commit(spinner);
        return ((Number) spinner.getValue()).intValue();
    }

    public static double doubleOf(JSpinner spinner) {
        commit(spinner);
        return ((Number) spinner.getValue()).doubleValue();
    }

    public static LocalDate dateOf(JSpinner spinner) {
        commit(spinner);
        return ((Date) spinner.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public static LocalTime timeOf(JSpinner spinner) {
        commit(spinner);
        return ((Date) spinner.getValue()).toInstant().atZone(ZoneId.systemDefault())
                .toLocalTime().withSecond(0).withNano(0);
    }

    // ---------------------------------------------------------------- border

    /** Rounded outline that turns teal while its component has focus. */
    public static final class RoundBorder extends AbstractBorder {
        private final Color color;
        private final int arc;
        private final Insets insets;

        public RoundBorder(Color color, int arc, Insets insets) {
            this.color = color;
            this.arc = arc;
            this.insets = insets;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean focus = c.hasFocus()
                    || (c instanceof JSpinner s && s.getEditor() instanceof JSpinner.DefaultEditor e
                    && e.getTextField().hasFocus());
            g2.setColor(Palette.WHITE);
            g2.setStroke(new BasicStroke(focus ? 1.6f : 1f));
            g2.setColor(focus ? Palette.TEAL : color);
            g2.draw(new RoundRectangle2D.Float(x + 0.8f, y + 0.8f, width - 2.6f, height - 2.6f, arc, arc));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(insets.top, insets.left, insets.bottom, insets.right);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets target) {
            target.set(insets.top, insets.left, insets.bottom, insets.right);
            return target;
        }
    }
}
