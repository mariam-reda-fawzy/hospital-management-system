package gui.screens;

import gui.ActivityFeed;
import gui.Shell;
import gui.components.AppButton;
import gui.components.Card;
import gui.components.EmptyState;
import gui.components.Formats;
import gui.components.Inputs;
import gui.components.ListTableModel;
import gui.components.MeterBar;
import gui.components.RoundedPanel;
import gui.components.Scroll;
import gui.components.Segmented;
import gui.components.StatCard;
import gui.components.Tables;
import gui.components.TextInput;
import gui.components.Ui;
import gui.dialogs.MedicationDialog;
import gui.dialogs.StockDialog;
import gui.theme.Palette;
import gui.theme.Typography;
import Consultation.Model.Prescription;
import Consultation.Model.PrescriptionItem;
import Consultation.Model.PrescriptionStatus;
import model.exceptions.MedicationNotFoundException;
import model.pharmacy.Medication;
import model.pharmacy.StockStatus;

import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;

import static gui.components.ListTableModel.col;

/** Medication inventory: stock levels, receiving, dispensing and restock alerts. */
public class PharmacyScreen extends ScreenPanel {

    /** Quantity + reorder level, sortable by quantity. */
    record StockLevel(int quantity, int reorderLevel) implements Comparable<StockLevel> {
        @Override
        public int compareTo(StockLevel other) {
            return Integer.compare(quantity, other.quantity);
        }
    }

    private enum StatusFilter {
        ALL("All"), IN_STOCK("In stock"), LOW("Low"), OUT("Out");

        private final String label;

        StatusFilter(String label) {
            this.label = label;
        }
    }

    private static final String ALL_CATEGORIES = "All categories";

    private final StatCard totalCard = new StatCard("Medications", "pill", Palette.TEAL);
    private final StatCard unitsCard = new StatCard("Units on hand", "box", Palette.TEAL_DEEP);
    private final StatCard lowCard = new StatCard("Low stock", "alert", Palette.CORAL);
    private final StatCard valueCard = new StatCard("Inventory value", "cash", Palette.CORAL_DARK);

    private final TextInput search = new TextInput("Search name or category…", "search");
    private final JComboBox<String> category = Inputs.combo(List.of(ALL_CATEGORIES), s -> s);
    private final Segmented<StatusFilter> status = new Segmented<>(List.of(StatusFilter.values()), s -> s.label);

    private final ListTableModel<Medication> model = new ListTableModel<>(
            col("ID", Medication::getId),
            col("Medication", Medication::getMedicineName),
            col("Category", Medication::getCategory),
            col("Stock level", StockLevel.class,
                    m -> new StockLevel(ctx.inventory().getQuantity(m.getId()), m.getReorderLevel())),
            col("Reorder at", Integer.class, Medication::getReorderLevel),
            col("Unit price", Double.class, Medication::getUnitPrice),
            col("Status", StockStatus.class, this::statusOf));
    private final JTable table = Tables.create(model);
    private final CardLayout tableCards = new CardLayout();
    private final JPanel tableHolder = new JPanel(tableCards);
    private final EmptyState noMeds = new EmptyState("pill", "No medications", "");

    private final JPanel alerts = new JPanel();
    private final JPanel rxList = new gui.components.ScrollablePanel(null);
    private boolean loading;

    public PharmacyScreen(Shell shell) {
        super(shell);

        JPanel stats = Ui.transparent(new GridLayout(1, 4, 14, 0));
        stats.add(totalCard);
        stats.add(unitsCard);
        stats.add(lowCard);
        stats.add(valueCard);

        // Toolbar ---------------------------------------------------------
        RoundedPanel toolbar = new RoundedPanel(new BorderLayout(12, 0), Palette.WHITE, 18)
                .withShadow().withStroke(Palette.alpha(Palette.LINE, 200)).padding(10, 12, 10, 12);
        search.setPreferredSize(new Dimension(240, 38));
        category.setPreferredSize(new Dimension(170, 38));
        toolbar.add(Ui.hstack(10, search, category), BorderLayout.WEST);
        AppButton newMed = new AppButton("New", "plus", AppButton.Variant.PRIMARY);
        newMed.addActionListener(e -> openCreate());
        AppButton receive = new AppButton("Receive", "truck", AppButton.Variant.SECONDARY);
        receive.addActionListener(e -> withSelection(m -> openStock(m, StockDialog.Mode.RECEIVE)));
        AppButton dispense = new AppButton("Dispense", "pill", AppButton.Variant.ACCENT);
        dispense.addActionListener(e -> withSelection(m -> openStock(m, StockDialog.Mode.DISPENSE)));
        JPanel actions = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.add(receive);
        actions.add(dispense);
        actions.add(newMed);
        toolbar.add(actions, BorderLayout.EAST);

        search.onChange(this::applyFilter);
        category.addActionListener(e -> {
            if (!loading) {
                applyFilter();
            }
        });
        status.onChange(s -> applyFilter());

        // Table -------------------------------------------------------------
        Tables.widths(table, 90, 190, 120, 190, 90, 100, 120);
        Tables.minWidths(table, 84, 150, 0, 0, 0, 92, 112);
        table.getColumnModel().getColumn(3).setCellRenderer(new StockRenderer());
        Tables.moneyColumn(table, 5);
        Tables.chipColumn(table, 6, v -> Formats.stockLabel((StockStatus) v), v -> Formats.stockKind((StockStatus) v));
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Medication m = Tables.selected(table, model);
                if (e.getClickCount() == 2 && m != null) {
                    openEdit(m);
                }
            }
        });
        tableHolder.setOpaque(false);
        tableHolder.add(Scroll.of(table, Palette.WHITE), "table");
        tableHolder.add(noMeds, "empty");
        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(), Palette.WHITE, 20)
                .withShadow().withStroke(Palette.alpha(Palette.LINE, 200)).padding(8, 6, 10, 6);
        JPanel tableHeader = Ui.transparent(new BorderLayout(12, 0));
        tableHeader.setBorder(new javax.swing.border.EmptyBorder(6, 14, 4, 10));
        tableHeader.add(Ui.label("Inventory", Typography.H3, Palette.INK), BorderLayout.WEST);
        tableHeader.add(status, BorderLayout.EAST);
        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(tableHolder, BorderLayout.CENTER);

        // Side column -------------------------------------------------------
        alerts.setLayout(new BoxLayout(alerts, BoxLayout.Y_AXIS));
        alerts.setOpaque(false);
        Card alertCard = new Card("Restock alerts", "Below or at reorder level").body(Scroll.of(alerts));
        rxList.setLayout(new BoxLayout(rxList, BoxLayout.Y_AXIS));
        rxList.setOpaque(false);
        Card rxCard = new Card("Prescriptions", "Waiting to be dispensed").body(Scroll.of(rxList));
        JPanel side = Ui.transparent(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 1;
        c.weighty = 0.45;
        c.insets = new Insets(0, 0, 14, 0);
        side.add(alertCard, c);
        c.weighty = 0.55;
        c.insets = new Insets(0, 0, 0, 0);
        side.add(rxCard, c);
        side.setPreferredSize(new Dimension(300, 10));

        JPanel main = Ui.transparent(new BorderLayout(0, 14));
        main.add(toolbar, BorderLayout.NORTH);
        main.add(tableCard, BorderLayout.CENTER);

        JPanel body = Ui.transparent(new BorderLayout(16, 0));
        body.add(main, BorderLayout.CENTER);
        body.add(side, BorderLayout.EAST);

        add(stats, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    @Override
    public String title() {
        return "Pharmacy";
    }

    @Override
    public String subtitle() {
        return "Inventory, stock movements and restock alerts";
    }

    @Override
    public void refresh() {
        String selected = (String) category.getSelectedItem();
        loading = true;
        category.removeAllItems();
        category.addItem(ALL_CATEGORIES);
        TreeSet<String> categories = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        ctx.medications().findAll().forEach(m -> categories.add(m.getCategory()));
        categories.forEach(category::addItem);
        category.setSelectedItem(selected != null && categories.contains(selected) ? selected : ALL_CATEGORIES);
        loading = false;
        applyFilter();
        refreshStats();
        refreshAlerts();
        refreshPrescriptions();
    }

    /** Pending prescriptions from consultations, dispensed through the consultation module's fulfillment service. */
    private void refreshPrescriptions() {
        rxList.removeAll();
        List<Prescription> pending = ctx.allPrescriptions().stream()
                .filter(p -> p.getStatus() == PrescriptionStatus.PENDING).toList();
        if (pending.isEmpty()) {
            EmptyState none = new EmptyState("check", "Nothing to dispense",
                    "Prescriptions written in consultations appear here.", 52);
            none.setAlignmentX(Component.LEFT_ALIGNMENT);
            rxList.add(none);
        }
        boolean canDispense = shell.session().role().canDispense();
        for (Prescription p : pending) {
            RoundedPanel row = new RoundedPanel(new BorderLayout(8, 6), Palette.CANVAS, 14).padding(10, 12, 10, 10);
            StringBuilder meds = new StringBuilder();
            for (PrescriptionItem item : p.getItems()) {
                int have = ctx.inventory().getQuantity(item.getMedicationId());
                meds.append(meds.length() == 0 ? "" : ", ").append(item.getMedicationName()).append(" ×").append(item.getQuantity())
                        .append(have < item.getQuantity() ? " (" + have + " in stock)" : "");
            }
            row.add(Ui.vstack(2, Ui.label(ctx.patientName(p.getPatientId()), Typography.BODY_BOLD, Palette.INK),
                    Ui.label(ctx.doctorName(p.getDoctorId()) + "  ·  " + p.getId(), Typography.SMALL, Palette.MUTED),
                    Ui.label(Ui.wrap(meds.toString(), 200), Typography.SMALL, Palette.INK)), BorderLayout.CENTER);
            if (canDispense) {
                AppButton dispense = new AppButton("Dispense", "pill", AppButton.Variant.PRIMARY).compact();
                dispense.addActionListener(e -> dispense(p));
                JPanel holder = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
                holder.add(dispense);
                row.add(holder, BorderLayout.SOUTH);
            }
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
            rxList.add(row);
            rxList.add(Ui.gap(0, 8));
        }
        rxList.revalidate();
        rxList.repaint();
    }

    private void dispense(Prescription p) {
        String who = ctx.patientName(p.getPatientId());
        try {
            PrescriptionStatus result = ctx.fulfillment().fulfill(p);
            switch (result) {
                case FULFILLED -> toast().success("Dispensed", "Everything on " + p.getId() + " was handed to " + who + ".");
                case PARTIALLY_FULFILLED -> toast().show("Partly dispensed",
                        "Not enough stock for every line on " + p.getId() + ". The rest needs restocking.",
                        gui.components.Toaster.Tone.WARNING);
                default -> toast().error("Not dispensed", "None of the medication on " + p.getId() + " is in stock.");
            }
            ctx.activity().post("Prescription " + Formats.prescriptionLabel(result).toLowerCase(Locale.ROOT),
                    p.getId() + " · " + who, result == PrescriptionStatus.FULFILLED
                            ? ActivityFeed.Kind.SUCCESS : ActivityFeed.Kind.WARNING);
        } catch (java.io.IOException | MedicationNotFoundException | model.exceptions.InsufficientStockException
                 | RuntimeException ex) {
            toast().error("Couldn't dispense", ex.getMessage());
        }
        refresh();
    }

    StockStatus statusOf(Medication m) {
        try {
            return ctx.pharmacy().getStockStatus(m.getId());
        } catch (MedicationNotFoundException e) {
            return StockStatus.OUT_OF_STOCK;
        }
    }

    private void applyFilter() {
        String q = search.getText().trim().toLowerCase(Locale.ROOT);
        String cat = (String) category.getSelectedItem();
        StatusFilter s = status.getSelected();
        List<Medication> rows = new ArrayList<>();
        for (Medication m : ctx.medications().findAll()) {
            boolean text = q.isEmpty() || m.getMedicineName().toLowerCase(Locale.ROOT).contains(q)
                    || m.getCategory().toLowerCase(Locale.ROOT).contains(q);
            boolean inCategory = cat == null || ALL_CATEGORIES.equals(cat) || m.getCategory().equalsIgnoreCase(cat);
            StockStatus st = statusOf(m);
            boolean inStatus = switch (s) {
                case ALL -> true;
                case IN_STOCK -> st == StockStatus.IN_STOCK;
                case LOW -> st == StockStatus.LOW_STOCK;
                case OUT -> st == StockStatus.OUT_OF_STOCK;
            };
            if (text && inCategory && inStatus) {
                rows.add(m);
            }
        }
        rows.sort(Comparator.comparing(Medication::getMedicineName, String.CASE_INSENSITIVE_ORDER));
        Medication previous = Tables.selected(table, model);
        model.setRows(rows);
        if (previous != null) {
            Tables.select(table, model, m -> m == previous);
        }
        if (rows.isEmpty()) {
            boolean none = ctx.medications().findAll().isEmpty();
            noMeds.setText(none ? "The formulary is empty" : "Nothing matches",
                    none ? "Add the first medication with the New button." : "Adjust the search, category or status filter.");
            tableCards.show(tableHolder, "empty");
        } else {
            tableCards.show(tableHolder, "table");
        }
    }

    private void refreshStats() {
        List<Medication> all = ctx.medications().findAll();
        int units = 0;
        double value = 0;
        for (Medication m : all) {
            int q = ctx.inventory().getQuantity(m.getId());
            units += q;
            value += q * m.getUnitPrice();
        }
        long out = all.stream().filter(m -> statusOf(m) == StockStatus.OUT_OF_STOCK).count();
        int low = ctx.pharmacy().getLowStockMedications().size();
        totalCard.setValue(String.valueOf(all.size()));
        totalCard.setCaption("registered in the formulary");
        unitsCard.setValue(String.format("%,d", units));
        unitsCard.setCaption("units across all medications");
        lowCard.setValue(String.valueOf(low));
        lowCard.setCaption(out + " completely out of stock");
        valueCard.setValue(Formats.moneyShort(value));
        valueCard.setCaption("stock valued at unit price");
    }

    private void refreshAlerts() {
        alerts.removeAll();
        List<Medication> low = ctx.pharmacy().getLowStockMedications();
        if (low.isEmpty()) {
            EmptyState ok = new EmptyState("check", "All stocked up", "No medication is below its reorder level.", 52);
            ok.setAlignmentX(Component.LEFT_ALIGNMENT);
            alerts.add(ok);
        }
        for (Medication m : low) {
            int q = ctx.inventory().getQuantity(m.getId());
            JPanel row = Ui.transparent(new BorderLayout(8, 0));
            row.setBorder(new EmptyBorder(6, 0, 6, 0));
            row.add(Ui.vstack(0, Ui.label(m.getMedicineName(), Typography.BODY_BOLD, Palette.INK),
                    Ui.label(q == 0 ? "Out of stock" : q + " left · reorder at " + m.getReorderLevel(),
                            Typography.SMALL, q == 0 ? Palette.CORAL_DARK : Palette.MUTED)), BorderLayout.CENTER);
            AppButton restock = new AppButton("Restock", AppButton.Variant.SECONDARY).compact();
            restock.addActionListener(e -> openStock(m, StockDialog.Mode.RECEIVE));
            JPanel holder = Ui.transparent(new GridBagLayout());
            holder.add(restock);
            row.add(holder, BorderLayout.EAST);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
            alerts.add(row);
        }
        alerts.revalidate();
        alerts.repaint();
    }

    // ------------------------------------------------------------- actions

    private void withSelection(java.util.function.Consumer<Medication> action) {
        Medication m = Tables.selected(table, model);
        if (m == null) {
            toast().info("Pick a medication", "Select a row in the inventory table first.");
            return;
        }
        action.accept(m);
    }

    private void openCreate() {
        MedicationDialog dialog = new MedicationDialog(owner(), ctx, null);
        if (dialog.showDialog()) {
            String id = dialog.resultId();
            String name = ctx.medications().findById(id).map(Medication::getMedicineName).orElse(id);
            ctx.activity().post("Medication added", name + " · " + id, ActivityFeed.Kind.SUCCESS);
            toast().success("Medication added", name + " is now in the formulary.");
            refresh();
            Tables.select(table, model, m -> m.getId().equals(id));
        }
    }

    private void openEdit(Medication m) {
        if (new MedicationDialog(owner(), ctx, m).showDialog()) {
            toast().success("Changes saved", m.getMedicineName() + " was updated.");
            refresh();
        }
    }

    private void openStock(Medication m, StockDialog.Mode mode) {
        StockDialog dialog = new StockDialog(owner(), ctx, m, mode);
        if (dialog.showDialog()) {
            toast().success(mode == StockDialog.Mode.RECEIVE ? "Stock received" : "Medication dispensed",
                    dialog.moved() + " units of " + m.getMedicineName()
                            + (mode == StockDialog.Mode.RECEIVE ? " added." : " dispensed."));
            refresh();
            Tables.select(table, model, row -> row == m);
        }
    }

    /** Stock bar with the reorder level marked, followed by the quantity. */
    private static final class StockRenderer extends JPanel implements TableCellRenderer {
        private final MeterBar bar = new MeterBar(8);
        private final JLabel qty = Ui.label("", Typography.BODY_BOLD, Palette.INK);

        StockRenderer() {
            super(new BorderLayout(10, 0));
            setBorder(new EmptyBorder(0, 16, 0, 12));
            JPanel barHolder = Ui.transparent(new GridBagLayout());
            GridBagConstraints c = new GridBagConstraints();
            c.fill = GridBagConstraints.HORIZONTAL;
            c.weightx = 1;
            barHolder.add(bar, c);
            add(barHolder, BorderLayout.CENTER);
            qty.setPreferredSize(new Dimension(44, 20));
            add(qty, BorderLayout.EAST);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            StockLevel s = (StockLevel) value;
            double scale = Math.max(1, Math.max(s.quantity(), s.reorderLevel() * 3.0));
            Color color = s.quantity() == 0 ? Palette.CORAL_DARK
                    : s.quantity() <= s.reorderLevel() ? Palette.CORAL : Palette.TEAL;
            bar.setValue(s.quantity() / scale, color);
            bar.setMarker(s.reorderLevel() / scale);
            qty.setText(String.valueOf(s.quantity()));
            qty.setForeground(s.quantity() <= s.reorderLevel() ? Palette.CORAL_DARK : Palette.INK);
            setBackground(selected ? Palette.ICE_SOFT : row % 2 == 0 ? Palette.WHITE : Palette.ROW_ALT);
            return this;
        }
    }
}
