package gui.dialogs;

import Appointment.model.Appointment;
import Appointment.model.AppointmentStatus;
import Consultation.Decorator.BaseConsultationCharge;
import Consultation.Decorator.Charge;
import Consultation.Decorator.FollowUpCharge;
import Consultation.Decorator.LabTestCharge;
import Consultation.Model.Consultation;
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
import people.Doctor;
import people.Patient;

import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Window;
import java.io.IOException;

/**
 * Completes a consultation with the diagnosis and notes, works out the visit charge with the
 * consultation module's charge decorators (base fee + lab test + follow-up), and can bill it.
 */
public class CompleteConsultationDialog extends BaseDialog {

    private final AppContext ctx;
    private final Consultation consultation;
    private final double baseFee;
    private final TextInput diagnosis = new TextInput("e.g. Stable angina", "clipboard");
    private final TextInput notes = new TextInput("Clinical notes, advice, next steps (optional)", "edit");
    private final JCheckBox lab = checkBox("Lab tests ordered");
    private final JSpinner labFee = Inputs.moneySpinner(250, 0, 100_000, 50);
    private final JCheckBox followUp = checkBox("Follow-up visit included");
    private final JSpinner followUpFee = Inputs.moneySpinner(150, 0, 100_000, 50);
    private final JCheckBox bill = checkBox("Create an invoice for this visit");
    private final JLabel total = Ui.label("", Typography.H2, Palette.TEAL_DARK);
    private final JLabel description = Ui.label("", Typography.SMALL, Palette.MUTED);
    private Invoice invoice;

    public CompleteConsultationDialog(Window owner, AppContext ctx, Consultation consultation) {
        super(owner, "Complete consultation", ctx.patientName(consultation.getPatientId()) + " · "
                + consultation.getId(), "check", "Complete visit");
        this.ctx = ctx;
        this.consultation = consultation;
        Doctor doctor = ctx.findDoctor(consultation.getDoctorId());
        this.baseFee = doctor == null ? 0 : doctor.getConsultationFee();

        bill.setSelected(true);
        labFee.setEnabled(false);
        followUpFee.setEnabled(false);
        lab.addActionListener(e -> {
            labFee.setEnabled(lab.isSelected());
            updateTotal();
        });
        followUp.addActionListener(e -> {
            followUpFee.setEnabled(followUp.isSelected());
            updateTotal();
        });
        labFee.addChangeListener(e -> updateTotal());
        followUpFee.addChangeListener(e -> updateTotal());

        body.add(new Form(2)
                .field("Diagnosis", diagnosis, 2)
                .field("Notes", notes, 2)
                .section("Visit charge")
                .full(Ui.label("Consultation fee: " + Formats.money(baseFee), Typography.BODY, Palette.INK))
                .field(" ", lab)
                .field("Lab fee (EGP)", labFee)
                .field(" ", followUp)
                .field("Follow-up fee (EGP)", followUpFee)
                .full(Ui.vstack(2, Ui.hstack(8, Ui.label("Total", Typography.SMALL_BOLD, Palette.MUTED), total), description))
                .full(bill), BorderLayout.CENTER);
        updateTotal();
    }

    private static JCheckBox checkBox(String text) {
        JCheckBox box = new JCheckBox(text);
        box.setOpaque(false);
        box.setFont(Typography.BODY);
        box.setForeground(Palette.INK);
        box.setFocusPainted(false);
        box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return box;
    }

    /** Builds the charge with the Decorator pattern from the consultation module. */
    private Charge charge() {
        Charge charge = new BaseConsultationCharge(baseFee);
        if (lab.isSelected()) {
            charge = new LabTestCharge(charge, ((Number) labFee.getValue()).doubleValue());
        }
        if (followUp.isSelected()) {
            charge = new FollowUpCharge(charge, ((Number) followUpFee.getValue()).doubleValue());
        }
        return charge;
    }

    private void updateTotal() {
        Charge c = charge();
        total.setText(Formats.money(c.total()));
        description.setText(c.description());
    }

    /** The invoice created for the visit, or null if billing was not requested. */
    public Invoice invoice() {
        return invoice;
    }

    @Override
    protected boolean onSubmit() {
        String diag = diagnosis.getText().trim();
        if (diag.isEmpty()) {
            diagnosis.setError(true);
            showError("Enter the diagnosis before completing the visit.");
            return false;
        }
        Inputs.doubleOf(labFee);
        Inputs.doubleOf(followUpFee);
        Charge charge = charge();

        try {
            ctx.consultations().completeConsultation(consultation.getId(), diag, notes.getText().trim());
        } catch (IOException e) {
            showError("The consultation could not be saved: " + e.getMessage());
            return false;
        }
        // Close the visit in the appointment module too (if it is still in progress).
        Appointment a = ctx.findAppointment(consultation.getAppointmentId());
        if (a != null && a.getStatus() == AppointmentStatus.IN_PROGRESS) {
            ctx.appointments().completeConsultation(a.getId());
        }
        if (bill.isSelected() && charge.total() > 0) {
            Patient p = ctx.findPatient(consultation.getPatientId());
            String name = p == null ? ctx.patientName(consultation.getPatientId()) : p.getName();
            String patientId = p == null ? consultation.getPatientId() : p.getId();
            invoice = ctx.billing().createInvoice(name, patientId);
            ctx.billing().addItemToInvoice(invoice.getId(), new InvoiceItem(
                    capitalise(charge.description()) + " – " + ctx.doctorName(consultation.getDoctorId()),
                    1, charge.total()));
        }
        return true;
    }

    private static String capitalise(String text) {
        return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
