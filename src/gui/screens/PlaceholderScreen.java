package gui.screens;

import gui.Shell;
import gui.components.Chip;
import gui.components.IconBadge;
import gui.components.RoundedPanel;
import gui.components.Ui;
import gui.theme.Palette;
import gui.theme.Typography;

import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.List;

/** Designed landing page for modules whose backend has not been built yet. */
public class PlaceholderScreen extends ScreenPanel {

    private final String title;
    private final String subtitle;

    private PlaceholderScreen(Shell shell, String title, String subtitle, String icon,
                              String headline, String description, List<String> features) {
        super(shell);
        this.title = title;
        this.subtitle = subtitle;

        RoundedPanel card = new RoundedPanel(new BorderLayout(), Palette.WHITE, 26)
                .withShadow().withStroke(Palette.alpha(Palette.LINE, 200)).padding(36, 40, 36, 40);
        JPanel stack = new JPanel();
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.setOpaque(false);

        IconBadge badge = new IconBadge(icon, 96, Palette.ICE, Palette.TEAL, true).withHalo();
        JLabel head = Ui.label(headline, Typography.H1, Palette.INK);
        JLabel desc = Ui.label(Ui.wrapCentered(description, 440), Typography.BODY, Palette.MUTED);
        Chip status = new Chip("Waiting for backend module", Chip.Kind.WARNING);

        JPanel grid = Ui.transparent(new GridLayout(0, 2, 12, 12));
        for (String feature : features) {
            RoundedPanel tile = new RoundedPanel(new BorderLayout(10, 0), Palette.ICE_SOFT, 16).padding(12, 14, 12, 14);
            tile.add(new IconBadge("check", 26, Palette.WHITE, Palette.TEAL, true), BorderLayout.WEST);
            tile.add(Ui.label(feature, Typography.SMALL_BOLD, Palette.TEAL_DEEP), BorderLayout.CENTER);
            grid.add(tile);
        }
        grid.setMaximumSize(new Dimension(560, grid.getPreferredSize().height));

        for (JComponent c : new JComponent[]{badge, head, desc, status, grid}) {
            c.setAlignmentX(Component.CENTER_ALIGNMENT);
        }
        stack.add(badge);
        stack.add(Ui.gap(0, 18));
        stack.add(status);
        stack.add(Ui.gap(0, 12));
        stack.add(head);
        stack.add(Ui.gap(0, 8));
        stack.add(desc);
        stack.add(Ui.gap(0, 24));
        stack.add(grid);
        card.add(stack);

        JPanel center = Ui.transparent(new GridBagLayout());
        center.add(card);
        add(center, BorderLayout.CENTER);
    }

    public static PlaceholderScreen queue(Shell shell) {
        return new PlaceholderScreen(shell, "Patient Queue", "Live waiting room and call-next flow", "queue",
                "The live queue is almost here",
                "Checked-in patients will receive queue tokens, priority cases will move ahead according to "
                        + "hospital rules, and doctors will call the next patient from this screen.",
                List.of("Check-in with automatic tokens", "Priority lanes for urgent cases",
                        "Call next & no-show handling", "Live waiting and wait-time metrics"));
    }

    public static PlaceholderScreen consultations(Shell shell) {
        return new PlaceholderScreen(shell, "Consultations", "Doctor workspace for patient visits", "clipboard",
                "A calm workspace for every visit",
                "Doctors will open the patient's file, review previous diagnoses and prescriptions, record vitals "
                        + "and notes, request tests and complete the visit — all in one place.",
                List.of("Patient file & previous visits", "Vitals, symptoms and notes",
                        "Test requests and prescriptions", "One-click visit completion"));
    }

    @Override
    public String title() {
        return title;
    }

    @Override
    public String subtitle() {
        return subtitle;
    }

    @Override
    public void refresh() {
        // Nothing to load until the module's backend exists.
    }
}
