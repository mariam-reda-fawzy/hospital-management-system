package gui.components;

import gui.theme.Palette;
import gui.theme.Typography;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Grid form builder: labelled fields laid out in a fixed number of columns. */
public class Form extends JPanel {

    private final int columns;
    private int col;
    private int row;

    public Form(int columns) {
        super(new GridBagLayout());
        this.columns = columns;
        setOpaque(false);
    }

    public Form field(String label, JComponent component) {
        return field(label, component, 1);
    }

    public Form field(String label, JComponent component, int span) {
        JPanel cell = Ui.transparent(new BorderLayout(0, 6));
        JLabel l = Ui.label(label, Typography.SMALL_BOLD, Palette.MUTED);
        l.setLabelFor(component);
        component.getAccessibleContext().setAccessibleName(label);
        cell.add(l, BorderLayout.NORTH);
        cell.add(component, BorderLayout.CENTER);
        place(cell, span, 14);
        return this;
    }

    /** A full-width component without a label (hints, toggles rows...). */
    public Form full(JComponent component) {
        place(component, columns, 14);
        return this;
    }

    /** A small section heading that starts a new row. */
    public Form section(String title) {
        if (col != 0) {
            col = 0;
            row++;
        }
        JLabel l = Ui.label(title.toUpperCase(), Typography.TINY, Palette.TEAL_DARK);
        GridBagConstraints c = constraints(columns, 8);
        c.insets = new Insets(6, 0, 10, 0);
        add(l, c);
        row++;
        return this;
    }

    private void place(JComponent component, int span, int bottom) {
        int s = Math.min(span, columns);
        if (col + s > columns) {
            col = 0;
            row++;
        }
        add(component, constraints(s, bottom));
        col += s;
        if (col >= columns) {
            col = 0;
            row++;
        }
    }

    private GridBagConstraints constraints(int span, int bottom) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = col;
        c.gridy = row;
        c.gridwidth = span;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(0, col == 0 ? 0 : 8, bottom, col + span >= columns ? 0 : 8);
        return c;
    }
}
