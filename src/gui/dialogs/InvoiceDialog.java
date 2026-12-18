package gui.dialogs;

import gui.AppContext;
import gui.components.Form;
import gui.components.Inputs;
import gui.components.Ui;
import gui.theme.Palette;
import gui.theme.Typography;
import model.billing.Invoice;
import people.Patient;

import javax.swing.JComboBox;
import java.awt.BorderLayout;
import java.awt.Window;
import java.util.Comparator;
import java.util.List;

/** Open a new invoice for a registered patient. */
public class InvoiceDialog extends BaseDialog {

    private final AppContext ctx;
    private final JComboBox<Patient> patient;
    private Invoice result;

    public InvoiceDialog(Window owner, AppContext ctx) {
        super(owner, "New invoice", "Invoices can only be opened for registered patients", "receipt", "Create invoice");
        this.ctx = ctx;
        List<Patient> patients = ctx.patients().getAllPatients().stream()
                .sorted(Comparator.comparing(Patient::getName)).toList();
        patient = Inputs.combo(patients, p -> p.getName() + "  ·  " + p.getId() + "  ·  " + p.getPhoneNumber());
        body.add(new Form(1)
                .field("Patient", patient)
                .full(Ui.label(Ui.wrap("After creating the invoice, add consultation fees, services and "
                        + "medication, then apply a discount or record payments.", 400), Typography.SMALL, Palette.MUTED)),
                BorderLayout.CENTER);
        if (patients.isEmpty()) {
            primary.setEnabled(false);
            showError("There are no registered patients yet. Register a patient first.");
        }
    }

    @Override
    protected boolean onSubmit() {
        Patient p = (Patient) patient.getSelectedItem();
        if (p == null) {
            showError("Choose a patient for this invoice.");
            return false;
        }
        result = ctx.billing().createInvoice(p.getName(), p.getId());
        return true;
    }

    public Invoice result() {
        return result;
    }
}
