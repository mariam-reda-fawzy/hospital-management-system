package gui.dialogs;

import gui.AppContext;
import gui.components.Form;
import gui.components.Formats;
import gui.components.Inputs;
import gui.components.TextInput;
import gui.components.Ui;
import gui.theme.Palette;
import gui.theme.Typography;
import model.billing.Invoice;
import model.billing.InvoiceItem;
import model.pharmacy.Medication;
import people.Doctor;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import java.awt.BorderLayout;
import java.awt.Window;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Add a line item to an invoice, with quick-fill from doctors' fees and medication prices. */
public class InvoiceItemDialog extends BaseDialog {

    /** A ready-made line the user can pick to pre-fill the form. */
    private record Preset(String label, String description, double price) {
    }

    private final AppContext ctx;
    private final Invoice invoice;
    private final JComboBox<Preset> presets;
    private final TextInput description = new TextInput("e.g. ECG, X-ray, dressing", "clipboard");
    private final JSpinner quantity = Inputs.intSpinner(1, 1, 10_000, 1);
    private final JSpinner unitPrice = Inputs.moneySpinner(100, 0, 1_000_000, 10);
    private final JLabel lineTotal = Ui.label("", Typography.H2, Palette.TEAL_DARK);

    public InvoiceItemDialog(Window owner, AppContext ctx, Invoice invoice) {
        super(owner, "Add invoice item", invoice.getId() + " · " + invoice.getPatientName(), "plus", "Add item");
        this.ctx = ctx;
        this.invoice = invoice;

        List<Preset> options = new ArrayList<>();
        options.add(new Preset("Custom service…", "", 0));
        ctx.doctors().getAllDoctors().stream()
                .filter(Doctor::isActive)
                .sorted(Comparator.comparing(Doctor::getName))
                .forEach(d -> options.add(new Preset(
                        "Consultation · Dr. " + d.getName() + " (" + Formats.moneyShort(d.getConsultationFee()) + ")",
                        "Consultation – Dr. " + d.getName(), d.getConsultationFee())));
        ctx.medications().findAll().stream()
                .sorted(Comparator.comparing(Medication::getMedicineName))
                .forEach(m -> options.add(new Preset(
                        "Medication · " + m.getMedicineName() + " (" + Formats.moneyShort(m.getUnitPrice()) + ")",
                        m.getMedicineName(), m.getUnitPrice())));
        presets = Inputs.combo(options, Preset::label);
        presets.addActionListener(e -> applyPreset());

        body.add(new Form(2)
                .field("Quick fill", presets, 2)
                .field("Description", description, 2)
                .field("Quantity", quantity)
                .field("Unit price (EGP)", unitPrice)
                .full(Ui.hstack(8, Ui.label("Line total", Typography.SMALL_BOLD, Palette.MUTED), lineTotal)),
                BorderLayout.CENTER);

        quantity.addChangeListener(e -> updateTotal());
        unitPrice.addChangeListener(e -> updateTotal());
        updateTotal();
    }

    private void applyPreset() {
        Preset p = (Preset) presets.getSelectedItem();
        if (p != null && !p.description().isEmpty()) {
            description.setText(p.description());
            if (p.price() > 0) {
                unitPrice.setValue(p.price());
            }
        }
    }

    private void updateTotal() {
        double total = ((Number) quantity.getValue()).intValue() * ((Number) unitPrice.getValue()).doubleValue();
        lineTotal.setText(Formats.money(total));
    }

    @Override
    protected boolean onSubmit() {
        String text = description.getText().trim();
        if (text.isEmpty()) {
            description.setError(true);
            showError("Describe what this line is for.");
            return false;
        }
        // InvoiceItem validates quantity and price; failures surface in the error banner.
        ctx.billing().addItemToInvoice(invoice.getId(),
                new InvoiceItem(text, Inputs.intOf(quantity), Inputs.doubleOf(unitPrice)));
        return true;
    }
}
