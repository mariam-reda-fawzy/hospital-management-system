package gui.dialogs;

import gui.AppContext;
import gui.components.Form;
import gui.components.Inputs;
import gui.components.RoundedPanel;
import gui.components.Ui;
import gui.theme.Palette;
import gui.theme.Typography;
import model.exceptions.InsufficientStockException;
import model.exceptions.MedicationNotFoundException;
import model.pharmacy.Medication;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Window;

/** Receive stock for, or dispense, a medication. */
public class StockDialog extends BaseDialog {

    public enum Mode { RECEIVE, DISPENSE }

    private final AppContext ctx;
    private final Medication medication;
    private final Mode mode;
    private final JSpinner quantity = Inputs.intSpinner(1, 1, 1_000_000, 1);
    private final JLabel after = Ui.label("", Typography.H2, Palette.INK);
    private int moved;

    public StockDialog(Window owner, AppContext ctx, Medication medication, Mode mode) {
        super(owner,
                mode == Mode.RECEIVE ? "Receive stock" : "Dispense medication",
                medication.getMedicineName() + " · " + medication.getCategory(),
                mode == Mode.RECEIVE ? "truck" : "pill",
                mode == Mode.RECEIVE ? "Add to inventory" : "Dispense");
        this.ctx = ctx;
        this.medication = medication;
        this.mode = mode;

        int current = ctx.inventory().getQuantity(medication.getId());
        JPanel tiles = Ui.transparent(new GridLayout(1, 2, 12, 0));
        tiles.add(tile("On hand now", Ui.label(current + " units", Typography.H2, Palette.INK)));
        tiles.add(tile("After this " + (mode == Mode.RECEIVE ? "delivery" : "dispense"), after));

        Form form = new Form(1)
                .full(tiles)
                .field("Quantity (units)", quantity);
        body.add(form, BorderLayout.CENTER);

        quantity.addChangeListener(e -> updatePreview());
        updatePreview();
    }

    private JPanel tile(String caption, JLabel value) {
        RoundedPanel p = new RoundedPanel(new BorderLayout(0, 4), Palette.ICE_SOFT, 14).padding(12, 14, 12, 14);
        p.add(Ui.label(caption, Typography.SMALL, Palette.MUTED), BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    private void updatePreview() {
        int current = ctx.inventory().getQuantity(medication.getId());
        int q = ((Number) quantity.getValue()).intValue();
        int next = mode == Mode.RECEIVE ? current + q : current - q;
        after.setText(next < 0 ? "Not enough stock" : next + " units");
        after.setForeground(next < 0 ? Palette.CORAL_DARK
                : next <= medication.getReorderLevel() ? Palette.CORAL : Palette.TEAL_DARK);
    }

    @Override
    protected boolean onSubmit() {
        int q = Inputs.intOf(quantity);
        try {
            if (mode == Mode.RECEIVE) {
                ctx.pharmacy().addStock(medication.getId(), q);
            } else {
                ctx.pharmacy().dispense(medication.getId(), q);
            }
            moved = q;
            return true;
        } catch (InsufficientStockException e) {
            showError("Only " + ctx.inventory().getQuantity(medication.getId())
                    + " units are available — you can't dispense " + q + ".");
        } catch (MedicationNotFoundException e) {
            showError(e.getMessage());
        }
        return false;
    }

    public int moved() {
        return moved;
    }
}
