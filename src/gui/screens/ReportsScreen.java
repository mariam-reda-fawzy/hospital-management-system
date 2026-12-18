package gui.screens;

import gui.Shell;
import gui.components.BarChart;
import gui.components.Card;
import gui.components.DonutChart;
import gui.components.EmptyState;
import gui.components.Formats;
import gui.components.ListTableModel;
import gui.components.Scroll;
import gui.components.ScrollablePanel;
import gui.components.StatCard;
import gui.components.Tables;
import gui.components.Ui;
import gui.theme.Palette;
import model.billing.Invoice;
import model.billing.InvoiceStatus;
import model.pharmacy.Medication;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static gui.components.ListTableModel.col;

/** Financial and inventory reports built from ReportService and the pharmacy. */
public class ReportsScreen extends ScreenPanel {

    private final StatCard invoicesCard = new StatCard("Invoices issued", "receipt", Palette.TEAL);
    private final StatCard billedCard = new StatCard("Total billed", "chart", Palette.TEAL_DEEP);
    private final StatCard collectedCard = new StatCard("Collected", "cash", Palette.CORAL);
    private final StatCard outstandingCard = new StatCard("Outstanding", "alert", Palette.CORAL_DARK);

    private final DonutChart statusChart = new DonutChart();
    private final BarChart moneyChart = new BarChart();
    private final BarChart stockChart = new BarChart();

    private final ListTableModel<Invoice> outstanding = new ListTableModel<>(
            col("Invoice", Invoice::getId),
            col("Patient", Invoice::getPatientName),
            col("Total", Double.class, Invoice::getTotal),
            col("Paid", Double.class, Invoice::getPaidAmount),
            col("Remaining", Double.class, Invoice::getRemaining),
            col("Status", InvoiceStatus.class, Invoice::getStatus));
    private final JTable outstandingTable = Tables.create(outstanding);
    private final CardLayout tableCards = new CardLayout();
    private final JPanel tableHolder = new JPanel(tableCards);

    public ReportsScreen(Shell shell) {
        super(shell);
        ScrollablePanel page = new ScrollablePanel(new GridBagLayout());

        JPanel kpis = Ui.transparent(new GridLayout(1, 4, 14, 0));
        kpis.add(invoicesCard);
        kpis.add(billedCard);
        kpis.add(collectedCard);
        kpis.add(outstandingCard);

        moneyChart.setFormatter(Formats::moneyShort);
        moneyChart.setEmptyText("No billing activity yet");
        stockChart.setEmptyText("No medications in stock yet");

        Card statusCard = new Card("Invoices by status", "How many invoices are settled").body(statusChart);
        Card moneyCard = new Card("Money flow", "Billed, collected, outstanding and discounts").body(moneyChart);

        Tables.widths(outstandingTable, 90, 170, 110, 110, 110, 120);
        Tables.moneyColumn(outstandingTable, 2);
        Tables.moneyColumn(outstandingTable, 3);
        Tables.moneyColumn(outstandingTable, 4);
        Tables.chipColumn(outstandingTable, 5, v -> Formats.invoiceLabel((InvoiceStatus) v),
                v -> Formats.invoiceKind((InvoiceStatus) v));
        tableHolder.setOpaque(false);
        tableHolder.add(Scroll.of(outstandingTable, Palette.WHITE), "table");
        tableHolder.add(new EmptyState("check", "Nothing outstanding", "Every invoice has been fully paid."), "empty");
        Card balancesCard = new Card("Outstanding balances", "Unpaid and partially paid invoices").body(tableHolder);
        Card stockCard = new Card("Stock on hand", "Units per medication · coral = at or below reorder level")
                .body(stockChart);

        statusCard.setPreferredSize(new Dimension(10, 290));
        moneyCard.setPreferredSize(new Dimension(10, 290));
        balancesCard.setPreferredSize(new Dimension(10, 340));
        stockCard.setPreferredSize(new Dimension(10, 340));

        place(page, kpis, 0, 0, 2, 1);
        place(page, statusCard, 0, 1, 1, 0.42);
        place(page, moneyCard, 1, 1, 1, 0.58);
        place(page, balancesCard, 0, 2, 1, 0.55);
        place(page, stockCard, 1, 2, 1, 0.45);
        GridBagConstraints filler = new GridBagConstraints();
        filler.gridy = 3;
        filler.weighty = 1;
        page.add(Ui.transparent(new BorderLayout()), filler);

        add(Scroll.of(page), BorderLayout.CENTER);
    }

    private static void place(JPanel page, JComponent c, int x, int y, int w, double weightX) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = x;
        g.gridy = y;
        g.gridwidth = w;
        g.weightx = weightX;
        g.fill = GridBagConstraints.BOTH;
        g.insets = new Insets(0, 0, 16, x + w >= 2 ? 0 : 16);
        page.add(c, g);
    }

    @Override
    public String title() {
        return "Reports";
    }

    @Override
    public String subtitle() {
        return "Billing performance and inventory snapshot";
    }

    @Override
    public void refresh() {
        double billed = ctx.reports().getTotalSales();
        double collected = ctx.reports().getTotalPaymentsReceived();
        double due = ctx.reports().getTotalOutstandingBalance();
        double discounts = ctx.billing().getAllInvoices().stream().mapToDouble(Invoice::getDiscount).sum();

        invoicesCard.setValue(String.valueOf(ctx.reports().getTotalInvoices()));
        invoicesCard.setCaption(ctx.reports().getPaidInvoices().size() + " fully paid");
        billedCard.setValue(Formats.moneyShort(billed));
        billedCard.setCaption("after " + Formats.moneyShort(discounts) + " in discounts");
        collectedCard.setValue(Formats.moneyShort(collected));
        collectedCard.setCaption(billed > 0 ? String.format("%.0f%% collection rate", collected * 100 / billed)
                : "no invoices yet");
        outstandingCard.setValue(Formats.moneyShort(due));
        outstandingCard.setCaption((ctx.reports().getUnpaidInvoices().size()
                + ctx.reports().getPartiallyPaidInvoices().size()) + " invoices still open");

        statusChart.setData(List.of(
                new DonutChart.Slice("Paid", ctx.reports().getPaidInvoices().size(), Palette.TEAL),
                new DonutChart.Slice("Partially paid", ctx.reports().getPartiallyPaidInvoices().size(), Palette.CORAL),
                new DonutChart.Slice("Unpaid", ctx.reports().getUnpaidInvoices().size(), Palette.TEAL_DEEP)
        ), String.valueOf(ctx.reports().getTotalInvoices()), "invoices");

        moneyChart.setBars(List.of(
                new BarChart.Bar("Billed", billed, Palette.TEAL_DEEP),
                new BarChart.Bar("Collected", collected, Palette.TEAL),
                new BarChart.Bar("Outstanding", due, Palette.CORAL),
                new BarChart.Bar("Discounts", discounts, Palette.CORAL_DARK)));

        List<Invoice> open = new ArrayList<>(ctx.reports().getUnpaidInvoices());
        open.addAll(ctx.reports().getPartiallyPaidInvoices());
        open.sort(Comparator.comparingDouble(Invoice::getRemaining).reversed());
        outstanding.setRows(open);
        tableCards.show(tableHolder, open.isEmpty() ? "empty" : "table");

        List<BarChart.Bar> stock = new ArrayList<>();
        ctx.medications().findAll().stream()
                .sorted(Comparator.comparing(Medication::getMedicineName))
                .forEach(m -> {
                    int q = ctx.inventory().getQuantity(m.getId());
                    stock.add(new BarChart.Bar(m.getMedicineName(), q,
                            q <= m.getReorderLevel() ? Palette.CORAL : Palette.TEAL));
                });
        stockChart.setBars(stock);
    }
}
