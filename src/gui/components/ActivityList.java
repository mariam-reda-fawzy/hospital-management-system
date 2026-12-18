package gui.components;

import gui.ActivityFeed;
import gui.theme.Palette;
import gui.theme.Typography;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.util.List;

/** Vertical list of activity feed entries (dashboard and notification popup). */
public class ActivityList extends JPanel {

    public ActivityList() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    }

    public void setEntries(List<ActivityFeed.Entry> entries) {
        removeAll();
        if (entries.isEmpty()) {
            EmptyState empty = new EmptyState("pulse", "Quiet for now",
                    "Registrations, payments and stock movements will appear here.", 52);
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            add(empty);
        } else {
            for (ActivityFeed.Entry entry : entries) {
                add(row(entry));
            }
            add(Box.createVerticalGlue());
        }
        revalidate();
        repaint();
    }

    private JComponent row(ActivityFeed.Entry entry) {
        JPanel row = Ui.transparent(new BorderLayout(12, 0));
        row.setBorder(new EmptyBorder(7, 0, 7, 0));

        Color tone = switch (entry.kind()) {
            case SUCCESS -> Palette.TEAL;
            case INFO -> Palette.TEAL_DEEP;
            case WARNING -> Palette.CORAL;
            case DANGER -> Palette.CORAL_DARK;
        };
        String icon = switch (entry.kind()) {
            case SUCCESS -> "check";
            case INFO -> "info";
            case WARNING, DANGER -> "alert";
        };
        JPanel badgeHolder = Ui.transparent(new GridBagLayout());
        badgeHolder.add(new IconBadge(icon, 32, Palette.mix(tone, Palette.WHITE, 0.85), tone, true));

        JPanel text = Ui.vstack(1,
                Ui.label(entry.title(), Typography.BODY_BOLD, Palette.INK),
                Ui.label(entry.detail(), Typography.SMALL, Palette.MUTED));

        row.add(badgeHolder, BorderLayout.WEST);
        row.add(text, BorderLayout.CENTER);
        row.add(Ui.label(Formats.time(entry.time()), Typography.SMALL, Palette.MUTED), BorderLayout.EAST);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }
}
