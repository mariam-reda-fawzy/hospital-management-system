package gui.components;

import gui.theme.Palette;
import gui.theme.Typography;

import javax.swing.JToggleButton;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/** Pill-shaped toggle, used to pick working days. */
public class DayToggle extends JToggleButton {

    public DayToggle(String text) {
        super(text);
        setFont(Typography.SMALL_BOLD);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(8, 11, 8, 11));
        setForeground(Palette.TEAL_DEEP);
        addItemListener(e -> setForeground(isSelected() ? Palette.WHITE : Palette.TEAL_DEEP));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color bg = isSelected() ? Palette.TEAL : getModel().isRollover() ? Palette.ICE : Palette.ICE_SOFT;
        g2.setColor(bg);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
        g2.dispose();
        super.paintComponent(g);
    }
}
