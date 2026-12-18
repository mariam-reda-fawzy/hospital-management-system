package gui.components;

import gui.theme.Palette;
import gui.theme.Typography;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

/** Table styling and renderers shared by all data tables. */
public final class Tables {

    private Tables() {
    }

    public static JTable create(ListTableModel<?> model) {
        JTable table = new JTable(model);
        style(table);
        return table;
    }

    public static void style(JTable table) {
        table.setRowHeight(46);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFont(Typography.BODY);
        table.setForeground(Palette.INK);
        table.setBackground(Palette.WHITE);
        table.setSelectionBackground(Palette.ICE_SOFT);
        table.setSelectionForeground(Palette.INK);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setFocusable(true);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new HeaderRenderer());
        header.setPreferredSize(new Dimension(0, 38));
        header.setBackground(Palette.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder());

        CellRenderer cell = new CellRenderer();
        table.setDefaultRenderer(Object.class, cell);
        table.setDefaultRenderer(String.class, cell);
        table.setDefaultRenderer(Number.class, cell);
        table.setDefaultRenderer(Integer.class, cell);
        table.setDefaultRenderer(Double.class, cell);
    }

    public static void widths(JTable table, int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            if (widths[i] > 0) {
                table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            }
        }
    }

    /**
     * Columns that must never be squeezed (IDs, amounts, statuses). When the table is narrower than
     * its preferred width, only the columns without a minimum give up space.
     */
    public static void minWidths(JTable table, int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            if (widths[i] > 0) {
                table.getColumnModel().getColumn(i).setMinWidth(widths[i]);
            }
        }
    }

    public static void moneyColumn(JTable table, int column) {
        table.getColumnModel().getColumn(column).setCellRenderer(new CellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value instanceof Number n ? Formats.money(n.doubleValue()) : String.valueOf(value));
            }
        });
    }

    public static void chipColumn(JTable table, int column,
                                  Function<Object, String> text, Function<Object, Chip.Kind> kind) {
        table.getColumnModel().getColumn(column).setCellRenderer(new ChipRenderer(text, kind));
    }

    public static void avatarColumn(JTable table, int column) {
        table.getColumnModel().getColumn(column).setCellRenderer(new AvatarRenderer());
    }

    public static <T> T selected(JTable table, ListTableModel<T> model) {
        int view = table.getSelectedRow();
        if (view < 0) {
            return null;
        }
        return model.getRow(table.convertRowIndexToModel(view));
    }

    public static <T> void select(JTable table, ListTableModel<T> model, Predicate<T> match) {
        for (int i = 0; i < model.getRowCount(); i++) {
            if (match.test(model.getRow(i))) {
                int view = table.convertRowIndexToView(i);
                if (view >= 0) {
                    table.setRowSelectionInterval(view, view);
                    table.scrollRectToVisible(table.getCellRect(view, 0, true));
                }
                return;
            }
        }
    }

    static Color rowBackground(int row, boolean selected) {
        if (selected) {
            return Palette.ICE_SOFT;
        }
        return row % 2 == 0 ? Palette.WHITE : Palette.ROW_ALT;
    }

    /** Default cell: padded text, zebra rows, teal marker on the selected row. */
    public static class CellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, false, row, column);
            setFont(Typography.BODY);
            setForeground(Palette.INK);
            setBackground(rowBackground(row, selected));
            setHorizontalAlignment(LEFT);
            if (selected && column == 0) {
                setBorder(BorderFactory.createCompoundBorder(
                        new MatteBorder(0, 3, 0, 0, Palette.TEAL), new EmptyBorder(0, 13, 0, 10)));
            } else {
                setBorder(new EmptyBorder(0, 16, 0, 10));
            }
            return this;
        }
    }

    private static final class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            String text = value == null ? "" : value.toString().toUpperCase();
            RowSorter<?> sorter = table.getRowSorter();
            if (sorter != null) {
                List<? extends RowSorter.SortKey> keys = sorter.getSortKeys();
                if (!keys.isEmpty() && keys.get(0).getColumn() == table.convertColumnIndexToModel(column)
                        && keys.get(0).getSortOrder() != SortOrder.UNSORTED) {
                    text += keys.get(0).getSortOrder() == SortOrder.ASCENDING ? "  \u2191" : "  \u2193";
                }
            }
            super.getTableCellRendererComponent(table, text, false, false, row, column);
            setFont(Typography.TINY);
            setForeground(Palette.MUTED);
            setBackground(Palette.WHITE);
            setHorizontalAlignment(LEFT);
            setBorder(BorderFactory.createCompoundBorder(
                    new MatteBorder(0, 0, 1, 0, Palette.LINE), new EmptyBorder(0, 16, 0, 8)));
            return this;
        }
    }

    /** Renders a value as a coloured status chip. */
    public static final class ChipRenderer extends JPanel implements TableCellRenderer {
        private final Chip chip = new Chip("", Chip.Kind.NEUTRAL);
        private final Function<Object, String> text;
        private final Function<Object, Chip.Kind> kind;

        ChipRenderer(Function<Object, String> text, Function<Object, Chip.Kind> kind) {
            super(new GridBagLayout());
            this.text = text;
            this.kind = kind;
            GridBagConstraints c = new GridBagConstraints();
            c.anchor = GridBagConstraints.WEST;
            c.weightx = 1;
            c.insets = new Insets(0, 14, 0, 0);
            add(chip, c);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            setBackground(rowBackground(row, selected));
            chip.setVisible(value != null);
            if (value != null) {
                chip.setChip(text.apply(value), kind.apply(value));
            }
            return this;
        }
    }

    /** Shows a small avatar with initials next to a person's name. */
    private static final class AvatarRenderer extends JPanel implements TableCellRenderer {
        private final Avatar avatar = new Avatar("", 28);
        private final JLabel name = Ui.label("", Typography.BODY_BOLD, Palette.INK);

        AvatarRenderer() {
            super(new BorderLayout(10, 0));
            setBorder(new EmptyBorder(0, 14, 0, 8));
            JComponent holder = Ui.transparent(new GridBagLayout());
            holder.add(avatar);
            add(holder, BorderLayout.WEST);
            add(name, BorderLayout.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            String text = value == null ? "" : value.toString();
            avatar.setPerson(text.replace("Dr. ", ""));
            name.setText(text);
            setBackground(rowBackground(row, selected));
            return this;
        }
    }
}
