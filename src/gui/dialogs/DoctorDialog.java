package gui.dialogs;

import gui.AppContext;
import gui.components.DayToggle;
import gui.components.Form;
import gui.components.Formats;
import gui.components.Inputs;
import gui.components.TextInput;
import gui.components.Ui;
import people.Department;
import people.Doctor;
import people.DoctorBuilder;
import people.Validations;

import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Add a doctor or edit an existing doctor's profile and working schedule. */
public class DoctorDialog extends BaseDialog {

    private final AppContext ctx;
    private final Doctor existing;
    private Doctor result;

    private final TextInput name = new TextInput("Full name (without Dr.)", "user");
    private final TextInput phone = new TextInput("01XXXXXXXXX", "phone");
    private final TextInput specialty = new TextInput("e.g. Pediatric cardiology", "stethoscope");
    private final JComboBox<Department> department;
    private final Map<DayOfWeek, DayToggle> days = new EnumMap<>(DayOfWeek.class);
    private final JSpinner start;
    private final JSpinner end;
    private final JSpinner duration;
    private final JSpinner fee;

    public DoctorDialog(Window owner, AppContext ctx, Doctor existing) {
        super(owner,
                existing == null ? "Add doctor" : "Edit doctor",
                existing == null ? "Profile, department and weekly schedule"
                        : existing.getId() + " · Dr. " + existing.getName(),
                "stethoscope",
                existing == null ? "Add doctor" : "Save changes");
        this.ctx = ctx;
        this.existing = existing;

        department = Inputs.combo(ctx.departments().getAllDepartments(), Department::getName);
        start = Inputs.timeSpinner(existing == null ? LocalTime.of(9, 0) : existing.getStartTime());
        end = Inputs.timeSpinner(existing == null ? LocalTime.of(17, 0) : existing.getEndTime());
        duration = Inputs.intSpinner(existing == null ? 30 : existing.getAppointmentDuration(), 5, 240, 5);
        fee = Inputs.moneySpinner(existing == null ? 300 : existing.getConsultationFee(), 0, 100_000, 50);

        JPanel dayRow = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 6, 0));
        for (DayOfWeek day : DayOfWeek.values()) {
            DayToggle toggle = new DayToggle(Formats.day(day));
            toggle.getAccessibleContext().setAccessibleName(day.name());
            days.put(day, toggle);
            dayRow.add(toggle);
        }

        if (existing != null) {
            name.setText(existing.getName());
            phone.setText(existing.getPhoneNumber());
            specialty.setText(existing.getSpecialty());
            department.setSelectedItem(existing.getDepartment());
            existing.getWorkingDays().forEach(d -> days.get(d).setSelected(true));
        } else {
            for (DayOfWeek d : List.of(DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY,
                    DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY)) {
                days.get(d).setSelected(true);
            }
        }

        Form form = new Form(2)
                .section("Profile")
                .field("Full name", name)
                .field("Phone", phone)
                .field("Department", department)
                .field("Specialty", specialty)
                .section("Weekly schedule")
                .field("Working days", dayRow, 2)
                .field("Starts at", start)
                .field("Ends at", end)
                .field("Appointment length (minutes)", duration)
                .field("Consultation fee (EGP)", fee);
        body.add(form, BorderLayout.CENTER);
    }

    @Override
    protected boolean onSubmit() {
        String n = name.getText().trim();
        String ph = phone.getText().trim();
        String sp = specialty.getText().trim();
        Department dept = (Department) department.getSelectedItem();
        ArrayList<DayOfWeek> working = new ArrayList<>();
        days.forEach((day, toggle) -> {
            if (toggle.isSelected()) {
                working.add(day);
            }
        });
        LocalTime from = Inputs.timeOf(start);
        LocalTime to = Inputs.timeOf(end);
        int minutes = Inputs.intOf(duration);
        double price = Inputs.doubleOf(fee);

        List<String> problems = new ArrayList<>();
        if (!Validations.isValidName(n)) {
            name.setError(true);
            problems.add("Name should contain letters and spaces only.");
        }
        if (!Validations.isValidPhone(ph)) {
            phone.setError(true);
            problems.add("Phone must be an 11-digit mobile number (e.g. 01012345678).");
        }
        if (sp.isEmpty()) {
            specialty.setError(true);
            problems.add("Specialty is required.");
        }
        if (dept == null) {
            problems.add("Create a department first, then assign the doctor to it.");
        }
        if (working.isEmpty()) {
            problems.add("Pick at least one working day.");
        }
        if (!from.isBefore(to)) {
            problems.add("The shift must end after it starts.");
        } else if (minutes > java.time.Duration.between(from, to).toMinutes()) {
            problems.add("Appointment length is longer than the whole shift.");
        }
        if (!problems.isEmpty()) {
            showErrors(problems);
            return false;
        }

        for (Doctor d : ctx.doctors().getAllDoctors()) {
            if (d != existing && d.getPhoneNumber().equals(ph)) {
                phone.setError(true);
                showError("This phone number already belongs to Dr. " + d.getName() + " (" + d.getId() + ").");
                return false;
            }
        }

        if (existing == null) {
            result = new DoctorBuilder()
                    .setName(n)
                    .setPhoneNumber(ph)
                    .setDepartment(dept)
                    .setSpecialty(sp)
                    .setWorkingDays(working)
                    .setWorkingHours(from, to)
                    .setAppointmentDuration(minutes)
                    .setConsultationFee(price)
                    .build();
            ctx.doctors().addDoctor(result);
        } else {
            String id = existing.getId();
            if (!ph.equals(existing.getPhoneNumber())) {
                ctx.doctors().editDoctorPhone(id, ph);
            }
            ctx.doctors().editDoctorName(id, n);
            ctx.doctors().editDoctorDepartment(id, dept);
            ctx.doctors().editDoctorSpecialty(id, sp);
            ctx.doctors().editWorkingDays(id, working);
            ctx.doctors().editWorkingHours(id, from, to);
            ctx.doctors().editAppointmentDuration(id, minutes);
            ctx.doctors().editConsultationFee(id, price);
            result = existing;
        }
        return true;
    }

    public Doctor result() {
        return result;
    }
}
