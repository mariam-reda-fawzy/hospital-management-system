package gui.dialogs;

import Appointment.model.Appointment;
import Consultation.Model.Consultation;
import Consultation.Model.VitalSigns;
import gui.AppContext;
import gui.components.Form;
import gui.components.Inputs;
import gui.components.TextInput;
import gui.components.Ui;
import gui.integration.IdBridge;
import gui.theme.Palette;
import gui.theme.Typography;

import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Window;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Starts the consultation for a called patient: records the presenting symptoms and vital
 * signs, moves the appointment and queue token to "in consultation" and opens the record.
 */
public class StartConsultationDialog extends BaseDialog {

    private final AppContext ctx;
    private final Appointment appointment;
    private final TextInput symptoms = new TextInput("e.g. Chest pain on exertion for 3 days", "clipboard");
    private final TextInput bloodPressure = new TextInput("120/80", "heart");
    private final JSpinner heartRate = Inputs.intSpinner(75, 20, 250, 1);
    private final JSpinner oxygen = Inputs.intSpinner(98, 50, 100, 1);
    private final JSpinner temperature;
    private Consultation result;

    public StartConsultationDialog(Window owner, AppContext ctx, Appointment appointment) {
        super(owner, "Start consultation", ctx.patientName(appointment.getPatientId()) + " · "
                + ctx.doctorName(appointment.getDoctorId()), "stethoscope", "Start consultation");
        this.ctx = ctx;
        this.appointment = appointment;

        temperature = new JSpinner(new SpinnerNumberModel(37.0, 30.0, 45.0, 0.1));
        temperature.setEditor(new JSpinner.NumberEditor(temperature, "0.0"));
        Inputs.style(temperature);

        body.add(new Form(2)
                .field("Presenting symptoms", symptoms, 2)
                .section("Vital signs")
                .field("Blood pressure (mmHg)", bloodPressure)
                .field("Heart rate (bpm)", heartRate)
                .field("Oxygen saturation (%)", oxygen)
                .field("Temperature (°C)", temperature)
                .full(Ui.label(Ui.wrap("Normal adult ranges: BP around 120/80, heart rate 60–100, SpO₂ 95–100 %, "
                        + "temperature 36.1–37.2 °C.", 420), Typography.SMALL, Palette.MUTED)), BorderLayout.CENTER);
    }

    public Consultation result() {
        return result;
    }

    @Override
    protected boolean onSubmit() {
        List<String> problems = new ArrayList<>();
        String text = symptoms.getText().trim();
        if (text.isEmpty()) {
            symptoms.setError(true);
            problems.add("Describe the presenting symptoms.");
        } else if (text.length() < 3) {
            symptoms.setError(true);
            problems.add("The symptoms description is too short.");
        }
        String bp = bloodPressure.getText().trim();
        if (!bp.matches("\\d{2,3}/\\d{2,3}")) {
            bloodPressure.setError(true);
            problems.add("Write the blood pressure as systolic/diastolic, e.g. 120/80.");
        } else {
            int systolic = Integer.parseInt(bp.substring(0, bp.indexOf('/')));
            int diastolic = Integer.parseInt(bp.substring(bp.indexOf('/') + 1));
            if (systolic < 50 || systolic > 260 || diastolic < 30 || diastolic > 160 || diastolic >= systolic) {
                bloodPressure.setError(true);
                problems.add("That blood pressure is not plausible (systolic 50–260, diastolic 30–160, "
                        + "and systolic above diastolic).");
            }
        }
        if (!problems.isEmpty()) {
            showErrors(problems);
            return false;
        }
        // The backend validates the vital signs again (positive rate, oxygen 0-100...).
        VitalSigns vitals = new VitalSigns(bp, Inputs.intOf(heartRate), Inputs.intOf(oxygen),
                Inputs.doubleOf(temperature));

        // Everything is valid: move the visit forward, then open the consultation record.
        ctx.appointments().startConsultation(appointment.getId());
        try {
            result = ctx.consultations().openConsultation(ctx.nextId("CON"),
                    IdBridge.toPeoplePatient(appointment.getPatientId()),
                    IdBridge.toPeopleDoctor(appointment.getDoctorId()),
                    appointment.getId(), text, vitals);
        } catch (IOException e) {
            showError("The visit started, but the consultation record could not be saved: " + e.getMessage());
            return false;
        }
        return true;
    }
}
