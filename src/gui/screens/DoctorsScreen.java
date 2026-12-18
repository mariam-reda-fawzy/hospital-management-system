package gui.screens;

import gui.ActivityFeed;
import gui.Shell;
import gui.components.AppButton;
import gui.components.Avatar;
import gui.components.Card;
import gui.components.Chip;
import gui.components.EmptyState;
import gui.components.Formats;
import gui.components.ListTableModel;
import gui.components.RoundedPanel;
import gui.components.Scroll;
import gui.components.Segmented;
import gui.components.Tables;
import gui.components.TextInput;
import gui.components.Ui;
import gui.dialogs.ConfirmDialog;
import gui.dialogs.DepartmentDialog;
import gui.dialogs.DoctorDialog;
import gui.theme.Palette;
import gui.theme.Typography;
import people.Department;
import people.Doctor;

import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static gui.components.ListTableModel.col;

/** Doctor directory with department management and weekly schedules. */
public class DoctorsScreen extends ScreenPanel {

    private enum StatusFilter {
        ALL("All"), ACTIVE("Active"), INACTIVE("Inactive");

        private final String label;

        StatusFilter(String label) {
            this.label = label;
        }
    }

    /** One row of the department list; a null department means "all departments". */
    private record DeptEntry(Department department, int doctors) {
        String label() {
            return department == null ? "All departments" : department.getName();
        }
    }

    private final DefaultListModel<DeptEntry> deptModel = new DefaultListModel<>();
    private final JList<DeptEntry> deptList = new JList<>(deptModel);

    private final TextInput search = new TextInput("Search doctors by name…", "search");
    private final Segmented<StatusFilter> status = new Segmented<>(List.of(StatusFilter.values()), s -> s.label);

    private final ListTableModel<Doctor> model = new ListTableModel<>(
            col("ID", Doctor::getId),
            col("Doctor", d -> "Dr. " + d.getName()),
            col("Department", d -> d.getDepartment().getName()),
            col("Specialty", Doctor::getSpecialty),
            col("Working days", d -> Formats.days(d.getWorkingDays())),
            col("Hours", d -> Formats.time(d.getStartTime()) + " – " + Formats.time(d.getEndTime())),
            col("Fee", Double.class, Doctor::getConsultationFee),
            col("Status", Boolean.class, Doctor::isActive));
    private final JTable table = Tables.create(model);
    private final CardLayout tableCards = new CardLayout();
    private final JPanel tableHolder = new JPanel(tableCards);
    private final EmptyState noDoctors = new EmptyState("stethoscope", "No doctors here", "");

    private final JPanel detail = Ui.transparent(new BorderLayout());
    private final WeekStrip weekStrip = new WeekStrip();
    private boolean updatingDepartments;

    public DoctorsScreen(Shell shell) {
        super(shell);

        // Departments column ----------------------------------------------
        deptList.setCellRenderer(new DeptRenderer());
        deptList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        deptList.setOpaque(false);
        deptList.setFixedCellHeight(46);
        deptList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !updatingDepartments) {
                applyFilter();
            }
        });
        AppButton addDept = new AppButton("New", "plus", AppButton.Variant.SECONDARY).compact();
        addDept.addActionListener(e -> createDepartment());
        AppButton renameDept = new AppButton("", "edit", AppButton.Variant.GHOST).iconOnly("Rename department");
        renameDept.addActionListener(e -> renameDepartment());
        AppButton removeDept = new AppButton("", "trash", AppButton.Variant.DANGER).iconOnly("Remove department");
        removeDept.addActionListener(e -> removeDepartment());
        JPanel deptIcons = Ui.transparent(new GridLayout(1, 2, 6, 0));
        deptIcons.add(renameDept);
        deptIcons.add(removeDept);
        JPanel deptActions = Ui.transparent(new BorderLayout(8, 0));
        deptActions.add(addDept, BorderLayout.CENTER);
        deptActions.add(deptIcons, BorderLayout.EAST);

        Card deptCard = new Card("Departments", "Filter doctors by department");
        JPanel deptBody = Ui.transparent(new BorderLayout(0, 12));
        deptBody.add(Scroll.of(deptList), BorderLayout.CENTER);
        deptBody.add(deptActions, BorderLayout.SOUTH);
        deptCard.body(deptBody);
        deptCard.setPreferredSize(new Dimension(260, 10));

        // Toolbar -----------------------------------------------------------
        RoundedPanel toolbar = new RoundedPanel(new BorderLayout(12, 0), Palette.WHITE, 18)
                .withShadow().withStroke(Palette.alpha(Palette.LINE, 200)).padding(10, 12, 10, 12);
        search.setPreferredSize(new Dimension(260, 38));
        toolbar.add(Ui.hstack(12, search, status), BorderLayout.WEST);
        AppButton addDoctor = new AppButton("Add doctor", "plus", AppButton.Variant.PRIMARY);
        addDoctor.addActionListener(e -> openCreate());
        toolbar.add(addDoctor, BorderLayout.EAST);
        search.onChange(this::applyFilter);
        status.onChange(s -> applyFilter());

        // Table -------------------------------------------------------------
        Tables.widths(table, 72, 175, 120, 150, 180, 110, 96, 96);
        Tables.minWidths(table, 84, 165, 0, 0, 0, 108, 92, 92);
        Tables.avatarColumn(table, 1);
        Tables.moneyColumn(table, 6);
        Tables.chipColumn(table, 7, v -> (Boolean) v ? "Active" : "Inactive",
                v -> (Boolean) v ? Chip.Kind.SUCCESS : Chip.Kind.NEUTRAL);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showDetail(Tables.selected(table, model));
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Doctor d = Tables.selected(table, model);
                if (e.getClickCount() == 2 && d != null) {
                    openEdit(d);
                }
            }
        });
        tableHolder.setOpaque(false);
        tableHolder.add(Scroll.of(table, Palette.WHITE), "table");
        tableHolder.add(noDoctors, "empty");
        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(), Palette.WHITE, 20)
                .withShadow().withStroke(Palette.alpha(Palette.LINE, 200)).padding(8, 6, 10, 6);
        tableCard.add(tableHolder);

        JPanel main = Ui.transparent(new BorderLayout(0, 16));
        main.add(toolbar, BorderLayout.NORTH);
        main.add(tableCard, BorderLayout.CENTER);
        main.add(detail, BorderLayout.SOUTH);

        add(deptCard, BorderLayout.WEST);
        add(main, BorderLayout.CENTER);
        ((BorderLayout) getLayout()).setHgap(16);
    }

    @Override
    public String title() {
        return "Doctors & Departments";
    }

    @Override
    public String subtitle() {
        return "Staff directory, departments and working schedules";
    }

    @Override
    public void refresh() {
        reloadDepartments();
        applyFilter();
    }

    private Department selectedDepartment() {
        DeptEntry entry = deptList.getSelectedValue();
        return entry == null ? null : entry.department();
    }

    private void reloadDepartments() {
        Department previous = selectedDepartment();
        updatingDepartments = true;
        deptModel.clear();
        deptModel.addElement(new DeptEntry(null, ctx.doctors().getDoctorCount()));
        int select = 0;
        for (Department d : ctx.departments().getAllDepartments()) {
            deptModel.addElement(new DeptEntry(d, ctx.doctors().searchDoctorsByDepartment(d.getName()).size()));
            if (d == previous) {
                select = deptModel.size() - 1;
            }
        }
        deptList.setSelectedIndex(select);
        updatingDepartments = false;
    }

    private void applyFilter() {
        Department dept = selectedDepartment();
        List<Doctor> rows = dept == null
                ? ctx.doctors().getAllDoctors()
                : ctx.doctors().searchDoctorsByDepartment(dept.getName());
        String q = search.getText().trim();
        if (!q.isEmpty()) {
            Set<Doctor> matches = new HashSet<>(ctx.doctors().searchDoctorByName(q));
            rows = rows.stream().filter(matches::contains).toList();
        }
        StatusFilter s = status.getSelected();
        if (s != StatusFilter.ALL) {
            rows = rows.stream().filter(d -> d.isActive() == (s == StatusFilter.ACTIVE)).toList();
        }
        Doctor previous = Tables.selected(table, model);
        model.setRows(rows);
        if (previous != null) {
            Tables.select(table, model, d -> d == previous);
        }
        if (rows.isEmpty()) {
            noDoctors.setText(ctx.doctors().getDoctorCount() == 0 ? "No doctors yet" : "No doctors match",
                    ctx.doctors().getDoctorCount() == 0
                            ? "Add a department, then add the first doctor."
                            : "Try another department, name or status filter.");
            tableCards.show(tableHolder, "empty");
        } else {
            tableCards.show(tableHolder, "table");
        }
        showDetail(Tables.selected(table, model));
    }

    private void showDetail(Doctor d) {
        detail.removeAll();
        RoundedPanel card = new RoundedPanel(new BorderLayout(20, 0), Palette.WHITE, 20)
                .withShadow().withStroke(Palette.alpha(Palette.LINE, 200)).padding(16, 20, 16, 20);
        if (d == null) {
            JLabel hint = Ui.label("Select a doctor to see their weekly rhythm, fee and status.",
                    Typography.BODY, Palette.MUTED);
            card.add(Ui.hstack(12, new gui.components.IconBadge("calendar", 36, Palette.ICE_SOFT, Palette.TEAL, false),
                    hint), BorderLayout.WEST);
        } else {
            weekStrip.setDoctor(d);
            JPanel who = Ui.transparent(new BorderLayout(12, 0));
            who.add(new Avatar(d.getName(), 50), BorderLayout.WEST);
            who.add(Ui.vstack(4,
                    Ui.label("Dr. " + d.getName(), Typography.H2, Palette.INK),
                    Ui.label(d.getDepartment().getName() + "  ·  " + d.getSpecialty(), Typography.SMALL, Palette.MUTED),
                    Ui.hstack(6,
                            new Chip(d.getId(), Chip.Kind.INFO),
                            new Chip(d.isActive() ? "Active" : "Inactive", d.isActive() ? Chip.Kind.SUCCESS : Chip.Kind.NEUTRAL),
                            new Chip(d.getAppointmentDuration() + "-min slots", Chip.Kind.NEUTRAL),
                            new Chip(Formats.moneyShort(d.getConsultationFee()), Chip.Kind.NEUTRAL))),
                    BorderLayout.CENTER);

            JPanel actions = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            AppButton edit = new AppButton("Edit", "edit", AppButton.Variant.SECONDARY);
            edit.addActionListener(e -> openEdit(d));
            AppButton toggle = d.isActive()
                    ? new AppButton("Deactivate", "x", AppButton.Variant.DANGER)
                    : new AppButton("Activate", "check", AppButton.Variant.PRIMARY);
            toggle.addActionListener(e -> toggleActive(d));
            actions.add(edit);
            actions.add(toggle);

            JPanel right = Ui.transparent(new BorderLayout(0, 10));
            right.add(actions, BorderLayout.NORTH);
            right.add(weekStrip, BorderLayout.CENTER);

            card.add(who, BorderLayout.CENTER);
            card.add(right, BorderLayout.EAST);
        }
        detail.add(card);
        detail.revalidate();
        detail.repaint();
    }

    // ---------------------------------------------------------------- doctors

    private void openCreate() {
        if (ctx.departments().getDepartmentCount() == 0) {
            toast().info("Create a department first", "Doctors must belong to a department.");
            createDepartment();
            if (ctx.departments().getDepartmentCount() == 0) {
                return;
            }
        }
        DoctorDialog dialog = new DoctorDialog(owner(), ctx, null);
        if (dialog.showDialog()) {
            Doctor d = dialog.result();
            ctx.activity().post("Doctor added", "Dr. " + d.getName() + " · " + d.getDepartment().getName(),
                    ActivityFeed.Kind.SUCCESS);
            toast().success("Doctor added", "Dr. " + d.getName() + " joined " + d.getDepartment().getName() + ".");
            refresh();
            Tables.select(table, model, row -> row == d);
        }
    }

    private void openEdit(Doctor d) {
        DoctorDialog dialog = new DoctorDialog(owner(), ctx, d);
        if (dialog.showDialog()) {
            ctx.activity().post("Doctor updated", "Dr. " + d.getName(), ActivityFeed.Kind.INFO);
            toast().success("Changes saved", "Dr. " + d.getName() + "'s profile is up to date.");
            refresh();
        }
    }

    private void toggleActive(Doctor d) {
        if (d.isActive()) {
            boolean ok = ConfirmDialog.ask(owner(), "Deactivate Dr. " + d.getName() + "?",
                    "Inactive doctors stay in the directory but can't take new appointments. "
                            + "You can reactivate them at any time.", "Deactivate", false);
            if (!ok) {
                return;
            }
            ctx.doctors().deactivateDoctor(d.getId());
            ctx.activity().post("Doctor deactivated", "Dr. " + d.getName(), ActivityFeed.Kind.INFO);
            toast().info("Doctor deactivated", "Dr. " + d.getName() + " is now inactive.");
        } else {
            ctx.doctors().activateDoctor(d.getId());
            ctx.activity().post("Doctor activated", "Dr. " + d.getName(), ActivityFeed.Kind.SUCCESS);
            toast().success("Doctor activated", "Dr. " + d.getName() + " is back on the roster.");
        }
        applyFilter();
        Tables.select(table, model, row -> row == d);
    }

    // ------------------------------------------------------------ departments

    private void createDepartment() {
        DepartmentDialog dialog = new DepartmentDialog(owner(), ctx, null);
        if (dialog.showDialog()) {
            ctx.activity().post("Department created", dialog.result().getName(), ActivityFeed.Kind.SUCCESS);
            toast().success("Department created", dialog.result().getName() + " is ready for doctors.");
            refresh();
        }
    }

    private void renameDepartment() {
        Department d = selectedDepartment();
        if (d == null) {
            toast().info("Pick a department", "Select a department in the list to rename it.");
            return;
        }
        DepartmentDialog dialog = new DepartmentDialog(owner(), ctx, d);
        if (dialog.showDialog()) {
            toast().success("Department renamed", "It's now called " + d.getName() + ".");
            refresh();
        }
    }

    private void removeDepartment() {
        Department d = selectedDepartment();
        if (d == null) {
            toast().info("Pick a department", "Select a department in the list to remove it.");
            return;
        }
        int assigned = ctx.doctors().searchDoctorsByDepartment(d.getName()).size();
        if (assigned > 0) {
            toast().error("Department in use", d.getName() + " still has " + assigned
                    + " doctor" + (assigned == 1 ? "" : "s") + ". Move them to another department first.");
            return;
        }
        if (ConfirmDialog.ask(owner(), "Remove " + d.getName() + "?",
                "The department will be removed from the hospital structure.", "Remove department", true)) {
            ctx.departments().removeDepartment(d.getId());
            ctx.activity().post("Department removed", d.getName(), ActivityFeed.Kind.INFO);
            toast().info("Department removed", d.getName() + " was removed.");
            deptList.clearSelection();
            refresh();
        }
    }

    /** Rounded list row with the department name and a doctor count bubble. */
    private static final class DeptRenderer extends JPanel implements ListCellRenderer<DeptEntry> {
        private final JLabel name = Ui.label("", Typography.BODY_BOLD, Palette.INK);
        private final JLabel count = Ui.label("", Typography.SMALL_BOLD, Palette.TEAL_DEEP);
        private boolean selected;
        private int pillWidth = 26;

        DeptRenderer() {
            super(new BorderLayout(8, 0));
            setOpaque(false);
            setBorder(new EmptyBorder(0, 14, 0, 14));
            add(name, BorderLayout.CENTER);
            add(count, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends DeptEntry> list, DeptEntry value,
                                                      int index, boolean isSelected, boolean focus) {
            selected = isSelected;
            name.setText(value.label());
            name.setForeground(isSelected ? Palette.TEAL_DEEP : Palette.INK);
            String text = String.valueOf(value.doctors());
            count.setText(text);
            pillWidth = Math.max(26, count.getFontMetrics(count.getFont()).stringWidth(text) + 16);
            count.setHorizontalAlignment(JLabel.CENTER);
            count.setPreferredSize(new Dimension(pillWidth - 14, 20));
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (selected) {
                g2.setColor(Palette.ICE_SOFT);
                g2.fill(new RoundRectangle2D.Float(0, 3, getWidth(), getHeight() - 6, 14, 14));
                g2.setColor(Palette.TEAL);
                g2.fill(new RoundRectangle2D.Float(0, 12, 4, getHeight() - 24, 4, 4));
            }
            g2.setColor(selected ? Palette.WHITE : Palette.ICE_SOFT);
            g2.fill(new RoundRectangle2D.Float(getWidth() - pillWidth - 7, getHeight() / 2f - 11,
                    pillWidth, 22, 22, 22));
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
