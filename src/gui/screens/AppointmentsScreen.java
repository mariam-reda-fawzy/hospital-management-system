package gui.screens;

import gui.Shell;
import gui.components.Card;
import gui.components.Chip;
import gui.components.EmptyState;
import gui.components.Formats;
import gui.components.IconBadge;
import gui.components.Inputs;
import gui.components.RoundedPanel;
import gui.components.Scroll;
import gui.components.Segmented;
import gui.components.Ui;
import gui.theme.Palette;
import gui.theme.Typography;
import people.Department;
import people.Doctor;

import javax.swing.JComboBox;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Appointments: until the appointment backend exists this screen shows the
 * real doctor availability (from working days/hours) so reception can see
 * who is on shift, plus a preview of the appointment lifecycle.
 */
public class AppointmentsScreen extends ScreenPanel {

    private final Segmented<DayOfWeek> days = new Segmented<>(Arrays.asList(DayOfWeek.values()), Formats::day);
    /** Combo entry; a null department stands for "All departments". */
    private record DeptOption(Department department) {
        String label() {
            return department == null ? "All departments" : department.getName();
        }
    }

    private final JComboBox<DeptOption> department;
    private final AvailabilityBoard board = new AvailabilityBoard();
    private final CardLayout cards = new CardLayout();
    private final JPanel boardHolder = new JPanel(cards);
    private boolean loading;

    public AppointmentsScreen(Shell shell) {
        super(shell);

        // Banner -----------------------------------------------------------
        RoundedPanel banner = new RoundedPanel(new BorderLayout(14, 0), Palette.BLUSH_SOFT, 18)
                .withStroke(Palette.BLUSH).padding(14, 16, 14, 16);
        banner.add(new IconBadge("clock", 40, Palette.BLUSH, Palette.CORAL_DARK, true), BorderLayout.WEST);
        banner.add(Ui.vstack(2,
                Ui.label("Booking opens soon", Typography.BODY_BOLD, Palette.INK),
                Ui.label("Booking, rescheduling and status tracking will plug into this board once the appointment "
                        + "service is connected. Meanwhile, use it to see who is on shift.", Typography.SMALL, Palette.MUTED)),
                BorderLayout.CENTER);
        JPanel lifecycle = Ui.hstack(6,
                new Chip("Booked", Chip.Kind.INFO),
                new Chip("Checked in", Chip.Kind.SUCCESS),
                new Chip("In progress", Chip.Kind.SOLID),
                new Chip("Completed", Chip.Kind.NEUTRAL),
                new Chip("Cancelled", Chip.Kind.WARNING),
                new Chip("No show", Chip.Kind.DANGER));
        banner.add(lifecycle, BorderLayout.EAST);

        // Board ------------------------------------------------------------
        department = Inputs.combo(new ArrayList<>(List.of(new DeptOption(null))), DeptOption::label);
        department.setPreferredSize(new Dimension(190, 38));
        department.addActionListener(e -> reloadBoard());
        days.setSelected(LocalDate.now().getDayOfWeek());
        days.onChange(d -> reloadBoard());

        boardHolder.setOpaque(false);
        boardHolder.add(Scroll.of(board), "board");
        boardHolder.add(new EmptyState("stethoscope", "No active doctors",
                "Add doctors and their working hours to see availability here."), "empty");

        Card boardCard = new Card("Doctor availability", "Shifts and appointment slots for the selected day")
                .action(Ui.hstack(10, days, department))
                .body(boardHolder);

        add(banner, BorderLayout.NORTH);
        add(boardCard, BorderLayout.CENTER);
    }

    @Override
    public String title() {
        return "Appointments";
    }

    @Override
    public String subtitle() {
        return "Doctor availability · booking arrives with the appointment module";
    }

    @Override
    public void refresh() {
        DeptOption selected = (DeptOption) department.getSelectedItem();
        loading = true;
        department.removeAllItems();
        department.addItem(new DeptOption(null));
        for (Department d : ctx.departments().getAllDepartments()) {
            DeptOption option = new DeptOption(d);
            department.addItem(option);
            if (selected != null && selected.department() == d) {
                department.setSelectedItem(option);
            }
        }
        loading = false;
        reloadBoard();
    }

    private void reloadBoard() {
        if (loading) {
            return;
        }
        DeptOption option = (DeptOption) department.getSelectedItem();
        Department dept = option == null ? null : option.department();
        List<Doctor> doctors = (dept == null
                ? ctx.doctors().getAllDoctors()
                : ctx.doctors().searchDoctorsByDepartment(dept.getName()))
                .stream().filter(Doctor::isActive).toList();
        board.setData(doctors, days.getSelected());
        cards.show(boardHolder, doctors.isEmpty() ? "empty" : "board");
    }
}
