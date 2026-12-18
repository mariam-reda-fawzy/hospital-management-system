package gui.components;

import gui.theme.Palette;
import gui.theme.Typography;

import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.GridBagLayout;

/** Friendly placeholder shown when a list or panel has nothing to display. */
public class EmptyState extends JPanel {

    private final JPanel stack;
    private final JLabel titleLabel;
    private final JLabel messageLabel;

    public EmptyState(String icon, String title, String message) {
        this(icon, title, message, 64);
    }

    public EmptyState(String icon, String title, String message, int badgeSize) {
        super(new GridBagLayout());
        setOpaque(false);
        stack = new JPanel();
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.setOpaque(false);

        IconBadge badge = new IconBadge(icon, badgeSize, Palette.BLUSH, Palette.CORAL_DARK, true).withHalo();
        titleLabel = Ui.label(title, Typography.H3, Palette.INK);
        messageLabel = Ui.label(Ui.wrapCentered(message, 230), Typography.SMALL, Palette.MUTED);

        center(badge);
        center(titleLabel);
        center(messageLabel);
        stack.add(badge);
        stack.add(Ui.gap(0, 12));
        stack.add(titleLabel);
        stack.add(Ui.gap(0, 4));
        stack.add(messageLabel);
        add(stack);
    }

    private static void center(JComponent c) {
        c.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    public void setText(String title, String message) {
        titleLabel.setText(title);
        messageLabel.setText(Ui.wrapCentered(message, 230));
    }

    public EmptyState withAction(AppButton button) {
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        stack.add(Ui.gap(0, 14));
        stack.add(button);
        return this;
    }
}
