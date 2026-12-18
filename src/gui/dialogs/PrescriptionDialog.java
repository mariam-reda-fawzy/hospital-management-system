package gui.dialogs;

import Consultation.Model.Consultation;
import Consultation.Model.Prescription;
import Consultation.Model.PrescriptionItem;
import gui.AppContext;
import gui.components.AppButton;
import gui.components.Form;
import gui.components.Inputs;
import gui.components.RoundedPanel;
import gui.components.TextInput;
import gui.components.Ui;
import gui.theme.Palette;
import gui.theme.Typography;
import model.pharmacy.Medication;

import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Window;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Writes a prescription for an open consultation: one or more medication lines. */
public class PrescriptionDialog extends BaseDialog {

    private static final List<String> FREQUENCIES = List.of("Once daily", "Twice daily", "Three times daily",
            "Every 8 hours", "Every 12 hours", "At bedtime", "As needed");

    private record MedOption(Medication medication) {
        String label() {
            return medication.getMedicineName() + "  ·  " + medication.getCategory();
        }
    }

    private final AppContext ctx;
    private final Consultation consultation;
    private final JComboBox<MedOption> medication;
    private final TextInput dosage = new TextInput("e.g. 500 mg, 1 tablet, 2 puffs", "pill");
    private final JComboBox<String> frequency = Inputs.combo(FREQUENCIES, s -> s);
    private final JSpinner days = Inputs.intSpinner(7, 1, 365, 1);
    private final JSpinner quantity = Inputs.intSpinner(14, 1, 1000, 1);
    private final TextInput instructions = new TextInput("e.g. after meals (optional)", "info");
    private final JLabel stock = Ui.label(" ", Typography.SMALL, Palette.MUTED);
    private final JPanel lines = new JPanel();
    private final List<PrescriptionItem> items = new ArrayList<>();
    private Prescription result;

    public PrescriptionDialog(Window owner, AppContext ctx, Consultation consultation) {
        super(owner, "Write prescription", ctx.patientName(consultation.getPatientId()) + " · "
                + consultation.getId(), "pill", "Save prescription");
        this.ctx = ctx;
        this.consultation = consultation;

        List<MedOption> meds = ctx.medications().findAll().stream()
                .sorted(Comparator.comparing(Medication::getMedicineName, String.CASE_INSENSITIVE_ORDER))
                .map(MedOption::new).toList();
        medication = Inputs.combo(meds, MedOption::label);
        medication.addActionListener(e -> updateStock());

        AppButton add = new AppButton("Add to prescription", "plus", AppButton.Variant.SECONDARY);
        add.addActionListener(e -> addLine());

        lines.setLayout(new BoxLayout(lines, BoxLayout.Y_AXIS));
        lines.setOpaque(false);

        body.add(new Form(2)
                .field("Medication", medication, 2)
                .full(stock)
                .field("Dosage", dosage)
                .field("Frequency", frequency)
                .field("Duration (days)", days)
                .field("Quantity to dispense", quantity)
                .field("Instructions", instructions, 2)
                .full(add)
                .section("On this prescription")
                .full(lines), BorderLayout.CENTER);
        updateStock();
        renderLines();
    }

    public Prescription result() {
        return result;
    }

    private void updateStock() {
        MedOption o = (MedOption) medication.getSelectedItem();
        if (o == null) {
            stock.setText("The formulary is empty — add medications on the Pharmacy screen first.");
            stock.setForeground(Palette.CORAL_DARK);
            return;
        }
        int q = ctx.inventory().getQuantity(o.medication().getId());
        stock.setText(q == 0 ? "Out of stock — the pharmacy can't dispense this right now."
                : q + " in stock at the pharmacy.");
        stock.setForeground(q == 0 ? Palette.CORAL_DARK : Palette.MUTED);
    }

    private void addLine() {
        clearError();
        MedOption o = (MedOption) medication.getSelectedItem();
        List<String> problems = new ArrayList<>();
        if (o == null) {
            problems.add("Choose a medication.");
        }
        if (dosage.getText().isBlank()) {
            dosage.setError(true);
            problems.add("Enter the dosage, e.g. 500 mg.");
        }
        if (o != null && items.stream().anyMatch(i -> i.getMedicationId().equals(o.medication().getId()))) {
            problems.add(o.medication().getMedicineName() + " is already on this prescription.");
        }
        if (!problems.isEmpty()) {
            showErrors(problems);
            return;
        }
        // PrescriptionItem validates the rest (positive duration and quantity...).
        items.add(new PrescriptionItem(o.medication().getId(), o.medication().getMedicineName(),
                dosage.getText().trim(), (String) frequency.getSelectedItem(), Inputs.intOf(days),
                Inputs.intOf(quantity), instructions.getText().trim()));
        dosage.setText("");
        instructions.setText("");
        renderLines();
    }

    private void renderLines() {
        lines.removeAll();
        if (items.isEmpty()) {
            JLabel none = Ui.label("No medication added yet.", Typography.SMALL, Palette.MUTED);
            none.setAlignmentX(Component.LEFT_ALIGNMENT);
            lines.add(none);
        }
        for (PrescriptionItem item : List.copyOf(items)) {
            RoundedPanel row = new RoundedPanel(new BorderLayout(10, 0), Palette.CANVAS, 12).padding(8, 12, 8, 6);
            row.add(Ui.vstack(0, Ui.label(item.getMedicationName() + "  ×" + item.getQuantity(), Typography.SMALL_BOLD, Palette.INK),
                    Ui.label(item.getDosage() + " · " + item.getFrequency() + " · " + item.getDurationDays() + " days"
                            + (item.getInstructions().isEmpty() ? "" : " · " + item.getInstructions()),
                            Typography.SMALL, Palette.MUTED)), BorderLayout.CENTER);
            AppButton remove = new AppButton("", "x", AppButton.Variant.GHOST).iconOnly("Remove " + item.getMedicationName());
            remove.addActionListener(e -> {
                items.remove(item);
                renderLines();
            });
            row.add(remove, BorderLayout.EAST);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
            lines.add(row);
            lines.add(Ui.gap(0, 6));
        }
        lines.revalidate();
        lines.repaint();
        if (isShowing()) {
            pack();
        }
    }

    @Override
    protected boolean onSubmit() {
        if (items.isEmpty()) {
            showError("Add at least one medication with \"Add to prescription\".");
            return false;
        }
        try {
            result = ctx.prescriptions().createPrescription(ctx.nextId("RX"), consultation.getId(), items);
        } catch (IOException e) {
            showError("The prescription could not be saved: " + e.getMessage());
            return false;
        }
        return true;
    }
}
