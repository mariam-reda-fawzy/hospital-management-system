package gui.dialogs;

import gui.components.AppButton;
import gui.components.Ui;
import gui.theme.Palette;
import gui.theme.Typography;

import java.awt.Window;

/** Confirmation step for destructive or important actions. */
public final class ConfirmDialog extends BaseDialog {

    private ConfirmDialog(Window owner, String title, String message, String confirmText, boolean danger) {
        super(owner, title, danger ? "Please confirm — this can't be undone" : "Please confirm",
                danger ? "alert" : "info", confirmText);
        body.add(Ui.label(Ui.wrap(message, 380), Typography.BODY, Palette.INK));
        if (danger) {
            primary.setVisible(false);
            AppButton destroy = new AppButton(confirmText, "trash", AppButton.Variant.ACCENT);
            destroy.addActionListener(e -> primary.doClick());
            primary.getParent().add(destroy);
            getRootPane().setDefaultButton(null);
        }
    }

    @Override
    protected boolean onSubmit() {
        return true;
    }

    public static boolean ask(Window owner, String title, String message, String confirmText, boolean danger) {
        return new ConfirmDialog(owner, title, message, confirmText, danger).showDialog();
    }
}
