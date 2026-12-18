package gui.dialogs;

import Appointment.model.Appointment;
import Appointment.model.AppointmentPriority;
import gui.AppContext;
import gui.components.Form;
import gui.components.Formats;
import gui.components.Inputs;
import gui.components.Segmented;
import gui.components.Ui;
import gui.integration.IdBridge;
import gui.integration.Slots;
import gui.theme.Palette;
import gui.theme.Typography;
import people.Department;
import people.Doctor;
import people.Patient;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import java.awt.BorderLayout;
import java.awt.Window;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Books a new appointment, or reschedules an existing one (then only the date and time change).
 * Only free slots inside the doctor's working hours are offered; the appointment service
 * still validates everything again when the form is submitted.
 */
public class AppointmentDialog extends BaseDialog {

    private record PatientOption(Patient patient) {
        String label() {
            return patient.getName() + "  ·  " + patient.getId();
        }
    }

    private record DeptOption(Department department) {
        String label() {
            return department == null ? "All departments" : department.getName();
        }
    }

    private record DoctorOption(Doctor doctor) {
        String label() {
            return "Dr. " + doctor.getName() + "  ·  " + doctor.getDepartment().getName();
        }
    }

    /** A free start time; a null time stands for "nothing free". */
    private record SlotOption(LocalTime time, String text) {
    }

    private final AppContext ctx;
    private final Appointment existing;
    private final JComboBox<PatientOption> patient;
    private final JComboBox<DeptOption> department;
    private final JComboBox<DoctorOption> doctor;
    private final JSpinner date = Inputs.dateSpinner(LocalDate.now());
    private final JComboBox<SlotOption> slot = Inputs.combo(new ArrayList<>(), SlotOption::text);
    private final Segmented<AppointmentPriority> priority = new Segmented<>(
            List.of(AppointmentPriority.NORMAL, AppointmentPriority.HIGH, AppointmentPriority.URGENT),
            Formats::priorityLabel);
    private final JLabel hint = Ui.label(" ", Typography.SMALL, Palette.MUTED);
    private boolean loading;
    private Appointment result;

    /** Booking form. */
    public AppointmentDialog(Window owner, AppContext ctx) {
        this(owner, ctx, null);
    }

    /** Reschedule form when {@code existing} is given. */
    public AppointmentDialog(Window owner, AppContext ctx, Appointment existing) {
        super(owner, existing == null ? "Book appointment" : "Reschedule " + existing.getId(),
                existing == null ? "Only free slots inside the doctor's working hours are offered"
                        : ctx.patientName(existing.getPatientId()) + " · " + ctx.doctorName(existing.getDoctorId()),
                "calendar", existing == null ? "Book appointment" : "Save new time");
        this.ctx = ctx;
        this.existing = existing;

        List<PatientOption> patients = ctx.patients().getAllPatients().stream()
                .sorted(Comparator.comparing(Patient::getName, String.CASE_INSENSITIVE_ORDER))
                .map(PatientOption::new).toList();
        patient = Inputs.combo(patients, PatientOption::label);

        List<DeptOption> depts = new ArrayList<>();
        depts.add(new DeptOption(null));
        ctx.departments().getAllDepartments().forEach(d -> depts.add(new DeptOption(d)));
        department = Inputs.combo(depts, DeptOption::label);
        doctor = Inputs.combo(new ArrayList<>(), DoctorOption::label);

        Form form = new Form(2);
        if (existing == null) {
            form.field("Patient", patient, 2)
                    .field("Department", department)
                    .field("Doctor", doctor);
        }
        form.field("Date", date)
                .field("Time", slot)
                .full(hint);
        if (existing == null) {
            form.field("Priority", Ui.hstack(0, priority), 2);
        }
        body.add(form, BorderLayout.CENTER);

        department.addActionListener(e -> {
            if (!loading) {
                reloadDoctors();
            }
        });
        doctor.addActionListener(e -> {
            if (!loading) {
                jumpToNextAvailable();
            }
        });
        date.addChangeListener(e -> {
            if (!loading) {
                reloadSlots();
            }
        });

        if (existing != null) {
            loading = true;
            Doctor d = ctx.findDoctor(existing.getDoctorId());
            if (d != null) {
                doctor.addItem(new DoctorOption(d));
            }
            date.setValue(java.util.Date.from(existing.getDate().atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()));
            loading = false;
            reloadSlots();
        } else {
            reloadDoctors();
        }
    }

    public Appointment result() {
        return result;
    }

    private Doctor selectedDoctor() {
        DoctorOption o = (DoctorOption) doctor.getSelectedItem();
        return o == null ? null : o.doctor();
    }

    private int visitLength() {
        if (existing != null) {
            return (int) Duration.between(existing.getStartTime(), existing.getEndTime()).toMinutes();
        }
        Doctor d = selectedDoctor();
        return d == null ? 30 : d.getAppointmentDuration();
    }

    private void reloadDoctors() {
        DeptOption dept = (DeptOption) department.getSelectedItem();
        loading = true;
        doctor.removeAllItems();
        ctx.doctors().getAllDoctors().stream()
                .filter(Doctor::isActive)
                .filter(d -> dept == null || dept.department() == null || d.getDepartment() == dept.department()
                        || d.getDepartment().getId().equals(dept.department().getId()))
                .sorted(Comparator.comparing(Doctor::getName, String.CASE_INSENSITIVE_ORDER))
                .forEach(d -> doctor.addItem(new DoctorOption(d)));
        loading = false;
        jumpToNextAvailable();
    }

    /** When the doctor changes, move the date to the first day that still has a free slot. */
    private void jumpToNextAvailable() {
        Doctor d = selectedDoctor();
        if (d != null) {
            LocalDate next = Slots.nextAvailableDay(ctx, d, LocalDate.now());
            if (next != null) {
                loading = true;
                date.setValue(java.util.Date.from(next.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()));
                loading = false;
            }
        }
        reloadSlots();
    }

    private void reloadSlots() {
        Doctor d = selectedDoctor();
        LocalDate day;
        try {
            day = Inputs.dateOf(date);
        } catch (IllegalArgumentException e) {
            return;
        }
        slot.removeAllItems();
        if (d == null) {
            slot.addItem(new SlotOption(null, "Pick a doctor first"));
            hint.setText(doctor.getItemCount() == 0 ? "No active doctors in this department." : " ");
            hint.setForeground(Palette.CORAL_DARK);
            return;
        }
        List<LocalTime> free = Slots.free(ctx, d, day, existing == null ? null : existing.getId(), visitLength());
        for (LocalTime t : free) {
            slot.addItem(new SlotOption(t, Formats.time(t) + " – " + Formats.time(t.plusMinutes(visitLength()))));
        }
        String schedule = "Dr. " + d.getName() + " works " + Formats.days(d.getWorkingDays()) + ", "
                + Formats.time(d.getStartTime()) + "–" + Formats.time(d.getEndTime()) + " · "
                + d.getAppointmentDuration() + "-min visits · fee " + Formats.moneyShort(d.getConsultationFee());
        if (free.isEmpty()) {
            String why = day.isBefore(LocalDate.now()) ? "That date is in the past."
                    : !d.getWorkingDays().contains(day.getDayOfWeek())
                    ? "Not a working day for this doctor."
                    : "Every slot on this day is taken or already past.";
            slot.addItem(new SlotOption(null, "No free slots"));
            hint.setText(Ui.wrap(why + " " + schedule, 440));
            hint.setForeground(Palette.CORAL_DARK);
        } else {
            hint.setText(Ui.wrap(free.size() + " free slot" + (free.size() == 1 ? "" : "s") + " on "
                    + Formats.relativeDay(day) + ". " + schedule, 440));
            hint.setForeground(Palette.MUTED);
        }
        if (isShowing()) {
            pack();
        }
    }

    @Override
    protected boolean onSubmit() {
        Doctor d = selectedDoctor();
        PatientOption p = (PatientOption) patient.getSelectedItem();
        SlotOption s = (SlotOption) slot.getSelectedItem();
        List<String> problems = new ArrayList<>();
        if (existing == null && p == null) {
            problems.add("Choose the patient (register them first on the Patients screen).");
        }
        if (d == null) {
            problems.add("Choose a doctor.");
        }
        if (s == null || s.time() == null) {
            problems.add("Choose a free time slot.");
        }
        if (!problems.isEmpty()) {
            showErrors(problems);
            return false;
        }
        LocalDate day = Inputs.dateOf(date);
        LocalTime start = s.time();
        LocalTime end = start.plusMinutes(visitLength());
        if (existing == null) {
            result = ctx.appointments().bookAppointment(
                    IdBridge.toAppointmentPatient(p.patient().getId()),
                    IdBridge.toAppointmentDoctor(d.getId()),
                    IdBridge.toAppointmentDepartment(d.getDepartment().getId()),
                    day, start, end, priority.getSelected());
        } else {
            ctx.appointments().rescheduleAppointment(existing.getId(), day, start, end);
            result = existing;
        }
        return true;
    }
}
