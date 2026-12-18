package gui.screens;

import Appointment.model.Appointment;
import Consultation.Model.Consultation;

import gui.ActivityFeed;
import gui.Shell;
import gui.components.AppButton;
import gui.components.Avatar;
import gui.components.Card;
import gui.components.Chip;
import gui.components.EmptyState;
import gui.components.Formats;
import gui.components.Icons;
import gui.components.ListTableModel;
import gui.components.RoundedPanel;
import gui.components.Scroll;
import gui.components.Segmented;
import gui.components.Tables;
import gui.components.TextInput;
import gui.components.Ui;
import gui.dialogs.ConfirmDialog;
import gui.dialogs.PatientDialog;
import gui.theme.Palette;
import gui.theme.Typography;
import model.billing.Invoice;
import people.Patient;

import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import static gui.components.ListTableModel.col;

/** Patient directory: search, register, edit, remove and a profile side panel. */
public class PatientsScreen extends ScreenPanel {

    private enum Criteria {
        NAME("Name"), ID("Patient ID"), PHONE("Phone");

        private final String label;

        Criteria(String label) {
            this.label = label;
        }
    }

    private enum ProfileTab { INVOICES, HISTORY, APPOINTMENTS }

    private final boolean editable;
    private final TextInput search = new TextInput("Search patients…", "search");
    private final Segmented<Criteria> criteria = new Segmented<>(List.of(Criteria.values()), c -> c.label);
    private final JLabel countLabel = Ui.label("", Typography.SMALL, Palette.MUTED);

    private final ListTableModel<Patient> model = new ListTableModel<>(
            col("ID", Patient::getId),
            col("Patient", Patient::getName),
            col("Phone", Patient::getPhoneNumber),
            col("Age", Integer.class, Patient::getAge),
            col("Address", Patient::getAddress),
            col("Emergency contact", p -> p.getEmergencyContactName() + "  ·  " + p.getEmergencyContactNumber()));
    private final JTable table = Tables.create(model);

    private final CardLayout tableCards = new CardLayout();
    private final JPanel tableHolder = new JPanel(tableCards);
    private final EmptyState noResults = new EmptyState("search", "No patients found", "");

    private final JPanel profile = Ui.transparent(new BorderLayout());
    private ProfileTab profileTab = ProfileTab.INVOICES;

    public PatientsScreen(Shell shell) {
        super(shell);
        editable = shell.session().role().canEditPatients();

        // Toolbar ---------------------------------------------------------
        RoundedPanel toolbar = new RoundedPanel(new BorderLayout(12, 0), Palette.WHITE, 18)
                .withShadow().withStroke(Palette.alpha(Palette.LINE, 200)).padding(10, 12, 10, 12);
        search.setPreferredSize(new Dimension(300, 38));
        toolbar.add(Ui.hstack(12, search, criteria, countLabel), BorderLayout.WEST);
        if (editable) {
            AppButton register = new AppButton("Register patient", "plus", AppButton.Variant.PRIMARY);
            register.addActionListener(e -> openCreate());
            toolbar.add(register, BorderLayout.EAST);
        }

        // Table -------------------------------------------------------------
        Tables.widths(table, 80, 190, 120, 50, 200, 230);
        Tables.avatarColumn(table, 1);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showProfile(Tables.selected(table, model));
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Patient p = Tables.selected(table, model);
                if (e.getClickCount() == 2 && p != null && editable) {
                    openEdit(p);
                }
            }
        });
        tableHolder.setOpaque(false);
        tableHolder.add(Scroll.of(table, Palette.WHITE), "table");
        tableHolder.add(noResults, "empty");
        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(), Palette.WHITE, 20)
                .withShadow().withStroke(Palette.alpha(Palette.LINE, 200)).padding(8, 6, 10, 6);
        tableCard.add(tableHolder);

        profile.setPreferredSize(new Dimension(340, 10));

        JPanel center = Ui.transparent(new BorderLayout(16, 0));
        center.add(tableCard, BorderLayout.CENTER);
        center.add(profile, BorderLayout.EAST);

        add(toolbar, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        search.onChange(this::applyFilter);
        criteria.onChange(c -> applyFilter());
    }

    @Override
    public String title() {
        return "Patients";
    }

    @Override
    public String subtitle() {
        return editable ? "Directory, registration and patient files" : "Patient files (read only)";
    }

    @Override
    public void refresh() {
        applyFilter();
        showProfile(Tables.selected(table, model));
    }

    private void applyFilter() {
        String q = search.getText().trim();
        List<Patient> rows = new ArrayList<>();
        if (q.isEmpty()) {
            rows = ctx.patients().getAllPatients();
        } else {
            switch (criteria.getSelected()) {
                case NAME -> rows = ctx.patients().searchPatientByName(q);
                case ID -> addIfFound(rows, ctx.patients().searchPatientById(q));
                case PHONE -> addIfFound(rows, ctx.patients().searchPatientByPhone(q));
            }
        }
        Patient previous = Tables.selected(table, model);
        model.setRows(rows);
        if (previous != null) {
            Tables.select(table, model, p -> p == previous);
        }

        int total = ctx.patients().getPatientCount();
        countLabel.setText(rows.size() == total ? total + " patients" : rows.size() + " of " + total + " patients");
        if (rows.isEmpty()) {
            if (total == 0) {
                noResults.setText("No patients yet", editable
                        ? "Register the first patient to start building the directory."
                        : "Patients registered at reception will appear here.");
            } else {
                noResults.setText("No match for \"" + q + "\"", criteria.getSelected() == Criteria.NAME
                        ? "Try another spelling or switch the search criteria."
                        : "ID and phone searches need the exact value, e.g. P0001 or 01012345678.");
            }
            tableCards.show(tableHolder, "empty");
        } else {
            tableCards.show(tableHolder, "table");
        }
        if (Tables.selected(table, model) == null) {
            showProfile(null);
        }
    }

    private static void addIfFound(List<Patient> rows, Patient p) {
        if (p != null) {
            rows.add(p);
        }
    }

    // ------------------------------------------------------------- actions

    private void openCreate() {
        PatientDialog dialog = new PatientDialog(owner(), ctx, null);
        if (dialog.showDialog()) {
            Patient p = dialog.result();
            ctx.activity().post("Patient registered", p.getName() + " · " + p.getId(), ActivityFeed.Kind.SUCCESS);
            toast().success("Patient registered", p.getName() + " was added with ID " + p.getId() + ".");
            search.setText("");
            applyFilter();
            Tables.select(table, model, row -> row == p);
        }
    }

    private void openEdit(Patient p) {
        PatientDialog dialog = new PatientDialog(owner(), ctx, p);
        if (dialog.showDialog()) {
            ctx.activity().post("Patient updated", p.getName() + " · " + p.getId(), ActivityFeed.Kind.INFO);
            toast().success("Changes saved", p.getName() + "'s record is up to date.");
            applyFilter();
            showProfile(p);
        }
    }

    private void remove(Patient p) {
        List<Invoice> unpaid = ctx.billing().getOutstandingInvoices(p.getId());
        if (!unpaid.isEmpty()) {
            double owed = unpaid.stream().mapToDouble(Invoice::getRemaining).sum();
            toast().error("Can't remove patient", p.getName() + " still owes " + Formats.money(owed) + " on "
                    + (unpaid.size() == 1 ? "invoice " + unpaid.get(0).getId() : unpaid.size() + " invoices")
                    + ". Settle it in Billing first.");
            return;
        }
        boolean ok = ConfirmDialog.ask(owner(), "Remove " + p.getName() + "?",
                "This removes " + p.getName() + " (" + p.getId() + ") from the patient directory.",
                "Remove patient", true);
        if (ok) {
            ctx.removePatient(p);
            ctx.activity().post("Patient removed", p.getName() + " · " + p.getId(), ActivityFeed.Kind.INFO);
            toast().info("Patient removed", p.getName() + " is no longer in the directory.");
            applyFilter();
        }
    }

    // ------------------------------------------------------------- profile

    private void showProfile(Patient p) {
        profile.removeAll();
        Card card = new Card(null, null);
        if (p == null) {
            card.body(new EmptyState("user", "No patient selected",
                    "Pick someone from the directory to open their file."));
        } else {
            card.body(profileBody(p));
        }
        profile.add(card);
        profile.revalidate();
        profile.repaint();
    }

    private JComponent profileBody(Patient p) {
        JPanel panel = Ui.transparent(new BorderLayout(0, 14));

        // Identity
        JPanel identity = Ui.transparent(new BorderLayout(14, 0));
        identity.add(new Avatar(p.getName(), 58), BorderLayout.WEST);
        identity.add(Ui.vstack(6,
                Ui.label(p.getName(), Typography.H1, Palette.INK),
                Ui.hstack(6, new Chip(p.getId(), Chip.Kind.INFO), new Chip(p.getAge() + " years", Chip.Kind.NEUTRAL))),
                BorderLayout.CENTER);

        // Contact details
        JPanel facts = Ui.transparent(new GridLayout(0, 1, 0, 10));
        facts.add(fact("phone", "Phone", p.getPhoneNumber()));
        facts.add(fact("home", "Address", p.getAddress()));
        facts.add(fact("calendar", "Date of birth", Formats.date(p.getDateOfBirth())));
        facts.add(fact("heart", "Emergency contact",
                p.getEmergencyContactName() + "  ·  " + p.getEmergencyContactNumber()));

        // Tabs
        Segmented<ProfileTab> tabs = new Segmented<>(List.of(ProfileTab.values()), t -> switch (t) {
            case INVOICES -> "Invoices";
            case HISTORY -> "History";
            case APPOINTMENTS -> "Visits";
        });
        tabs.setSelected(profileTab);
        JPanel tabBody = Ui.transparent(new BorderLayout());
        tabBody.add(tabContent(p, profileTab));
        tabs.onChange(t -> {
            profileTab = t;
            tabBody.removeAll();
            tabBody.add(tabContent(p, t));
            tabBody.revalidate();
            tabBody.repaint();
        });

        JPanel middle = Ui.transparent(new BorderLayout(0, 14));
        middle.add(facts, BorderLayout.NORTH);
        middle.add(Ui.vstack(10, Ui.hstack(0, tabs), tabBody), BorderLayout.CENTER);

        panel.add(identity, BorderLayout.NORTH);
        panel.add(middle, BorderLayout.CENTER);

        if (editable) {
            JPanel buttons = Ui.transparent(new GridLayout(1, 2, 10, 0));
            AppButton edit = new AppButton("Edit", "edit", AppButton.Variant.SECONDARY);
            edit.addActionListener(e -> openEdit(p));
            AppButton delete = new AppButton("Remove", "trash", AppButton.Variant.DANGER);
            delete.addActionListener(e -> remove(p));
            buttons.add(edit);
            buttons.add(delete);
            panel.add(buttons, BorderLayout.SOUTH);
        }
        return panel;
    }

    private JComponent fact(String icon, String label, String value) {
        JPanel row = Ui.transparent(new BorderLayout(10, 0));
        JLabel i = new JLabel(Icons.get(icon, 16, Palette.TEAL));
        i.setVerticalAlignment(JLabel.TOP);
        i.setBorder(new EmptyBorder(2, 0, 0, 0));
        row.add(i, BorderLayout.WEST);
        row.add(Ui.vstack(0, Ui.label(label.toUpperCase(), Typography.TINY, Palette.MUTED),
                Ui.label(value, Typography.BODY, Palette.INK)), BorderLayout.CENTER);
        return row;
    }

    /** Consultations from the patient's medical record: diagnosis, doctor and date. */
    private JComponent historyTab(Patient p) {
        List<Consultation> history;
        try {
            history = ctx.consultations().getPatientHistory(p.getId()).stream()
                    .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt())).toList();
        } catch (java.io.IOException e) {
            return new EmptyState("alert", "Couldn't read the record", e.getMessage(), 48);
        }
        if (history.isEmpty()) {
            return new EmptyState("clipboard", "No medical history", "Consultations will be recorded here.", 48);
        }
        boolean canOpen = shell.session().role().canAccess(gui.NavItem.CONSULTATIONS);
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);
        for (Consultation c : history) {
            RoundedPanel row = new RoundedPanel(new BorderLayout(8, 0), Palette.CANVAS, 12).padding(8, 10, 8, 6);
            row.add(Ui.vstack(0, Ui.label(c.getDiagnosis().isBlank() ? "In progress · " + c.getSymptoms() : c.getDiagnosis(),
                            Typography.SMALL_BOLD, Palette.INK),
                    Ui.label(Formats.date(c.getCreatedAt().toLocalDate()) + " · " + ctx.doctorName(c.getDoctorId()),
                            Typography.SMALL, Palette.MUTED)), BorderLayout.CENTER);
            if (canOpen) {
                AppButton open = new AppButton("Open", AppButton.Variant.GHOST).compact();
                open.addActionListener(e -> shell.openConsultation(c.getId()));
                row.add(open, BorderLayout.EAST);
            }
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
            list.add(row);
            list.add(Ui.gap(0, 6));
        }
        return Scroll.of(list);
    }

    /** The patient's appointments, upcoming first. */
    private JComponent visitsTab(Patient p) {
        String id = gui.integration.IdBridge.toAppointmentPatient(p.getId());
        java.time.LocalDate today = java.time.LocalDate.now();
        List<Appointment> visits = ctx.appointments().getAppointments().stream()
                .filter(a -> a.getPatientId().equals(id))
                .sorted(java.util.Comparator.comparing((Appointment a) -> a.getDate().isBefore(today))
                        .thenComparing(Appointment::getDate)
                        .thenComparing(Appointment::getStartTime))
                .toList();
        if (visits.isEmpty()) {
            return new EmptyState("calendar", "No visits", "Book an appointment on the Appointments screen.", 48);
        }
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);
        for (Appointment a : visits) {
            RoundedPanel row = new RoundedPanel(new BorderLayout(8, 0), Palette.CANVAS, 12).padding(8, 10, 8, 10);
            row.add(Ui.vstack(0, Ui.label(Formats.relativeDay(a.getDate()) + ", " + Formats.time(a.getStartTime()),
                            Typography.SMALL_BOLD, Palette.INK),
                    Ui.label(ctx.doctorName(a.getDoctorId()), Typography.SMALL, Palette.MUTED)), BorderLayout.CENTER);
            row.add(new Chip(Formats.appointmentLabel(a.getStatus()), Formats.appointmentKind(a.getStatus())), BorderLayout.EAST);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
            list.add(row);
            list.add(Ui.gap(0, 6));
        }
        return Scroll.of(list);
    }

    private JComponent tabContent(Patient p, ProfileTab tab) {
        if (tab == ProfileTab.HISTORY) {
            return historyTab(p);
        }
        if (tab == ProfileTab.APPOINTMENTS) {
            return visitsTab(p);
        }
        List<Invoice> invoices = ctx.billing().getAllInvoices().stream()
                .filter(i -> i.getPatientId().equals(p.getId())).toList();
        if (invoices.isEmpty()) {
            return new EmptyState("receipt", "No invoices", "This patient has not been billed yet.", 48);
        }
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);
        for (Invoice inv : invoices) {
            RoundedPanel row = new RoundedPanel(new BorderLayout(8, 0), Palette.CANVAS, 12).padding(8, 10, 8, 10);
            row.add(Ui.vstack(0, Ui.label(inv.getId(), Typography.SMALL_BOLD, Palette.INK),
                    Ui.label(Formats.money(inv.getTotal()), Typography.SMALL, Palette.MUTED)), BorderLayout.CENTER);
            row.add(new Chip(Formats.invoiceLabel(inv.getStatus()), Formats.invoiceKind(inv.getStatus())), BorderLayout.EAST);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
            list.add(row);
            list.add(Ui.gap(0, 6));
        }
        return Scroll.of(list);
    }
}
