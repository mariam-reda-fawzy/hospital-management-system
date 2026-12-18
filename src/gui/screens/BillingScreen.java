package gui.screens;

import gui.ActivityFeed;
import gui.Shell;
import gui.components.AppButton;
import gui.components.Card;
import gui.components.Chip;
import gui.components.EmptyState;
import gui.components.Formats;
import gui.components.ListTableModel;
import gui.components.MeterBar;
import gui.components.RoundedPanel;
import gui.components.Scroll;
import gui.components.Segmented;
import gui.components.Tables;
import gui.components.TextInput;
import gui.components.Ui;
import gui.dialogs.DiscountDialog;
import gui.dialogs.InvoiceDialog;
import gui.dialogs.InvoiceItemDialog;
import gui.dialogs.PaymentDialog;
import gui.theme.Palette;
import gui.theme.Typography;
import model.billing.Invoice;
import model.billing.InvoiceItem;
import model.billing.InvoiceStatus;
import model.billing.Payment;
import model.billing.PaymentMethod;

import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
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
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import static gui.components.ListTableModel.col;

/** Invoices: create, add items, apply discounts and record payments. */
public class BillingScreen extends ScreenPanel {

    private enum Filter {
        ALL("All"), UNPAID("Unpaid"), PARTIAL("Partial"), PAID("Paid");

        private final String label;

        Filter(String label) {
            this.label = label;
        }

        boolean matches(InvoiceStatus status) {
            return switch (this) {
                case ALL -> true;
                case UNPAID -> status == InvoiceStatus.UNPAID;
                case PARTIAL -> status == InvoiceStatus.PARTIALLY_PAID;
                case PAID -> status == InvoiceStatus.PAID;
            };
        }
    }

    private final TextInput search = new TextInput("Invoice, patient or ID…", "search");
    private final Segmented<Filter> filter = new Segmented<>(List.of(Filter.values()), f -> f.label);
    private final DefaultListModel<Invoice> listModel = new DefaultListModel<>();
    private final JList<Invoice> list = new JList<>(listModel);
    private final CardLayout listCards = new CardLayout();
    private final JPanel listHolder = new JPanel(listCards);
    private final EmptyState noInvoices = new EmptyState("receipt", "No invoices", "");

    private final CardLayout detailCards = new CardLayout();
    private final JPanel detailHolder = new JPanel(detailCards);
    private final JPanel detail = Ui.transparent(new BorderLayout(0, 16));
    private boolean updatingList;

    public BillingScreen(Shell shell) {
        super(shell);

        // Invoice list -------------------------------------------------------
        list.setCellRenderer(new InvoiceRenderer());
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setOpaque(false);
        list.setFixedCellHeight(92);
        list.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !updatingList) {
                showDetail(list.getSelectedValue());
            }
        });
        listHolder.setOpaque(false);
        listHolder.add(Scroll.of(list), "list");
        listHolder.add(noInvoices, "empty");

        AppButton create = new AppButton("New", "plus", AppButton.Variant.PRIMARY).compact();
        create.addActionListener(e -> createInvoice());
        Card listCard = new Card("Invoices", "Newest first").action(create);
        JPanel listBody = Ui.transparent(new BorderLayout(0, 12));
        listBody.add(Ui.vstack(10, search, Ui.hstack(0, filter)), BorderLayout.NORTH);
        listBody.add(listHolder, BorderLayout.CENTER);
        listCard.body(listBody);
        listCard.setPreferredSize(new Dimension(350, 10));
        search.onChange(this::reloadList);
        filter.onChange(f -> reloadList());

        // Detail ---------------------------------------------------------------
        detailHolder.setOpaque(false);
        Card emptyCard = new Card(null, null).body(new EmptyState("receipt", "No invoice selected",
                "Choose an invoice on the left, or create a new one for a registered patient."));
        detailHolder.add(emptyCard, "empty");
        detailHolder.add(detail, "detail");

        add(listCard, BorderLayout.WEST);
        add(detailHolder, BorderLayout.CENTER);
        ((BorderLayout) getLayout()).setHgap(16);
    }

    @Override
    public String title() {
        return "Billing";
    }

    @Override
    public String subtitle() {
        return "Invoices, discounts and payments";
    }

    @Override
    public void refresh() {
        reloadList();
    }

    private void reloadList() {
        Invoice previous = list.getSelectedValue();
        String q = search.getText().trim().toLowerCase(Locale.ROOT);
        List<Invoice> rows = ctx.billing().getAllInvoices().stream()
                .filter(i -> filter.getSelected().matches(i.getStatus()))
                .filter(i -> q.isEmpty() || i.getId().toLowerCase(Locale.ROOT).contains(q)
                        || i.getPatientName().toLowerCase(Locale.ROOT).contains(q)
                        || i.getPatientId().toLowerCase(Locale.ROOT).contains(q))
                .sorted(Comparator.comparing(Invoice::getId).reversed())
                .toList();
        updatingList = true;
        listModel.clear();
        rows.forEach(listModel::addElement);
        updatingList = false;
        if (previous != null && rows.contains(previous)) {
            list.setSelectedValue(previous, true);
        } else if (!rows.isEmpty()) {
            list.setSelectedIndex(0);
        }
        if (rows.isEmpty()) {
            boolean none = ctx.billing().getAllInvoices().isEmpty();
            noInvoices.setText(none ? "No invoices yet" : "Nothing matches",
                    none ? "Create the first invoice for a registered patient." : "Try another search or status.");
            listCards.show(listHolder, "empty");
        } else {
            listCards.show(listHolder, "list");
        }
        showDetail(list.getSelectedValue());
    }

    // -------------------------------------------------------------- detail

    private void showDetail(Invoice inv) {
        if (inv == null) {
            detailCards.show(detailHolder, "empty");
            return;
        }
        detail.removeAll();
        detail.add(header(inv), BorderLayout.NORTH);
        JPanel body = Ui.transparent(new BorderLayout(16, 0));
        body.add(itemsCard(inv), BorderLayout.CENTER);
        body.add(summaryCard(inv), BorderLayout.EAST);
        detail.add(body, BorderLayout.CENTER);
        detail.revalidate();
        detail.repaint();
        detailCards.show(detailHolder, "detail");
    }

    private JComponent header(Invoice inv) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(16, 0), Palette.WHITE, 20)
                .withShadow().withStroke(Palette.alpha(Palette.LINE, 200)).padding(18, 22, 18, 22);
        JPanel left = Ui.vstack(6,
                Ui.hstack(12, Ui.label("Invoice " + inv.getId(), Typography.H1, Palette.INK),
                        new Chip(Formats.invoiceLabel(inv.getStatus()), Formats.invoiceKind(inv.getStatus()))),
                Ui.label(inv.getPatientName() + "  ·  " + inv.getPatientId() + "  ·  "
                        + inv.getInvoiceItem().size() + " item" + (inv.getInvoiceItem().size() == 1 ? "" : "s"),
                        Typography.SMALL, Palette.MUTED));
        card.add(left, BorderLayout.CENTER);

        boolean paid = inv.getStatus() == InvoiceStatus.PAID;
        AppButton addItem = new AppButton("Add item", "plus", AppButton.Variant.SECONDARY);
        addItem.addActionListener(e -> addItem(inv));
        AppButton discount = new AppButton("Discount", "percent", AppButton.Variant.SECONDARY);
        discount.addActionListener(e -> applyDiscount(inv));
        AppButton pay = new AppButton("Record payment", "cash", AppButton.Variant.PRIMARY);
        pay.addActionListener(e -> recordPayment(inv));
        addItem.setEnabled(!paid);
        discount.setEnabled(!paid && inv.getSubtotal() > 0);
        pay.setEnabled(!paid && inv.getRemaining() > 0);
        if (paid) {
            pay.setToolTipText("This invoice is fully settled");
        }
        JPanel actions = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.add(addItem);
        actions.add(discount);
        actions.add(pay);
        JPanel holder = Ui.transparent(new java.awt.GridBagLayout());
        holder.add(actions);
        card.add(holder, BorderLayout.EAST);
        return card;
    }

    private JComponent itemsCard(Invoice inv) {
        Card card = new Card("Invoice items", "Consultations, services and medication");
        if (inv.getInvoiceItem().isEmpty()) {
            card.body(new EmptyState("plus", "No items yet",
                    "Add a consultation fee, a service or medication to start this invoice."));
            return card;
        }
        ListTableModel<InvoiceItem> items = new ListTableModel<>(
                col("Description", InvoiceItem::getDescription),
                col("Qty", Integer.class, InvoiceItem::getQuantity),
                col("Unit price", Double.class, InvoiceItem::getUnitPrice),
                col("Amount", Double.class, InvoiceItem::totalAmount));
        items.setRows(inv.getInvoiceItem());
        JTable table = Tables.create(items);
        Tables.widths(table, 280, 60, 120, 120);
        Tables.minWidths(table, 0, 52, 104, 104);
        Tables.moneyColumn(table, 2);
        Tables.moneyColumn(table, 3);
        card.body(Scroll.of(table, Palette.WHITE));
        return card;
    }

    private JComponent summaryCard(Invoice inv) {
        Card card = new Card("Payment summary", null);
        card.setPreferredSize(new Dimension(310, 10));
        JPanel body = Ui.transparent(new BorderLayout(0, 14));

        JPanel lines = Ui.transparent(new GridLayout(0, 1, 0, 8));
        lines.add(line("Subtotal", Formats.money(inv.getSubtotal()), Palette.INK, false));
        lines.add(line("Discount", "− " + Formats.money(inv.getDiscount()), Palette.CORAL_DARK, false));
        JComponent total = line("Total", Formats.money(inv.getTotal()), Palette.INK, true);
        total.setBorder(new MatteBorder(1, 0, 0, 0, Palette.LINE));
        lines.add(total);
        lines.add(line("Paid", Formats.money(inv.getPaidAmount()), Palette.TEAL_DARK, true));
        lines.add(line("Remaining", Formats.money(inv.getRemaining()),
                inv.getRemaining() > 0.0001 ? Palette.CORAL_DARK : Palette.TEAL_DARK, true));

        MeterBar meter = new MeterBar(10);
        double fraction = inv.getTotal() > 0 ? inv.getPaidAmount() / inv.getTotal() : 0;
        meter.setValue(fraction, Palette.TEAL);
        JPanel progress = Ui.vstack(6, meter,
                Ui.label(String.format("%.0f%% collected", fraction * 100), Typography.SMALL, Palette.MUTED));

        JPanel history = new JPanel();
        history.setLayout(new BoxLayout(history, BoxLayout.Y_AXIS));
        history.setOpaque(false);
        JLabel historyTitle = Ui.label("PAYMENT HISTORY", Typography.TINY, Palette.MUTED);
        historyTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        history.add(historyTitle);
        history.add(Ui.gap(0, 8));
        if (inv.getPayments().isEmpty()) {
            JLabel none = Ui.label("No payments recorded yet.", Typography.SMALL, Palette.MUTED);
            none.setAlignmentX(Component.LEFT_ALIGNMENT);
            history.add(none);
        }
        for (Payment p : inv.getPayments()) {
            RoundedPanel row = new RoundedPanel(new BorderLayout(8, 0), Palette.CANVAS, 12).padding(8, 10, 8, 10);
            row.add(Ui.vstack(0,
                    Ui.label(p.getMethod() == PaymentMethod.CASH ? "Cash" : "Card", Typography.SMALL_BOLD, Palette.INK),
                    Ui.label(Formats.date(p.getDate()), Typography.SMALL, Palette.MUTED)), BorderLayout.CENTER);
            row.add(Ui.label(Formats.money(p.getMoneyPaid()), Typography.SMALL_BOLD, Palette.TEAL_DARK), BorderLayout.EAST);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
            history.add(row);
            history.add(Ui.gap(0, 6));
        }

        body.add(Ui.vstack(14, lines, progress), BorderLayout.NORTH);
        body.add(Scroll.of(history), BorderLayout.CENTER);
        card.body(body);
        return card;
    }

    private static JComponent line(String label, String value, Color color, boolean bold) {
        JPanel row = Ui.transparent(new BorderLayout());
        row.add(Ui.label(label, bold ? Typography.BODY_BOLD : Typography.BODY, bold ? Palette.INK : Palette.MUTED),
                BorderLayout.WEST);
        row.add(Ui.label(value, bold ? Typography.BODY_BOLD : Typography.BODY, color), BorderLayout.EAST);
        row.setBorder(new EmptyBorder(4, 0, 0, 0));
        return row;
    }

    // ------------------------------------------------------------- actions

    private void createInvoice() {
        InvoiceDialog dialog = new InvoiceDialog(owner(), ctx);
        if (dialog.showDialog()) {
            Invoice inv = dialog.result();
            ctx.activity().post("Invoice created", inv.getId() + " · " + inv.getPatientName(), ActivityFeed.Kind.INFO);
            toast().success("Invoice created", inv.getId() + " is open for " + inv.getPatientName() + ".");
            filter.setSelected(Filter.ALL);
            search.setText("");
            reloadList();
            list.setSelectedValue(inv, true);
        }
    }

    private void addItem(Invoice inv) {
        if (new InvoiceItemDialog(owner(), ctx, inv).showDialog()) {
            toast().success("Item added", "New total: " + Formats.money(inv.getTotal()) + ".");
            reloadList();
        }
    }

    private void applyDiscount(Invoice inv) {
        if (new DiscountDialog(owner(), ctx, inv).showDialog()) {
            toast().success("Discount applied", "Discount is now " + Formats.money(inv.getDiscount()) + ".");
            reloadList();
        }
    }

    private void recordPayment(Invoice inv) {
        PaymentDialog dialog = new PaymentDialog(owner(), ctx, inv);
        if (dialog.showDialog()) {
            ctx.activity().post("Payment received", Formats.money(dialog.recorded()) + " · " + inv.getId()
                    + " · " + inv.getPatientName(), ActivityFeed.Kind.SUCCESS);
            toast().success("Payment recorded", inv.getStatus() == InvoiceStatus.PAID
                    ? inv.getId() + " is now fully paid."
                    : Formats.money(inv.getRemaining()) + " still due on " + inv.getId() + ".");
            reloadList();
        }
    }

    /** Invoice card in the left list. */
    private static final class InvoiceRenderer extends JPanel implements ListCellRenderer<Invoice> {
        private final JLabel id = Ui.label("", Typography.BODY_BOLD, Palette.INK);
        private final JLabel patient = Ui.label("", Typography.SMALL, Palette.INK);
        private final JLabel amounts = Ui.label("", Typography.SMALL, Palette.MUTED);
        private final Chip chip = new Chip("", Chip.Kind.NEUTRAL);
        private boolean selected;

        InvoiceRenderer() {
            super(new BorderLayout(8, 4));
            setOpaque(false);
            setBorder(new EmptyBorder(12, 16, 14, 16));
            JPanel top = Ui.transparent(new BorderLayout());
            top.add(id, BorderLayout.WEST);
            top.add(chip, BorderLayout.EAST);
            add(top, BorderLayout.NORTH);
            // GridLayout (not a BoxLayout stack) so the labels always span the full card width:
            // BoxLayout caches label widths from the previous cell and clips longer text.
            JPanel text = Ui.transparent(new GridLayout(2, 1, 0, 2));
            text.add(patient);
            text.add(amounts);
            add(text, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Invoice> list, Invoice inv, int index,
                                                      boolean isSelected, boolean focus) {
            selected = isSelected;
            id.setText(inv.getId());
            patient.setText(inv.getPatientName() + "  ·  " + inv.getPatientId());
            amounts.setText("Total " + Formats.moneyShort(inv.getTotal()) + "   ·   Due "
                    + Formats.moneyShort(inv.getRemaining()));
            chip.setChip(Formats.invoiceLabel(inv.getStatus()), Formats.invoiceKind(inv.getStatus()));
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D.Float shape = new RoundRectangle2D.Float(1, 3, getWidth() - 3, getHeight() - 7, 16, 16);
            g2.setColor(selected ? Palette.ICE_SOFT : Palette.WHITE);
            g2.fill(shape);
            g2.setColor(selected ? Palette.TEAL : Palette.LINE);
            g2.draw(shape);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
