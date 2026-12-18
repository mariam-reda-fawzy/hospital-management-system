package gui.dialogs;

import gui.AppContext;
import gui.components.Form;
import gui.components.Inputs;
import gui.components.TextInput;
import model.exceptions.MedicationNotFoundException;
import model.pharmacy.Medication;

import javax.swing.JSpinner;
import java.awt.BorderLayout;
import java.awt.Window;

/** Register a new medication (with optional opening stock) or edit price / reorder level. */
public class MedicationDialog extends BaseDialog {

    private final AppContext ctx;
    private final Medication existing;
    private final TextInput name = new TextInput("e.g. Amoxicillin 500mg", "pill");
    private final TextInput category = new TextInput("e.g. Antibiotic", "box");
    private final JSpinner reorder;
    private final JSpinner price;
    private final JSpinner openingStock = Inputs.intSpinner(0, 0, 1_000_000, 10);
    private String resultId;

    public MedicationDialog(Window owner, AppContext ctx, Medication existing) {
        super(owner,
                existing == null ? "New medication" : "Edit medication",
                existing == null ? "Add it to the formulary and receive opening stock"
                        : existing.getId() + " · " + existing.getMedicineName(),
                "pill",
                existing == null ? "Add medication" : "Save changes");
        this.ctx = ctx;
        this.existing = existing;
        reorder = Inputs.intSpinner(existing == null ? 10 : existing.getReorderLevel(), 0, 100_000, 1);
        price = Inputs.moneySpinner(existing == null ? 10 : existing.getUnitPrice(), 0, 1_000_000, 1);

        Form form = new Form(2);
        if (existing == null) {
            form.field("Medication name", name, 2).field("Category", category, 2);
        } else {
            name.setText(existing.getMedicineName());
            category.setText(existing.getCategory());
            name.setEnabled(false);
            category.setEnabled(false);
            form.field("Medication name", name).field("Category", category);
        }
        form.field("Reorder level (units)", reorder).field("Unit price (EGP)", price);
        if (existing == null) {
            form.field("Opening stock (units)", openingStock);
        }
        body.add(form, BorderLayout.CENTER);
    }

    @Override
    protected boolean onSubmit() {
        int reorderLevel = Inputs.intOf(reorder);
        double unitPrice = Inputs.doubleOf(price);
        if (existing != null) {
            existing.setReorderLevel(reorderLevel);
            existing.setUnitPrice(unitPrice);
            resultId = existing.getId();
            return true;
        }
        String n = name.getText().trim();
        String c = category.getText().trim();
        if (n.isEmpty() || c.isEmpty()) {
            name.setError(n.isEmpty());
            category.setError(c.isEmpty());
            showError("Name and category are both required.");
            return false;
        }
        if (ctx.pharmacy().isMedicationExist(n)) {
            name.setError(true);
            showError("\"" + n + "\" is already in the formulary. Use Receive stock to add units.");
            return false;
        }
        resultId = ctx.pharmacy().addMedication(n, c, reorderLevel, unitPrice);
        int opening = Inputs.intOf(openingStock);
        if (opening > 0) {
            try {
                ctx.pharmacy().addStock(resultId, opening);
            } catch (MedicationNotFoundException e) {
                showError(e.getMessage());
                return false;
            }
        }
        return true;
    }

    public String resultId() {
        return resultId;
    }
}
