package gui.screens;

import Consultation.Model.Consultation;
import Consultation.Model.ConsultationStatus;
import Consultation.Model.Prescription;
import Consultation.Model.PrescriptionItem;
import Consultation.Model.VitalSigns;
import gui.ActivityFeed;
import gui.NavItem;
import gui.Shell;
import gui.components.AppButton;
import gui.components.Card;
import gui.components.Chip;
import gui.components.EmptyState;
import gui.components.Formats;
import gui.components.IconBadge;
import gui.components.RoundedPanel;
import gui.components.Scroll;
import gui.components.ScrollablePanel;
import gui.components.Segmented;
import gui.components.TextInput;
import gui.components.Ui;
import gui.dialogs.CompleteConsultationDialog;
import gui.dialogs.PrescriptionDialog;
import gui.theme.Palette;
import gui.theme.Typography;
import model.billing.Invoice;

import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * Consultations: vital signs, symptoms, diagnosis and prescriptions for each visit. Visits are
 * started from the patient queue; here doctors prescribe and complete them.
 */
public class ConsultationsScreen extends ScreenPanel {

    private enum Filter {
        ACTIVE("In progress"), COMPLETED("Completed"), ALL("All");

        private final String label;

        Filter(String label) {
            this.label = label;
        }
    }

    private final boolean canConsult;
    private final TextInput search = new TextInput("Patient, doctor or ID…", "search");
    private final Segmented<Filter> filter = new Segmented<>(List.of(Filter.values()), f -> f.label);
    private final DefaultListModel<Consultation> listModel = new DefaultListModel<>();
    private final JList<Consultation> list = new JList<>(listModel);
    private final CardLayout listCards = new CardLayout();
    private final JPanel listHolder = new JPanel(listCards);
    private final EmptyState noRows = new EmptyState("clipboard", "No consultations", "");
    private final CardLayout detailCards = new CardLayout();
    private final JPanel detailHolder = new JPanel(detailCards);
    private final ScrollablePanel detail = new ScrollablePanel(new BorderLayout(0, 16));
    private boolean updating;
    private String focusId;

    public ConsultationsScreen(Shell shell) {
        super(shell);
        canConsult = shell.session().role().canConsult();

        list.setCellRenderer(new Renderer());
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setOpaque(false);
        list.setFixedCellHeight(88);
        list.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !updating) {
                showDetail(list.getSelectedValue());
            }
        });
        listHolder.setOpaque(false);
        listHolder.add(Scroll.of(list), "list");
        listHolder.add(noRows, "empty");

        Card listCard = new Card("Visits", "Newest first");
        JPanel listBody = Ui.transparent(new BorderLayout(0, 12));
        listBody.add(Ui.vstack(10, search, Ui.hstack(0, filter)), BorderLayout.NORTH);
        listBody.add(listHolder, BorderLayout.CENTER);
        listCard.body(listBody);
        listCard.setPreferredSize(new Dimension(340, 10));
        search.onChange(this::reloadList);
        filter.onChange(f -> reloadList());

        detailHolder.setOpaque(false);
        Card empty = new Card(null, null).body(new EmptyState("stethoscope", "No consultation selected",
                "Consultations start from the patient queue when a doctor sees a called patient."));
        detailHolder.add(empty, "empty");
        detailHolder.add(Scroll.of(detail), "detail");

        add(listCard, BorderLayout.WEST);
        add(detailHolder, BorderLayout.CENTER);
        ((BorderLayout) getLayout()).setHgap(16);
    }

    @Override
    public String title() {
        return "Consultations";
    }

    @Override
    public String subtitle() {
        return canConsult ? "Examine, prescribe and complete visits" : "Visit records (read only)";
    }

    /** Selects this consultation the next time the screen refreshes. */
    public void focus(String consultationId) {
        focusId = consultationId;
        filter.setSelected(Filter.ALL);
        search.setText("");
    }

    @Override
    public void refresh() {
        reloadList();
    }

    private void reloadList() {
        Consultation previous = list.getSelectedValue();
        String wanted = focusId != null ? focusId : previous == null ? null : previous.getId();
        focusId = null;
        String q = search.getText().trim().toLowerCase(Locale.ROOT);
        Filter f = filter.getSelected();
        List<Consultation> rows = ctx.allConsultations().stream()
                .filter(c -> switch (f) {
                    case ACTIVE -> c.getStatus() == ConsultationStatus.IN_PROGRESS;
                    case COMPLETED -> c.getStatus() == ConsultationStatus.COMPLETED;
                    case ALL -> true;
                })
                .filter(c -> q.isEmpty() || c.getId().toLowerCase(Locale.ROOT).contains(q)
                        || ctx.patientName(c.getPatientId()).toLowerCase(Locale.ROOT).contains(q)
                        || ctx.doctorName(c.getDoctorId()).toLowerCase(Locale.ROOT).contains(q))
                .toList();
        updating = true;
        listModel.clear();
        rows.forEach(listModel::addElement);
        updating = false;
        int index = 0;
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).getId().equals(wanted)) {
                index = i;
            }
        }
        if (rows.isEmpty()) {
            boolean none = ctx.allConsultations().isEmpty();
            noRows.setText(none ? "No consultations yet" : "Nothing matches",
                    none ? "Start one from the patient queue once a patient is called." : "Try another search or filter.");
            listCards.show(listHolder, "empty");
            showDetail(null);
        } else {
            listCards.show(listHolder, "list");
            list.setSelectedIndex(index);
            list.ensureIndexIsVisible(index);
            showDetail(list.getSelectedValue());
        }
    }

    // ---------------------------------------------------------------- detail

    private void showDetail(Consultation c) {
        if (c == null) {
            detailCards.show(detailHolder, "empty");
            return;
        }
        detail.removeAll();
        detail.add(header(c), BorderLayout.NORTH);
        JPanel columns = Ui.transparent(new GridLayout(1, 2, 16, 0));
        columns.add(Ui.vstack(16, vitalsCard(c.getVitalSigns()), notesCard(c)));
        columns.add(Ui.vstack(16, prescriptionsCard(c), historyCard(c)));
        detail.add(columns, BorderLayout.CENTER);
        detail.revalidate();
        detail.repaint();
        detailCards.show(detailHolder, "detail");
    }

    private JComponent header(Consultation c) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(16, 0), Palette.WHITE, 20)
                .withShadow().withStroke(Palette.alpha(Palette.LINE, 200)).padding(18, 22, 18, 22);
        card.add(Ui.vstack(6,
                Ui.hstack(12, Ui.label(ctx.patientName(c.getPatientId()), Typography.H1, Palette.INK),
                        new Chip(Formats.consultationLabel(c.getStatus()), Formats.consultationKind(c.getStatus()))),
                Ui.label(ctx.doctorName(c.getDoctorId()) + "  ·  " + Formats.dateTime(c.getCreatedAt()) + "  ·  "
                        + c.getId() + "  ·  visit " + c.getAppointmentId(), Typography.SMALL, Palette.MUTED)),
                BorderLayout.CENTER);
        if (canConsult && c.getStatus() == ConsultationStatus.IN_PROGRESS) {
            AppButton prescribe = new AppButton("Prescribe", "pill", AppButton.Variant.SECONDARY);
            prescribe.addActionListener(e -> prescribe(c));
            AppButton complete = new AppButton("Complete visit", "check", AppButton.Variant.PRIMARY);
            complete.addActionListener(e -> complete(c));
            JPanel actions = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            actions.add(prescribe);
            actions.add(complete);
            JPanel holder = Ui.transparent(new java.awt.GridBagLayout());
            holder.add(actions);
            card.add(holder, BorderLayout.EAST);
        }
        return card;
    }

    private JComponent vitalsCard(VitalSigns v) {
        Card card = new Card("Vital signs", "Recorded when the visit started");
        JPanel grid = Ui.transparent(new GridLayout(2, 2, 10, 10));
        String bp = v.getBloodPressure();
        int systolic = 0;
        int diastolic = 0;
        try {
            systolic = Integer.parseInt(bp.substring(0, bp.indexOf('/')).trim());
            diastolic = Integer.parseInt(bp.substring(bp.indexOf('/') + 1).trim());
        } catch (RuntimeException ignored) {
            // free-text value from older data: show it without a flag
        }
        String bpFlag = systolic == 0 ? "" : systolic >= 140 || diastolic >= 90 ? "High" : systolic < 90 ? "Low" : "Normal";
        grid.add(vital("heart", "Blood pressure", bp + " mmHg", bpFlag));
        int hr = v.getHeartRate();
        grid.add(vital("pulse", "Heart rate", hr + " bpm", hr > 100 ? "High" : hr < 60 ? "Low" : "Normal"));
        int o2 = v.getOxygenPercent();
        grid.add(vital("drop", "Oxygen", o2 + " %", o2 < 95 ? "Low" : "Normal"));
        double t = v.getTemperature();
        grid.add(vital("thermometer", "Temperature", String.format(Locale.ENGLISH, "%.1f °C", t),
                t >= 37.5 ? "Fever" : t < 35.5 ? "Low" : "Normal"));
        card.body(top(grid));
        return card;
    }

    private JComponent vital(String icon, String label, String value, String flag) {
        boolean normal = flag.isEmpty() || flag.equals("Normal");
        RoundedPanel tile = new RoundedPanel(new BorderLayout(10, 0), normal ? Palette.CANVAS : Palette.BLUSH_SOFT, 14)
                .padding(10, 12, 10, 12);
        tile.add(new IconBadge(icon, 34, normal ? Palette.ICE : Palette.BLUSH, normal ? Palette.TEAL : Palette.CORAL_DARK, true),
                BorderLayout.WEST);
        JLabel flagLabel = Ui.label(flag.isEmpty() ? " " : flag, Typography.SMALL_BOLD, normal ? Palette.TEAL_DARK : Palette.CORAL_DARK);
        tile.add(Ui.vstack(0, Ui.label(label.toUpperCase(), Typography.TINY, Palette.MUTED),
                Ui.label(value, Typography.H3, Palette.INK), flagLabel), BorderLayout.CENTER);
        tile.getAccessibleContext().setAccessibleName(label + " " + value + (flag.isEmpty() ? "" : ", " + flag));
        return tile;
    }

    private JComponent notesCard(Consultation c) {
        Card card = new Card("Clinical notes", null);
        JPanel facts = Ui.transparent(new GridLayout(0, 1, 0, 12));
        facts.add(Ui.fact("info", "Symptoms", wrap(c.getSymptoms())));
        facts.add(Ui.fact("clipboard", "Diagnosis", c.getDiagnosis().isBlank() ? "Not recorded yet" : wrap(c.getDiagnosis())));
        facts.add(Ui.fact("edit", "Notes", c.getClinicalNotes().isBlank() ? "—" : wrap(c.getClinicalNotes())));
        card.body(top(facts));
        return card;
    }

    private static String wrap(String text) {
        return Ui.wrap(text, 300);
    }

    /** Keeps a card's content at its natural height at the top, instead of stretching it. */
    private static JComponent top(JComponent content) {
        JPanel holder = Ui.transparent(new BorderLayout());
        holder.add(content, BorderLayout.NORTH);
        return holder;
    }

    private JComponent prescriptionsCard(Consultation c) {
        Card card = new Card("Prescriptions", "Sent to the pharmacy for dispensing");
        List<Prescription> rx;
        try {
            rx = ctx.prescriptions().getForConsultation(c.getId());
        } catch (IOException e) {
            card.body(new EmptyState("alert", "Couldn't read prescriptions", e.getMessage(), 48));
            return card;
        }
        if (rx.isEmpty()) {
            card.body(new EmptyState("pill", "No prescriptions", c.getStatus() == ConsultationStatus.IN_PROGRESS && canConsult
                    ? "Use Prescribe to send medication to the pharmacy." : "Nothing was prescribed in this visit.", 48));
            return card;
        }
        JPanel stack = new JPanel();
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.setOpaque(false);
        for (Prescription p : rx) {
            JPanel head = Ui.transparent(new BorderLayout());
            head.add(Ui.label(p.getId(), Typography.SMALL_BOLD, Palette.INK), BorderLayout.WEST);
            head.add(new Chip(Formats.prescriptionLabel(p.getStatus()), Formats.prescriptionKind(p.getStatus())), BorderLayout.EAST);
            head.setAlignmentX(Component.LEFT_ALIGNMENT);
            stack.add(head);
            stack.add(Ui.gap(0, 6));
            for (PrescriptionItem item : p.getItems()) {
                RoundedPanel row = new RoundedPanel(new BorderLayout(), Palette.CANVAS, 12).padding(8, 12, 8, 12);
                row.add(Ui.vstack(0, Ui.label(item.getMedicationName() + "  ×" + item.getQuantity(), Typography.SMALL_BOLD, Palette.INK),
                        Ui.label(item.getDosage() + " · " + item.getFrequency() + " · " + item.getDurationDays() + " days"
                                + (item.getInstructions().isBlank() ? "" : " · " + item.getInstructions()),
                                Typography.SMALL, Palette.MUTED)), BorderLayout.CENTER);
                row.setAlignmentX(Component.LEFT_ALIGNMENT);
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
                stack.add(row);
                stack.add(Ui.gap(0, 6));
            }
            stack.add(Ui.gap(0, 6));
        }
        card.body(top(stack));
        return card;
    }

    private JComponent historyCard(Consultation c) {
        Card card = new Card("Earlier visits", "This patient's other consultations");
        List<Consultation> history;
        try {
            history = ctx.consultations().getPatientHistory(c.getPatientId()).stream()
                    .filter(h -> !h.getId().equals(c.getId()))
                    .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                    .toList();
        } catch (IOException e) {
            history = List.of();
        }
        if (history.isEmpty()) {
            card.body(top(Ui.label("This is the patient's first recorded visit.", Typography.SMALL, Palette.MUTED)));
            return card;
        }
        JPanel rows = Ui.transparent(new GridLayout(0, 1, 0, 6));
        for (Consultation h : history) {
            RoundedPanel row = new RoundedPanel(new BorderLayout(8, 0), Palette.CANVAS, 12).padding(8, 12, 8, 8);
            row.add(Ui.vstack(0, Ui.label(h.getDiagnosis().isBlank() ? "Diagnosis pending" : h.getDiagnosis(),
                            Typography.SMALL_BOLD, Palette.INK),
                    Ui.label(Formats.date(h.getCreatedAt().toLocalDate()) + " · " + ctx.doctorName(h.getDoctorId()),
                            Typography.SMALL, Palette.MUTED)), BorderLayout.CENTER);
            AppButton open = new AppButton("Open", AppButton.Variant.GHOST).compact();
            open.addActionListener(e -> {
                focus(h.getId());
                reloadList();
            });
            row.add(open, BorderLayout.EAST);
            rows.add(row);
        }
        card.body(top(rows));
        return card;
    }

    // -------------------------------------------------------------- actions

    private void prescribe(Consultation c) {
        if (ctx.medications().findAll().isEmpty()) {
            toast().info("No medications", "Add medications to the formulary on the Pharmacy screen first.");
            return;
        }
        PrescriptionDialog dialog = new PrescriptionDialog(owner(), ctx, c);
        if (dialog.showDialog()) {
            Prescription p = dialog.result();
            ctx.activity().post("Prescription sent to pharmacy", p.getId() + " · " + ctx.patientName(c.getPatientId()),
                    ActivityFeed.Kind.INFO);
            toast().success("Prescription saved", p.getItems().size() + " medication"
                    + (p.getItems().size() == 1 ? "" : "s") + " sent to the pharmacy.");
            focus(c.getId());
            reloadList();
        }
    }

    private void complete(Consultation c) {
        CompleteConsultationDialog dialog = new CompleteConsultationDialog(owner(), ctx, c);
        if (dialog.showDialog()) {
            String who = ctx.patientName(c.getPatientId());
            ctx.activity().post("Consultation completed", who + " · " + ctx.doctorName(c.getDoctorId()),
                    ActivityFeed.Kind.SUCCESS);
            Invoice inv = dialog.invoice();
            if (inv != null) {
                ctx.activity().post("Invoice created", inv.getId() + " · " + who, ActivityFeed.Kind.INFO);
                toast().success("Visit completed", "Invoice " + inv.getId() + " for " + Formats.money(inv.getTotal())
                        + " is ready" + (shell.session().role().canAccess(NavItem.BILLING) ? " in Billing." : "."));
            } else {
                toast().success("Visit completed", who + "'s consultation is closed.");
            }
            focus(c.getId());
            reloadList();
        }
    }

    /** Visit card in the left list. */
    private final class Renderer extends JPanel implements ListCellRenderer<Consultation> {
        private final JLabel patient = Ui.label("", Typography.BODY_BOLD, Palette.INK);
        private final JLabel doctor = Ui.label("", Typography.SMALL, Palette.MUTED);
        private final JLabel when = Ui.label("", Typography.SMALL, Palette.MUTED);
        private final Chip chip = new Chip("", Chip.Kind.NEUTRAL);
        private boolean selected;

        Renderer() {
            super(new BorderLayout(8, 4));
            setOpaque(false);
            setBorder(new EmptyBorder(12, 16, 12, 16));
            JPanel top = Ui.transparent(new BorderLayout());
            top.add(patient, BorderLayout.CENTER);
            top.add(chip, BorderLayout.EAST);
            add(top, BorderLayout.NORTH);
            JPanel text = Ui.transparent(new GridLayout(2, 1, 0, 2));
            text.add(doctor);
            text.add(when);
            add(text, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Consultation> l, Consultation c, int index,
                                                      boolean isSelected, boolean focus) {
            selected = isSelected;
            patient.setText(ctx.patientName(c.getPatientId()));
            doctor.setText(ctx.doctorName(c.getDoctorId()));
            when.setText(Formats.dateTime(c.getCreatedAt()) + "  ·  " + c.getId());
            chip.setChip(Formats.consultationLabel(c.getStatus()), Formats.consultationKind(c.getStatus()));
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D.Float shape = new RoundRectangle2D.Float(1, 3, getWidth() - 3, getHeight() - 7, 16, 16);
            g2.setColor(selected ? Palette.ICE_SOFT : Palette.WHITE);
            g2.fill(shape);
            Color stroke = selected ? Palette.TEAL : Palette.LINE;
            g2.setColor(stroke);
            g2.draw(shape);
            g2.dispose();
        }
    }
}
