package gui.dialogs;

import gui.AppContext;
import gui.components.Form;
import gui.components.Formats;
import gui.components.Inputs;
import gui.components.RoundedPanel;
import gui.components.Segmented;
import gui.components.Ui;
import gui.theme.Palette;
import gui.theme.Typography;
import model.billing.Invoice;
import patterns.strategy.DiscountStrategy;
import patterns.strategy.FixedDiscountStrategy;
import patterns.strategy.NoDiscountStrategy;
import patterns.strategy.PercentageDiscountStrategy;

import javax.swing.JLabel;
import javax.swing.JSpinner;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.List;

/** Choose a discount strategy for an invoice, with a live preview of the new total. */
public class DiscountDialog extends BaseDialog {

    private enum Type {
        NONE("No discount"), PERCENT("Percentage"), FIXED("Fixed amount");

        private final String label;

        Type(String label) {
            this.label = label;
        }
    }

    private final AppContext ctx;
    private final Invoice invoice;
    private final Segmented<Type> type = new Segmented<>(List.of(Type.values()), t -> t.label);
    private final JSpinner amount = Inputs.moneySpinner(10, 0, 1_000_000, 5);
    private final JLabel amountLabel = Ui.label("Value", Typography.SMALL_BOLD, Palette.MUTED);
    private final JLabel discountPreview = Ui.label("", Typography.H2, Palette.CORAL_DARK);
    private final JLabel totalPreview = Ui.label("", Typography.H2, Palette.TEAL_DARK);

    public DiscountDialog(Window owner, AppContext ctx, Invoice invoice) {
        super(owner, "Apply discount", invoice.getId() + " · subtotal " + Formats.money(invoice.getSubtotal()),
                "percent", "Apply discount");
        this.ctx = ctx;
        this.invoice = invoice;

        JLabel hint = Ui.label(Ui.wrap("Applying a discount replaces any previous discount on this invoice.", 400),
                Typography.SMALL, Palette.MUTED);
        RoundedPanel preview = new RoundedPanel(new GridLayout(1, 2, 12, 0), Palette.ICE_SOFT, 14).padding(12, 14, 12, 14);
        preview.add(Ui.vstack(2, Ui.label("Discount", Typography.SMALL, Palette.MUTED), discountPreview));
        preview.add(Ui.vstack(2, Ui.label("New total", Typography.SMALL, Palette.MUTED), totalPreview));

        body.add(new Form(1)
                .field("Discount type", Ui.hstack(0, type))
                .full(Ui.vstack(6, amountLabel, amount))
                .full(preview)
                .full(hint), BorderLayout.CENTER);

        type.setSelected(invoice.getDiscount() > 0 ? Type.FIXED : Type.PERCENT);
        if (invoice.getDiscount() > 0) {
            amount.setValue(invoice.getDiscount());
        }
        type.onChange(t -> updatePreview());
        amount.addChangeListener(e -> updatePreview());
        updatePreview();
    }

    private DiscountStrategy strategy() {
        double value = ((Number) amount.getValue()).doubleValue();
        return switch (type.getSelected()) {
            case NONE -> new NoDiscountStrategy();
            case PERCENT -> new PercentageDiscountStrategy(value);
            case FIXED -> new FixedDiscountStrategy(value);
        };
    }

    private void updatePreview() {
        Type t = type.getSelected();
        amount.setEnabled(t != Type.NONE);
        amountLabel.setText(t == Type.PERCENT ? "Percentage (%)" : t == Type.FIXED ? "Amount (EGP)" : "Value");
        try {
            double discount = strategy().calculateDiscount(invoice.getSubtotal());
            discountPreview.setText("− " + Formats.money(discount));
            totalPreview.setText(Formats.money(invoice.getSubtotal() - discount));
            clearError();
        } catch (IllegalArgumentException ex) {
            discountPreview.setText("—");
            totalPreview.setText("—");
        }
    }

    @Override
    protected boolean onSubmit() {
        ctx.billing().applyDiscount(invoice.getId(), strategy());
        return true;
    }
}
