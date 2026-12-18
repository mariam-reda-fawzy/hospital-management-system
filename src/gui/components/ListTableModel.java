package gui.components;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Generic table model backed by a list of domain objects. Each column is
 * described by a name, a value type and a function that reads the value from
 * a row object, so screens never need hand-written table models.
 *
 * @param <T> the row type (Patient, Doctor, Medication...)
 */
public class ListTableModel<T> extends AbstractTableModel {

    public record Column<T>(String name, Class<?> type, Function<T, ?> value) {
    }

    private final List<Column<T>> columns;
    private List<T> rows = new ArrayList<>();

    @SafeVarargs
    public ListTableModel(Column<T>... columns) {
        this.columns = List.of(columns);
    }

    public static <T> Column<T> col(String name, Function<T, ?> value) {
        return new Column<>(name, Object.class, value);
    }

    public static <T> Column<T> col(String name, Class<?> type, Function<T, ?> value) {
        return new Column<>(name, type, value);
    }

    public void setRows(List<T> rows) {
        this.rows = new ArrayList<>(rows);
        fireTableDataChanged();
    }

    public List<T> getRows() {
        return List.copyOf(rows);
    }

    public T getRow(int modelIndex) {
        return rows.get(modelIndex);
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return columns.size();
    }

    @Override
    public String getColumnName(int column) {
        return columns.get(column).name();
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return columns.get(column).type();
    }

    @Override
    public Object getValueAt(int row, int column) {
        return columns.get(column).value().apply(rows.get(row));
    }
}
