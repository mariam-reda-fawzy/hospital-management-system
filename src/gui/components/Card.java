package gui.components;

import gui.theme.Palette;
import gui.theme.Typography;

import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;

/** White rounded surface with an optional title row and a body. */
public class Card extends RoundedPanel {

    private final JLabel titleLabel;
    private final JLabel subtitleLabel;
    private final JPanel actions;
    private JComponent body;

    public Card(String title, String subtitle) {
        super(new BorderLayout(0, 14), Palette.WHITE, 20);
        withShadow();
        withStroke(Palette.alpha(Palette.LINE, 200));
        padding(18, 20, 18, 20);

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setOpaque(false);
        titleLabel = Ui.label(title == null ? "" : title, Typography.H2, Palette.INK);
        subtitleLabel = Ui.label(subtitle == null ? "" : subtitle, Typography.SMALL, Palette.MUTED);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(titleLabel);
        if (subtitle != null) {
            titles.add(Ui.gap(0, 2));
            titles.add(subtitleLabel);
        }

        actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        header.add(titles, BorderLayout.CENTER);
        header.add(actions, BorderLayout.EAST);
        if (title != null) {
            add(header, BorderLayout.NORTH);
        }
    }

    public Card body(JComponent component) {
        if (body != null) {
            remove(body);
        }
        body = component;
        add(component, BorderLayout.CENTER);
        revalidate();
        repaint();
        return this;
    }

    public Card action(JComponent component) {
        actions.add(component);
        return this;
    }

    public void setTitle(String title) {
        titleLabel.setText(title);
    }

    public void setSubtitle(String subtitle) {
        subtitleLabel.setText(subtitle);
    }
}
