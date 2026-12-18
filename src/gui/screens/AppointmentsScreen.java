package gui.screens;

import Appointment.model.Appointment;
import Appointment.model.AppointmentPriority;
import Appointment.model.AppointmentStatus;
import Appointment.model.QueueStatus;
import Appointment.model.QueueToken;
import Consultation.Model.Consultation;
import gui.ActivityFeed;
import gui.NavItem;
import gui.Shell;
import gui.components.AppButton;
import gui.components.Avatar;
import gui.components.Card;
import gui.components.Chip;
import gui.components.EmptyState;
import gui.components.Formats;
import gui.components.Inputs;
import gui.components.ListTableModel;
import gui.components.RoundedPanel;
import gui.components.Scroll;
import gui.components.Segmented;
import gui.components.Stepper;
import gui.components.Tables;
import gui.components.TextInput;
import gui.components.Ui;
import gui.dialogs.AppointmentDialog;
import gui.dialogs.ConfirmDialog;
import gui.integration.IdBridge;
import gui.integration.Slots;
import gui.theme.Palette;
import gui.theme.Typography;
import people.Department;
import people.Doctor;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import static gui.components.ListTableModel.col;

/**
 * Appointments: book, reschedule, cancel and check patients in, as a list with a detail
 * panel or as a timeline of every doctor's day.
 */
public class AppointmentsScreen extends ScreenPanel {

    private enum Scope {
        TODAY("Today"), UPCOMING("Upcoming"), PAST("Past"), ALL("All");

        private final String label;

        Scope(String label) {
            this.label = label;
        }
    }

    private enum View {
        LIST("List"), TIMELINE("Timeline");

        private final String label;

        View(String label) {
            this.label = label;
        }
    }

    /** Combo entry; a null department stands for "All departments". */
    private record DeptOption(Department department) {
        String label() {
            return department == null ? "All departments" : department.getName();
        }
    }

    /** A table row: the appointment plus the names it refers to. */
    private record Row(Appointment a, String patient, String doctor, String department) {
        String when() {
            return Formats.relativeDay(a.getDate()) + ", " + Formats.time(a.getStartTime());
        }
    }

    private final boolean canManage;
    private final TextInput search = new TextInput("Patient, doctor or appointment ID…", "search");
    private final Segmented<Scope> scope = new Segmented<>(List.of(Scope.values()), s -> s.label);
    private final Segmented<View> view = new Segmented<>(List.of(View.values()), v -> v.label);
    private final JComboBox<DeptOption> department;
    private boolean loading;
    private boolean firstShow = true;

    private final ListTableModel<Row> model = new ListTableModel<>(
            col("When", Row::when),
            col("Patient", Row::patient),
            col("Doctor", Row::doctor),
            col("Department", Row::department),
            col("Priority", Object.class, r -> r.a().getPriority()),
            col("Status", Object.class, r -> r.a().getStatus()));
    private final JTable table = Tables.create(model);
    private final CardLayout tableCards = new CardLayout();
    private final JPanel tableHolder = new JPanel(tableCards);
    private final EmptyState noRows = new EmptyState("calendar", "No appointments", "");
    private final JPanel detail = Ui.transparent(new BorderLayout());

    private final CardLayout viewCards = new CardLayout();
    private final JPanel viewHolder = new JPanel(viewCards);
    private final AvailabilityBoard board = new AvailabilityBoard();
    private final JLabel boardDate = Ui.label("", Typography.BODY_BOLD, Palette.INK);
    private final CardLayout boardCards = new CardLayout();
    private final JPanel boardHolder = new JPanel(boardCards);
    private LocalDate boardDay = LocalDate.now();

    public AppointmentsScreen(Shell shell) {
        super(shell);
        canManage = shell.session().role().canManageAppointments();

        // Toolbar ------------------------------------------------------------
        department = Inputs.combo(new ArrayList<>(List.of(new DeptOption(null))), DeptOption::label);
        department.setPreferredSize(new Dimension(180, 38));
        search.setPreferredSize(new Dimension(230, 38));
        RoundedPanel toolbar = new RoundedPanel(new BorderLayout(12, 0), Palette.WHITE, 18)
                .withShadow().withStroke(Palette.alpha(Palette.LINE, 200)).padding(10, 12, 10, 12);
        toolbar.add(Ui.hstack(10, search, scope, department), BorderLayout.WEST);
        JPanel right = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.add(view);
        if (canManage) {
            AppButton book = new AppButton("Book appointment", "plus", AppButton.Variant.PRIMARY);
            book.addActionListener(e -> book());
            right.add(book);
        }
        toolbar.add(right, BorderLayout.EAST);

        // List view -------------------------------------------------------------
        Tables.widths(table, 130, 180, 170, 130, 96, 110);
        Tables.minWidths(table, 120, 150, 0, 0, 90, 104);
        Tables.avatarColumn(table, 1);
        Tables.chipColumn(table, 4,
                v -> Formats.priorityLabel((AppointmentPriority) v),
                v -> Formats.priorityKind((AppointmentPriority) v));
        Tables.chipColumn(table, 5,
                v -> Formats.appointmentLabel((AppointmentStatus) v),
                v -> Formats.appointmentKind((AppointmentStatus) v));
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showDetail(selected());
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Row r = selected();
                if (e.getClickCount() == 2 && r != null && canManage && r.a().getStatus() == AppointmentStatus.BOOKED) {
                    checkIn(r.a());
                }
            }
        });
        tableHolder.setOpaque(false);
        tableHolder.add(Scroll.of(table, Palette.WHITE), "table");
        tableHolder.add(noRows, "empty");
        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(), Palette.WHITE, 20)
                .withShadow().withStroke(Palette.alpha(Palette.LINE, 200)).padding(8, 6, 10, 6);
        tableCard.add(tableHolder);
        detail.setPreferredSize(new Dimension(330, 10));
        JPanel listView = Ui.transparent(new BorderLayout(16, 0));
        listView.add(tableCard, BorderLayout.CENTER);
        listView.add(detail, BorderLayout.EAST);

        // Timeline view ----------------------------------------------------------
        AppButton prev = new AppButton("", "chevronRight", AppButton.Variant.GHOST).iconOnly("Previous day");
        prev.setIcon(new javax.swing.ImageIcon(rotated()));
        prev.addActionListener(e -> moveBoard(-1));
        AppButton next = new AppButton("", "chevronRight", AppButton.Variant.GHOST).iconOnly("Next day");
        next.addActionListener(e -> moveBoard(1));
        AppButton today = new AppButton("Today", AppButton.Variant.SECONDARY).compact();
        today.addActionListener(e -> {
            boardDay = LocalDate.now();
            reloadBoard();
        });
        boardHolder.setOpaque(false);
        boardHolder.add(Scroll.of(board), "board");
        boardHolder.add(new EmptyState("stethoscope", "No active doctors",
                "Add doctors and their working hours to see the timeline."), "empty");
        Card boardCard = new Card("Doctor timeline", "Shifts, free slots and booked visits — hover a visit for details")
                .action(Ui.hstack(8, prev, boardDate, next, Ui.gap(6, 0), today))
                .body(boardHolder);

        viewHolder.setOpaque(false);
        viewHolder.add(listView, View.LIST.name());
        viewHolder.add(boardCard, View.TIMELINE.name());

        add(toolbar, BorderLayout.NORTH);
        add(viewHolder, BorderLayout.CENTER);

        search.onChange(this::reloadList);
        scope.onChange(s -> reloadList());
        department.addActionListener(e -> {
            if (!loading) {
                reloadList();
                reloadBoard();
            }
        });
        view.onChange(v -> {
            viewCards.show(viewHolder, v.name());
            search.setVisible(v == View.LIST);
            scope.setVisible(v == View.LIST);
            if (v == View.TIMELINE) {
                reloadBoard();
            }
        });
    }

    private static java.awt.Image rotated() {
        javax.swing.Icon icon = gui.components.Icons.get("chevronRight", 18, Palette.INK);
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(18, 18, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = img.createGraphics();
        g.rotate(Math.PI, 9, 9);
        icon.paintIcon(null, g, 0, 0);
        g.dispose();
        return img;
    }

    @Override
    public String title() {
        return "Appointments";
    }

    @Override
    public String subtitle() {
        return canManage ? "Book, reschedule, cancel and check patients in" : "Schedule overview (read only)";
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
            if (selected != null && selected.department() != null && selected.department().getId().equals(d.getId())) {
                department.setSelectedItem(option);
            }
        }
        loading = false;
        if (firstShow) {
            // Open on "Today" only when something is booked today; otherwise show what's coming up.
            firstShow = false;
            LocalDate today = LocalDate.now();
            boolean anyToday = ctx.appointments().getAppointments().stream().anyMatch(a -> a.getDate().equals(today));
            scope.setSelected(anyToday ? Scope.TODAY : Scope.UPCOMING);
            // The timeline opens on the first day that has bookings.
            boardDay = ctx.appointments().getAppointments().stream()
                    .map(Appointment::getDate).filter(d -> !d.isBefore(today))
                    .min(LocalDate::compareTo).orElse(today);
        }
        reloadList();
        reloadBoard();
    }

    private Department selectedDepartment() {
        DeptOption o = (DeptOption) department.getSelectedItem();
        return o == null ? null : o.department();
    }

    private Row selected() {
        return Tables.selected(table, model);
    }

    // ---------------------------------------------------------------- list

    private void reloadList() {
        Row previous = selected();
        String q = search.getText().trim().toLowerCase(Locale.ROOT);
        Department dept = selectedDepartment();
        String deptId = dept == null ? null : IdBridge.toAppointmentDepartment(dept.getId());
        LocalDate today = LocalDate.now();
        Scope s = scope.getSelected();

        List<Row> rows = new ArrayList<>();
        for (Appointment a : ctx.appointments().getAppointments()) {
            boolean inScope = switch (s) {
                case TODAY -> a.getDate().equals(today);
                case UPCOMING -> !a.getDate().isBefore(today);
                case PAST -> a.getDate().isBefore(today);
                case ALL -> true;
            };
            if (!inScope || (deptId != null && !deptId.equals(a.getDepartmentId()))) {
                continue;
            }
            Row r = new Row(a, ctx.patientName(a.getPatientId()), ctx.doctorName(a.getDoctorId()),
                    ctx.departmentName(a.getDepartmentId()));
            if (q.isEmpty() || r.patient().toLowerCase(Locale.ROOT).contains(q)
                    || r.doctor().toLowerCase(Locale.ROOT).contains(q)
                    || a.getId().toLowerCase(Locale.ROOT).contains(q)) {
                rows.add(r);
            }
        }
        Comparator<Row> order = Comparator.comparing((Row r) -> r.a().getDate())
                .thenComparing(r -> r.a().getStartTime());
        rows.sort(s == Scope.PAST ? order.reversed() : order);
        model.setRows(rows);

        if (previous != null) {
            Tables.select(table, model, r -> r.a().getId().equals(previous.a().getId()));
        }
        if (rows.isEmpty()) {
            boolean none = ctx.appointments().getAppointments().isEmpty();
            noRows.setText(none ? "No appointments yet" : "Nothing here",
                    none ? (canManage ? "Book the first visit with the Book appointment button." : "Bookings will appear here.")
                            : "Try another day range, department or search.");
            tableCards.show(tableHolder, "empty");
        } else {
            tableCards.show(tableHolder, "table");
            if (selected() == null) {
                table.setRowSelectionInterval(0, 0);
            }
        }
        showDetail(selected());
    }

    // -------------------------------------------------------------- detail

    private void showDetail(Row r) {
        detail.removeAll();
        Card card = new Card(null, null);
        if (r == null) {
            card.body(new EmptyState("calendar", "No appointment selected",
                    "Pick a visit to see its progress and actions.", 56));
        } else {
            card.body(detailBody(r));
        }
        detail.add(card);
        detail.revalidate();
        detail.repaint();
    }

    private JComponent detailBody(Row r) {
        Appointment a = r.a();
        JPanel panel = Ui.transparent(new BorderLayout(0, 16));

        JPanel identity = Ui.transparent(new BorderLayout(12, 0));
        identity.add(new Avatar(r.patient(), 48), BorderLayout.WEST);
        identity.add(Ui.vstack(4, Ui.label(r.patient(), Typography.H2, Palette.INK),
                Ui.hstack(6, new Chip(Formats.appointmentLabel(a.getStatus()), Formats.appointmentKind(a.getStatus())),
                        new Chip(Formats.priorityLabel(a.getPriority()), Formats.priorityKind(a.getPriority())))),
                BorderLayout.CENTER);

        Stepper stepper = new Stepper(List.of("Booked", "Checked in", "With doctor", "Done"));
        switch (a.getStatus()) {
            case BOOKED -> stepper.setState(0, false);
            case CHECKED_IN -> stepper.setState(1, false);
            case IN_PROGRESS -> stepper.setState(2, false);
            case COMPLETED -> stepper.setState(3, false);
            case CANCELLED, NO_SHOW -> stepper.setState(
                    ctx.appointments().getQueue().stream().anyMatch(t -> t.getAppointmentId().equals(a.getId())) ? 1 : 0, true);
        }

        JPanel facts = Ui.transparent(new GridLayout(0, 1, 0, 10));
        facts.add(Ui.fact("calendar", "When", Formats.relativeDay(a.getDate()) + "  ·  "
                + Formats.time(a.getStartTime()) + " – " + Formats.time(a.getEndTime())));
        facts.add(Ui.fact("stethoscope", "Doctor", r.doctor() + "  ·  " + r.department()));
        QueueToken token = tokenFor(a.getId());
        facts.add(Ui.fact("ticket", "Queue", token == null ? "Not checked in"
                : token.getTokenNumber() + "  ·  " + Formats.queueLabel(token.getQueueStatus())));
        facts.add(Ui.fact("info", "Reference", a.getId()));

        JPanel top = Ui.transparent(new BorderLayout(0, 16));
        top.add(identity, BorderLayout.NORTH);
        top.add(stepper, BorderLayout.CENTER);
        top.add(facts, BorderLayout.SOUTH);
        panel.add(top, BorderLayout.NORTH);

        JPanel actions = Ui.transparent(new GridLayout(0, 1, 0, 8));
        if (canManage && a.getStatus() == AppointmentStatus.BOOKED) {
            AppButton checkIn = new AppButton("Check in to queue", "ticket", AppButton.Variant.PRIMARY);
            checkIn.addActionListener(e -> checkIn(a));
            AppButton move = new AppButton("Reschedule", "clock", AppButton.Variant.SECONDARY);
            move.addActionListener(e -> reschedule(a));
            actions.add(checkIn);
            actions.add(move);
        }
        if (canManage && cancellable(a, token)) {
            AppButton cancel = new AppButton("Cancel appointment", "x", AppButton.Variant.DANGER);
            cancel.addActionListener(e -> cancel(a, r));
            actions.add(cancel);
        }
        if (a.getStatus() == AppointmentStatus.CHECKED_IN && shell.session().role().canAccess(NavItem.QUEUE)) {
            AppButton queue = new AppButton("Open patient queue", "queue", AppButton.Variant.SECONDARY);
            queue.addActionListener(e -> shell.navigate(NavItem.QUEUE));
            actions.add(queue);
        }
        Consultation c = ctx.consultationForAppointment(a.getId());
        if (c != null && shell.session().role().canAccess(NavItem.CONSULTATIONS)) {
            AppButton open = new AppButton("Open consultation", "clipboard", AppButton.Variant.SECONDARY);
            open.addActionListener(e -> shell.openConsultation(c.getId()));
            actions.add(open);
        }
        if (actions.getComponentCount() > 0) {
            panel.add(actions, BorderLayout.SOUTH);
        }
        return panel;
    }

    private QueueToken tokenFor(String appointmentId) {
        for (QueueToken t : ctx.appointments().getQueue()) {
            if (t.getAppointmentId().equals(appointmentId)) {
                return t;
            }
        }
        return null;
    }

    /** Mirrors the queue service: booked visits, or checked-in ones still waiting or just called. */
    private static boolean cancellable(Appointment a, QueueToken token) {
        if (a.getStatus() == AppointmentStatus.BOOKED) {
            return token == null || token.getQueueStatus() == QueueStatus.WAITING
                    || token.getQueueStatus() == QueueStatus.CALLED;
        }
        return a.getStatus() == AppointmentStatus.CHECKED_IN && token != null
                && (token.getQueueStatus() == QueueStatus.WAITING || token.getQueueStatus() == QueueStatus.CALLED);
    }

    // ------------------------------------------------------------- timeline

    private void moveBoard(int days) {
        boardDay = boardDay.plusDays(days);
        reloadBoard();
    }

    private void reloadBoard() {
        boardDate.setText(Formats.relativeDay(boardDay).equals(Formats.date(boardDay))
                ? Formats.LONG_DATE.format(boardDay)
                : Formats.relativeDay(boardDay) + " · " + Formats.date(boardDay));
        Department dept = selectedDepartment();
        List<Doctor> doctors = (dept == null
                ? ctx.doctors().getAllDoctors()
                : ctx.doctors().searchDoctorsByDepartment(dept.getName()))
                .stream().filter(Doctor::isActive).toList();
        List<AvailabilityBoard.Booking> bookings = ctx.appointments().getAppointments().stream()
                .filter(a -> a.getDate().equals(boardDay))
                .filter(a -> Slots.holdsSlot(a) || a.getStatus() == AppointmentStatus.CANCELLED)
                .map(a -> new AvailabilityBoard.Booking(a.getDoctorId(), a.getStartTime(), a.getEndTime(),
                        ctx.patientName(a.getPatientId()), a.getStatus(), a.getPriority()))
                .toList();
        board.setData(doctors, boardDay, bookings);
        boardCards.show(boardHolder, doctors.isEmpty() ? "empty" : "board");
    }

    // -------------------------------------------------------------- actions

    private void book() {
        if (ctx.patients().getPatientCount() == 0) {
            toast().info("Register a patient first", "Appointments are booked for registered patients.");
            return;
        }
        AppointmentDialog dialog = new AppointmentDialog(owner(), ctx);
        if (dialog.showDialog()) {
            Appointment a = dialog.result();
            String who = ctx.patientName(a.getPatientId());
            ctx.activity().post("Appointment booked", who + " · " + Formats.relativeDay(a.getDate()) + " "
                    + Formats.time(a.getStartTime()), ActivityFeed.Kind.SUCCESS);
            toast().success("Appointment booked", who + " with " + ctx.doctorName(a.getDoctorId()) + ", "
                    + Formats.relativeDay(a.getDate()) + " at " + Formats.time(a.getStartTime()) + ".");
            scope.setSelected(a.getDate().equals(LocalDate.now()) ? Scope.TODAY : Scope.UPCOMING);
            reloadList();
            Tables.select(table, model, r -> r.a().getId().equals(a.getId()));
            reloadBoard();
        }
    }

    private void reschedule(Appointment a) {
        AppointmentDialog dialog = new AppointmentDialog(owner(), ctx, a);
        if (dialog.showDialog()) {
            ctx.activity().post("Appointment rescheduled", ctx.patientName(a.getPatientId()) + " · "
                    + Formats.relativeDay(a.getDate()) + " " + Formats.time(a.getStartTime()), ActivityFeed.Kind.INFO);
            toast().success("Rescheduled", "New time: " + Formats.relativeDay(a.getDate()) + " at "
                    + Formats.time(a.getStartTime()) + ".");
            if (a.getDate().isAfter(LocalDate.now()) && scope.getSelected() == Scope.TODAY) {
                scope.setSelected(Scope.UPCOMING);
            }
            reloadList();
            reloadBoard();
        }
    }

    private void checkIn(Appointment a) {
        try {
            QueueToken token = ctx.appointments().checkInPatient(a.getId());
            String who = ctx.patientName(a.getPatientId());
            ctx.activity().post("Patient checked in", who + " · token " + token.getTokenNumber(), ActivityFeed.Kind.SUCCESS);
            toast().success("Checked in · " + token.getTokenNumber(), who + " is waiting for "
                    + ctx.doctorName(a.getDoctorId()) + ".");
        } catch (RuntimeException ex) {
            toast().error("Couldn't check in", ex.getMessage());
        }
        reloadList();
        reloadBoard();
    }

    private void cancel(Appointment a, Row r) {
        if (!ConfirmDialog.ask(owner(), "Cancel this appointment?",
                r.patient() + " with " + r.doctor() + " on " + Formats.date(a.getDate()) + " at "
                        + Formats.time(a.getStartTime()) + ". The slot becomes free again.", "Cancel appointment", true)) {
            return;
        }
        try {
            ctx.appointments().cancelAppointment(a.getId());
            ctx.activity().post("Appointment cancelled", r.patient() + " · " + Formats.date(a.getDate()),
                    ActivityFeed.Kind.INFO);
            toast().info("Appointment cancelled", "The slot is free for other patients.");
        } catch (RuntimeException ex) {
            toast().error("Couldn't cancel", ex.getMessage());
        }
        reloadList();
        reloadBoard();
    }
}
