package gui.screens;

import Appointment.model.Appointment;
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
import gui.components.RoundedPanel;
import gui.components.Scroll;
import gui.components.StatCard;
import gui.components.Ui;
import gui.dialogs.ConfirmDialog;
import gui.dialogs.StartConsultationDialog;
import gui.theme.Palette;
import gui.theme.Typography;
import people.Doctor;

import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Patient queue: arrivals are checked in on the left, and each doctor gets a lane with the
 * patient being served and everyone waiting, ordered the way the queue service calls them
 * (priority first, then check-in time).
 */
public class QueueScreen extends ScreenPanel {

    private static final Comparator<QueueToken> CALL_ORDER =
            Comparator.comparingInt((QueueToken t) -> t.getPriority().getValue()).thenComparing(QueueToken::getCheckInTime);

    private final boolean canManage;
    private final boolean canConsult;

    private final StatCard waitingCard = new StatCard("Waiting", "queue", Palette.TEAL);
    private final StatCard calledCard = new StatCard("Called", "bell", Palette.CORAL);
    private final StatCard withDoctorCard = new StatCard("With a doctor", "stethoscope", Palette.TEAL_DEEP);
    private final StatCard doneCard = new StatCard("Seen today", "check", Palette.CORAL_DARK);

    private final JPanel arrivals = new gui.components.ScrollablePanel(null);
    private final JPanel lanes = Ui.transparent(null);
    private final CardLayout laneCards = new CardLayout();
    private final JPanel laneHolder = new JPanel(laneCards);
    private final Timer ticker;

    public QueueScreen(Shell shell) {
        super(shell);
        canManage = shell.session().role().canManageAppointments();
        canConsult = shell.session().role().canConsult();

        JPanel stats = Ui.transparent(new GridLayout(1, 4, 14, 0));
        stats.add(waitingCard);
        stats.add(calledCard);
        stats.add(withDoctorCard);
        stats.add(doneCard);

        arrivals.setLayout(new BoxLayout(arrivals, BoxLayout.Y_AXIS));
        arrivals.setOpaque(false);
        Card arrivalsCard = new Card("Arrivals today", canManage ? "Check patients in as they arrive"
                : "Booked visits not checked in yet").body(Scroll.of(arrivals));
        arrivalsCard.setPreferredSize(new Dimension(330, 10));

        lanes.setLayout(new BoxLayout(lanes, BoxLayout.X_AXIS));
        laneHolder.setOpaque(false);
        laneHolder.add(Scroll.of(lanes), "lanes");
        laneHolder.add(new EmptyState("queue", "The queue is empty",
                "Checked-in patients appear here in a lane for their doctor.", 60), "empty");
        Card lanesCard = new Card("Doctor lanes", "Urgent and high priority patients are called first")
                .body(laneHolder);

        JPanel body = Ui.transparent(new BorderLayout(16, 0));
        body.add(arrivalsCard, BorderLayout.WEST);
        body.add(lanesCard, BorderLayout.CENTER);
        add(stats, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);

        // Waiting times tick over while the screen is open.
        ticker = new Timer(30_000, e -> {
            if (isShowing()) {
                refresh();
            }
        });
        ticker.start();
    }

    @Override
    public String title() {
        return "Patient Queue";
    }

    @Override
    public String subtitle() {
        return "Live waiting room by doctor and priority";
    }

    @Override
    public void refresh() {
        List<QueueToken> queue = ctx.appointments().getQueue();
        LocalDate today = LocalDate.now();
        long waiting = queue.stream().filter(t -> t.getQueueStatus() == QueueStatus.WAITING).count();
        long called = queue.stream().filter(t -> t.getQueueStatus() == QueueStatus.CALLED).count();
        long withDoctor = queue.stream().filter(t -> t.getQueueStatus() == QueueStatus.IN_CONSULTATION).count();
        long done = queue.stream().filter(t -> t.getQueueStatus() == QueueStatus.COMPLETED
                && t.getCheckInTime().toLocalDate().equals(today)).count();
        waitingCard.setValue(String.valueOf(waiting));
        waitingCard.setCaption(waiting == 1 ? "patient in the waiting room" : "patients in the waiting room");
        calledCard.setValue(String.valueOf(called));
        calledCard.setCaption("called, on their way in");
        withDoctorCard.setValue(String.valueOf(withDoctor));
        withDoctorCard.setCaption("consultations in progress");
        doneCard.setValue(String.valueOf(done));
        doneCard.setCaption("completed visits today");

        refreshArrivals(today);
        refreshLanes(queue);
    }

    // ------------------------------------------------------------- arrivals

    private void refreshArrivals(LocalDate today) {
        arrivals.removeAll();
        List<Appointment> booked = ctx.appointments().getAppointments().stream()
                .filter(a -> a.getDate().equals(today) && a.getStatus() == AppointmentStatus.BOOKED)
                .sorted(Comparator.comparing(Appointment::getStartTime))
                .toList();
        if (booked.isEmpty()) {
            EmptyState none = new EmptyState("check", "Everyone is in",
                    "No booked visits left to check in today.", 52);
            none.setAlignmentX(Component.LEFT_ALIGNMENT);
            arrivals.add(none);
        }
        for (Appointment a : booked) {
            RoundedPanel row = new RoundedPanel(new BorderLayout(10, 0), Palette.CANVAS, 14).padding(10, 12, 10, 10);
            JPanel text = Ui.vstack(2,
                    Ui.hstack(8, Ui.label(Formats.time(a.getStartTime()), Typography.BODY_BOLD, Palette.TEAL_DARK),
                            new Chip(Formats.priorityLabel(a.getPriority()), Formats.priorityKind(a.getPriority()))),
                    Ui.label(ctx.patientName(a.getPatientId()), Typography.BODY_BOLD, Palette.INK),
                    Ui.label(ctx.doctorName(a.getDoctorId()), Typography.SMALL, Palette.MUTED));
            row.add(text, BorderLayout.CENTER);
            if (canManage) {
                AppButton in = new AppButton("Check in", "ticket", AppButton.Variant.PRIMARY).compact();
                in.addActionListener(e -> checkIn(a));
                JPanel holder = Ui.transparent(new java.awt.GridBagLayout());
                holder.add(in);
                row.add(holder, BorderLayout.EAST);
            }
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
            arrivals.add(row);
            arrivals.add(Ui.gap(0, 8));
        }
        arrivals.revalidate();
        arrivals.repaint();
    }

    // ---------------------------------------------------------------- lanes

    private void refreshLanes(List<QueueToken> queue) {
        Map<String, List<QueueToken>> byDoctor = new LinkedHashMap<>();
        queue.stream()
                .filter(t -> t.getQueueStatus() == QueueStatus.WAITING || t.getQueueStatus() == QueueStatus.CALLED
                        || t.getQueueStatus() == QueueStatus.IN_CONSULTATION)
                .sorted(CALL_ORDER)
                .forEach(t -> byDoctor.computeIfAbsent(t.getDoctorId(), k -> new ArrayList<>()).add(t));

        lanes.removeAll();
        for (Map.Entry<String, List<QueueToken>> entry : byDoctor.entrySet()) {
            JComponent lane = lane(entry.getKey(), entry.getValue());
            lane.setAlignmentY(Component.TOP_ALIGNMENT);
            lanes.add(lane);
            lanes.add(Ui.gap(14, 0));
        }
        lanes.revalidate();
        lanes.repaint();
        laneCards.show(laneHolder, byDoctor.isEmpty() ? "empty" : "lanes");
    }

    private JComponent lane(String doctorId, List<QueueToken> tokens) {
        Doctor doctor = ctx.findDoctor(doctorId);
        QueueToken serving = tokens.stream()
                .filter(t -> t.getQueueStatus() == QueueStatus.CALLED || t.getQueueStatus() == QueueStatus.IN_CONSULTATION)
                .findFirst().orElse(null);
        List<QueueToken> waiting = tokens.stream().filter(t -> t.getQueueStatus() == QueueStatus.WAITING).toList();

        RoundedPanel lane = new RoundedPanel(new BorderLayout(0, 12), Palette.CANVAS, 18).padding(14, 14, 14, 14);
        lane.setPreferredSize(new Dimension(300, 10));
        lane.setMaximumSize(new Dimension(300, Integer.MAX_VALUE));

        // Header: doctor and the call button.
        String name = ctx.doctorName(doctorId);
        JPanel header = Ui.transparent(new BorderLayout(10, 0));
        header.add(new Avatar(name.replace("Dr. ", ""), 38), BorderLayout.WEST);
        header.add(Ui.vstack(0, Ui.label(name, Typography.BODY_BOLD, Palette.INK),
                Ui.label((doctor == null ? "" : doctor.getDepartment().getName() + "  ·  ")
                        + waiting.size() + " waiting", Typography.SMALL, Palette.MUTED)), BorderLayout.CENTER);

        JPanel top = Ui.transparent(new BorderLayout(0, 12));
        top.add(header, BorderLayout.NORTH);
        top.add(servingBox(doctorId, serving, waiting.size()), BorderLayout.CENTER);
        lane.add(top, BorderLayout.NORTH);

        // Waiting list in call order.
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);
        int position = 1;
        for (QueueToken t : waiting) {
            list.add(waitingRow(t, position++));
            list.add(Ui.gap(0, 6));
        }
        if (waiting.isEmpty()) {
            list.add(Ui.label("Nobody else is waiting.", Typography.SMALL, Palette.MUTED));
        }
        JPanel listHolder = Ui.transparent(new BorderLayout(0, 8));
        listHolder.add(Ui.label("UP NEXT", Typography.TINY, Palette.MUTED), BorderLayout.NORTH);
        listHolder.add(Scroll.of(list), BorderLayout.CENTER);
        lane.add(listHolder, BorderLayout.CENTER);
        return lane;
    }

    /** The big "now serving" card, or the call-next prompt when nobody is called. */
    private JComponent servingBox(String doctorId, QueueToken serving, int waiting) {
        RoundedPanel box = new RoundedPanel(new BorderLayout(0, 10), Palette.WHITE, 16)
                .withStroke(Palette.alpha(Palette.LINE, 200)).padding(14, 14, 14, 14);
        if (serving == null) {
            box.add(Ui.vstack(2, Ui.label("NOW SERVING", Typography.TINY, Palette.MUTED),
                    Ui.label("Nobody called yet", Typography.BODY_BOLD, Palette.MUTED)), BorderLayout.NORTH);
            AppButton call = new AppButton("Call next patient", "bell", AppButton.Variant.PRIMARY);
            call.setEnabled(waiting > 0);
            call.addActionListener(e -> callNext(doctorId));
            box.add(call, BorderLayout.SOUTH);
            return box;
        }
        boolean inRoom = serving.getQueueStatus() == QueueStatus.IN_CONSULTATION;
        box.setFill(inRoom ? Palette.ICE_SOFT : Palette.BLUSH_SOFT);
        JPanel head = Ui.transparent(new BorderLayout());
        head.add(Ui.label("NOW SERVING", Typography.TINY, Palette.MUTED), BorderLayout.WEST);
        head.add(new Chip(Formats.queueLabel(serving.getQueueStatus()), Formats.queueKind(serving.getQueueStatus())),
                BorderLayout.EAST);
        box.add(Ui.vstack(4, head,
                Ui.label(serving.getTokenNumber(), Typography.font(Font.BOLD, 30), inRoom ? Palette.TEAL_DEEP : Palette.CORAL_DARK),
                Ui.label(ctx.patientName(serving.getPatientId()), Typography.BODY_BOLD, Palette.INK),
                Ui.label(Formats.priorityLabel(serving.getPriority()) + " priority  ·  checked in "
                        + Formats.waited(serving.getCheckInTime()) + " ago", Typography.SMALL, Palette.MUTED)),
                BorderLayout.CENTER);

        JPanel actions = Ui.transparent(new GridLayout(0, 1, 0, 6));
        if (inRoom) {
            Consultation c = ctx.consultationForAppointment(serving.getAppointmentId());
            if (c != null && shell.session().role().canAccess(NavItem.CONSULTATIONS)) {
                AppButton open = new AppButton("Open consultation", "clipboard", AppButton.Variant.PRIMARY);
                open.addActionListener(e -> shell.openConsultation(c.getId()));
                actions.add(open);
            } else {
                actions.add(Ui.label("In the consultation room.", Typography.SMALL, Palette.TEAL_DARK));
            }
        } else {
            if (canConsult) {
                AppButton start = new AppButton("Start consultation", "play", AppButton.Variant.PRIMARY);
                start.addActionListener(e -> startConsultation(serving));
                actions.add(start);
            }
            JPanel pair = Ui.transparent(new GridLayout(1, 0, 6, 0));
            AppButton noShow = new AppButton("No response", "alert", AppButton.Variant.SECONDARY).compact();
            noShow.addActionListener(e -> noResponse(serving));
            pair.add(noShow);
            if (canManage) {
                AppButton cancel = new AppButton("Cancel", "x", AppButton.Variant.DANGER).compact();
                cancel.addActionListener(e -> cancel(serving));
                pair.add(cancel);
            }
            actions.add(pair);
        }
        box.add(actions, BorderLayout.SOUTH);
        return box;
    }

    private JComponent waitingRow(QueueToken t, int position) {
        RoundedPanel row = new RoundedPanel(new BorderLayout(10, 0), Palette.WHITE, 12).padding(8, 10, 8, 8);
        JPanel badge = Ui.vstack(0, Ui.label(t.getTokenNumber(), Typography.BODY_BOLD, Palette.TEAL_DARK),
                Ui.label("#" + position, Typography.TINY, Palette.MUTED));
        row.add(badge, BorderLayout.WEST);
        row.add(Ui.vstack(2, Ui.label(ctx.patientName(t.getPatientId()), Typography.SMALL_BOLD, Palette.INK),
                Ui.label("waiting " + Formats.waited(t.getCheckInTime()), Typography.SMALL, Palette.MUTED)),
                BorderLayout.CENTER);
        JPanel east = Ui.transparent(new java.awt.GridBagLayout());
        east.add(new Chip(Formats.priorityLabel(t.getPriority()), Formats.priorityKind(t.getPriority())));
        if (canManage) {
            AppButton x = new AppButton("", "x", AppButton.Variant.GHOST).iconOnly("Cancel this visit");
            x.addActionListener(e -> cancel(t));
            east.add(x);
        }
        row.add(east, BorderLayout.EAST);
        row.setBorder(new EmptyBorder(0, 0, 0, 0));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    // -------------------------------------------------------------- actions

    private void checkIn(Appointment a) {
        try {
            QueueToken token = ctx.appointments().checkInPatient(a.getId());
            String who = ctx.patientName(a.getPatientId());
            ctx.activity().post("Patient checked in", who + " · token " + token.getTokenNumber(), ActivityFeed.Kind.SUCCESS);
            toast().success("Checked in · " + token.getTokenNumber(), who + " joined "
                    + ctx.doctorName(a.getDoctorId()) + "'s lane.");
        } catch (RuntimeException ex) {
            toast().error("Couldn't check in", ex.getMessage());
        }
        refresh();
    }

    private void callNext(String doctorId) {
        try {
            QueueToken next = ctx.appointments().callNextPatient(doctorId);
            if (next == null) {
                toast().info("Nobody waiting", "There is no one in this lane.");
            } else {
                String who = ctx.patientName(next.getPatientId());
                ctx.activity().post("Patient called", next.getTokenNumber() + " · " + who + " → "
                        + ctx.doctorName(doctorId), ActivityFeed.Kind.INFO);
                toast().info("Calling " + next.getTokenNumber(), who + ", please go to " + ctx.doctorName(doctorId) + ".");
            }
        } catch (RuntimeException ex) {
            toast().error("Couldn't call the next patient", ex.getMessage());
        }
        refresh();
    }

    private void startConsultation(QueueToken token) {
        Appointment a = ctx.findAppointment(token.getAppointmentId());
        if (a == null) {
            toast().error("Appointment missing", "The appointment for this token no longer exists.");
            return;
        }
        StartConsultationDialog dialog = new StartConsultationDialog(owner(), ctx, a);
        if (dialog.showDialog()) {
            Consultation c = dialog.result();
            ctx.activity().post("Consultation started", ctx.patientName(a.getPatientId()) + " · "
                    + ctx.doctorName(a.getDoctorId()), ActivityFeed.Kind.INFO);
            toast().success("Consultation started", "Record " + c.getId() + " is open.");
            if (shell.session().role().canAccess(NavItem.CONSULTATIONS)) {
                shell.openConsultation(c.getId());
            } else {
                refresh();
            }
        }
    }

    private void noResponse(QueueToken token) {
        String who = ctx.patientName(token.getPatientId());
        if (!ConfirmDialog.ask(owner(), "Mark " + token.getTokenNumber() + " as no response?",
                who + " did not answer the call. The visit is recorded as a no-show.", "Mark no response", true)) {
            return;
        }
        try {
            ctx.appointments().markPatientNoResponse(token.getAppointmentId());
            ctx.activity().post("No response", token.getTokenNumber() + " · " + who, ActivityFeed.Kind.WARNING);
        } catch (RuntimeException ex) {
            toast().error("Couldn't update the queue", ex.getMessage());
        }
        refresh();
    }

    private void cancel(QueueToken token) {
        String who = ctx.patientName(token.getPatientId());
        if (!ConfirmDialog.ask(owner(), "Cancel " + who + "'s visit?",
                "Token " + token.getTokenNumber() + " leaves the queue and the appointment is cancelled.",
                "Cancel visit", true)) {
            return;
        }
        try {
            ctx.appointments().cancelAppointment(token.getAppointmentId());
            ctx.activity().post("Visit cancelled", token.getTokenNumber() + " · " + who, ActivityFeed.Kind.INFO);
            toast().info("Visit cancelled", who + " was removed from the queue.");
        } catch (RuntimeException ex) {
            toast().error("Couldn't cancel", ex.getMessage());
        }
        refresh();
    }
}
