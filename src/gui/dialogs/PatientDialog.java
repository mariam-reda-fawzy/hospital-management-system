package gui.dialogs;

import gui.AppContext;
import gui.components.Form;
import gui.components.Inputs;
import gui.components.TextInput;
import gui.components.Ui;
import gui.theme.Palette;
import gui.theme.Typography;
import people.Patient;
import people.PatientBuilder;
import people.Validations;

import javax.swing.JSpinner;
import java.awt.BorderLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Register a new patient or edit an existing one. */
public class PatientDialog extends BaseDialog {

    private final AppContext ctx;
    private final Patient existing;
    private Patient result;

    private final TextInput name = new TextInput("Full name", "user");
    private final TextInput phone = new TextInput("01XXXXXXXXX", "phone");
    private final TextInput address = new TextInput("12 Fouad St Alexandria", "home");
    private final JSpinner dob;
    private final TextInput emergencyName = new TextInput("Contact name");
    private final TextInput emergencyPhone = new TextInput("01XXXXXXXXX", "phone");

    public PatientDialog(Window owner, AppContext ctx, Patient existing) {
        super(owner,
                existing == null ? "Register patient" : "Edit patient",
                existing == null ? "A unique patient ID is generated automatically"
                        : existing.getId() + " · keep the record up to date",
                existing == null ? "user" : "edit",
                existing == null ? "Register patient" : "Save changes");
        this.ctx = ctx;
        this.existing = existing;
        dob = Inputs.dateSpinner(existing == null ? LocalDate.now().minusYears(30) : existing.getDateOfBirth());

        if (existing != null) {
            name.setText(existing.getName());
            phone.setText(existing.getPhoneNumber());
            address.setText(existing.getAddress());
            emergencyName.setText(existing.getEmergencyContactName());
            emergencyPhone.setText(existing.getEmergencyContactNumber());
        }

        Form form = new Form(2)
                .section("Personal details")
                .field("Full name", name, 2)
                .field("Phone", phone)
                .field("Date of birth", dob)
                .field("Address", address, 2)
                .section("Emergency contact")
                .field("Contact name", emergencyName)
                .field("Contact phone", emergencyPhone)
                .full(Ui.label(Ui.wrap("Names use letters and spaces. Addresses use letters, numbers and spaces. Phones are 11-digit mobile numbers "
                        + "starting with 010, 011, 012 or 015.", 430), Typography.SMALL, Palette.MUTED));
        body.add(form, BorderLayout.CENTER);
    }

    @Override
    protected boolean onSubmit() {
        String n = name.getText().trim();
        String ph = phone.getText().trim();
        String ad = address.getText().trim();
        LocalDate birth = Inputs.dateOf(dob);
        String en = emergencyName.getText().trim();
        String ep = emergencyPhone.getText().trim();

        List<String> problems = new ArrayList<>();
        require(Validations.isValidName(n), name, "Full name should contain letters and spaces only.", problems);
        require(Validations.isValidPhone(ph), phone, "Phone must be an 11-digit mobile number (e.g. 01012345678).", problems);
        require(Validations.isValidAddress(ad), address, ad.isEmpty() ? "Address is required."
                : "Address should contain letters, numbers and spaces only.", problems);
        if (!Validations.isValidDateOfBirth(birth)) {
            problems.add("Date of birth can't be in the future.");
        }
        require(Validations.isValidName(en), emergencyName, "Emergency contact name should contain letters only.", problems);
        require(Validations.isValidPhone(ep), emergencyPhone, "Emergency phone must be an 11-digit mobile number.", problems);
        if (!problems.isEmpty()) {
            showErrors(problems);
            return false;
        }

        Patient owner = ctx.patients().searchPatientByPhone(ph);
        if (owner != null && owner != existing) {
            phone.setError(true);
            showError("This phone number already belongs to " + owner.getName() + " (" + owner.getId() + ").");
            return false;
        }

        if (existing == null) {
            result = new PatientBuilder()
                    .setName(n)
                    .setPhoneNumber(ph)
                    .setAddress(ad)
                    .setDateOfBirth(birth)
                    .setEmergencyContactName(en)
                    .setEmergencyContactNumber(ep)
                    .build();
            ctx.patients().addPatient(result);
        } else {
            String id = existing.getId();
            if (!ph.equals(existing.getPhoneNumber())) {
                ctx.patients().editPatientPhone(id, ph);
            }
            ctx.patients().editPatientName(id, n);
            ctx.patients().editPatientAddress(id, ad);
            ctx.patients().editPatientDOB(id, birth);
            existing.setEmergencyContactName(en);
            existing.setEmergencyContactNumber(ep);
            result = existing;
        }
        return true;
    }

    private static void require(boolean ok, TextInput field, String message, List<String> problems) {
        if (!ok) {
            field.setError(true);
            problems.add(message);
        }
    }

    public Patient result() {
        return result;
    }
}
