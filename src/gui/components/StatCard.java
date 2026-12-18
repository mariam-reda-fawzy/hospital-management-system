package gui.components;

import gui.theme.Palette;
import gui.theme.Typography;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;

/** Dashboard metric tile: icon, title, big value and a caption. */
public class StatCard extends RoundedPanel {

    private final Color accent;
    private final JLabel value = Ui.label("—", Typography.STAT, Palette.INK);
    private final JLabel caption = Ui.label(" ", Typography.SMALL, Palette.MUTED);

    public StatCard(String title, String icon, Color accent) {
        super(new BorderLayout(0, 10), Palette.WHITE, 20);
        this.accent = accent;
        withShadow();
        withStroke(Palette.alpha(Palette.LINE, 200));
        padding(16, 18, 16, 18);

        JPanel top = Ui.transparent(new BorderLayout(10, 0));
        top.add(new IconBadge(icon, 38, Palette.mix(accent, Palette.WHITE, 0.84), accent, false), BorderLayout.WEST);
        top.add(Ui.label(title, Typography.SMALL_BOLD, Palette.MUTED), BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(Ui.vstack(2, value, caption), BorderLayout.CENTER);
        getAccessibleContext().setAccessibleName(title);
    }

    public void setValue(String text) {
        value.setText(text);
    }

    public void setCaption(String text) {
        caption.setText(text);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.clip(bodyShape());
        int w = getWidth();
        g2.setColor(Palette.alpha(accent, 20));
        g2.fill(new Ellipse2D.Float(w - 70, -46, 120, 120));
        g2.setColor(Palette.alpha(accent, 14));
        g2.fill(new Ellipse2D.Float(w - 38, 30, 70, 70));
        g2.dispose();
    }
}
