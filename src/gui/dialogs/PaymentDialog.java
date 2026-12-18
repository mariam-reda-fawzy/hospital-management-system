package gui.dialogs;

import gui.AppContext;
import gui.components.AppButton;
import gui.components.Form;
import gui.components.Formats;
import gui.components.Inputs;
import gui.components.RoundedPanel;
import gui.components.Segmented;
import gui.components.Ui;
import gui.theme.Palette;
import gui.theme.Typography;
import model.billing.Invoice;
import model.billing.Payment;
import model.billing.PaymentMethod;

import javax.swing.JSpinner;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.util.List;

/** Record a full or partial payment against an invoice. */
public class PaymentDialog extends BaseDialog {

    private final AppContext ctx;
    private final Invoice invoice;
    private final JSpinner amount;
    private final Segmented<PaymentMethod> method = new Segmented<>(List.of(PaymentMethod.values()),
            m -> m == PaymentMethod.CASH ? "Cash" : "Card");
    private double recorded;

    public PaymentDialog(Window owner, AppContext ctx, Invoice invoice) {
        super(owner, "Record payment", invoice.getId() + " · " + invoice.getPatientName(), "cash", "Record payment");
        this.ctx = ctx;
        this.invoice = invoice;
        amount = Inputs.moneySpinner(Math.max(invoice.getRemaining(), 0), 0, 10_000_000, 50);

        RoundedPanel summary = new RoundedPanel(new GridLayout(1, 3, 12, 0), Palette.ICE_SOFT, 14).padding(12, 14, 12, 14);
        summary.add(Ui.vstack(2, Ui.label("Total", Typography.SMALL, Palette.MUTED),
                Ui.label(Formats.money(invoice.getTotal()), Typography.H3, Palette.INK)));
        summary.add(Ui.vstack(2, Ui.label("Paid so far", Typography.SMALL, Palette.MUTED),
                Ui.label(Formats.money(invoice.getPaidAmount()), Typography.H3, Palette.TEAL_DARK)));
        summary.add(Ui.vstack(2, Ui.label("Remaining", Typography.SMALL, Palette.MUTED),
                Ui.label(Formats.money(invoice.getRemaining()), Typography.H3, Palette.CORAL_DARK)));

        AppButton payFull = new AppButton("Pay full balance", AppButton.Variant.SECONDARY).compact();
        payFull.addActionListener(e -> amount.setValue(invoice.getRemaining()));

        body.add(new Form(2)
                .full(summary)
                .field("Amount (EGP)", amount)
                .field("Method", Ui.hstack(0, method))
                .full(Ui.hstack(0, payFull)), BorderLayout.CENTER);
    }

    @Override
    protected boolean onSubmit() {
        double value = Inputs.doubleOf(amount);
        if (value <= 0) {
            showError("Enter an amount greater than zero.");
            return false;
        }
        if (value > invoice.getRemaining() + 0.0001) {
            showError("That's more than the remaining balance of " + Formats.money(invoice.getRemaining()) + ".");
            return false;
        }
        ctx.billing().recordPayment(invoice.getId(), new Payment(LocalDate.now(), value, method.getSelected()));
        recorded = value;
        return true;
    }

    public double recorded() {
        return recorded;
    }
}
