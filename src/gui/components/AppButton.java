package gui.components;

import gui.theme.Palette;
import gui.theme.Typography;

import javax.swing.ButtonModel;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/** Flat rounded button in a handful of visual variants. */
public class AppButton extends JButton {

    public enum Variant { PRIMARY, ACCENT, SECONDARY, GHOST, DANGER, ON_DARK }

    private final Variant variant;

    public AppButton(String text, Variant variant) {
        this(text, null, variant);
    }

    public AppButton(String text, String iconName, Variant variant) {
        super(text);
        this.variant = variant;
        setFont(Typography.SMALL_BOLD);
        setForeground(foreground());
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(9, 16, 9, 16));
        setIconTextGap(8);
        setIconName(iconName);
        if (text != null && !text.isBlank()) {
            getAccessibleContext().setAccessibleName(text);
        }
    }

    public AppButton compact() {
        setBorder(new EmptyBorder(6, 11, 6, 11));
        return this;
    }

    public AppButton iconOnly(String tooltip) {
        setBorder(new EmptyBorder(8, 8, 8, 8));
        setToolTipText(tooltip);
        getAccessibleContext().setAccessibleName(tooltip);
        return this;
    }

    public final void setIconName(String name) {
        setIcon(name == null ? null : Icons.get(name, 16, foreground()));
    }

    private Color foreground() {
        return switch (variant) {
            case PRIMARY, ACCENT, ON_DARK -> Palette.WHITE;
            case SECONDARY -> Palette.TEAL_DEEP;
            case GHOST -> Palette.TEAL_DARK;
            case DANGER -> Palette.CORAL_DARK;
        };
    }

    private Color background(boolean hover, boolean pressed) {
        return switch (variant) {
            case PRIMARY -> pressed ? Palette.TEAL_DEEP : hover ? Palette.TEAL_DARK : Palette.TEAL;
            case ACCENT -> pressed ? Palette.CORAL_DARK
                    : hover ? Palette.mix(Palette.CORAL, Palette.CORAL_DARK, 0.5) : Palette.CORAL;
            case SECONDARY -> pressed ? Palette.ICE
                    : hover ? Palette.mix(Palette.ICE_SOFT, Palette.ICE, 0.6) : Palette.ICE_SOFT;
            case GHOST -> pressed ? Palette.ICE : hover ? Palette.ICE_SOFT : null;
            case DANGER -> pressed ? Palette.mix(Palette.BLUSH, Palette.CORAL, 0.35)
                    : hover ? Palette.BLUSH : Palette.BLUSH_SOFT;
            case ON_DARK -> pressed ? Palette.alpha(Palette.WHITE, 80)
                    : hover ? Palette.alpha(Palette.WHITE, 55) : Palette.alpha(Palette.WHITE, 34);
        };
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (!isEnabled()) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
        }
        ButtonModel m = getModel();
        Color bg = background(m.isRollover() && isEnabled(), m.isPressed() && m.isArmed());
        if (bg != null) {
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
        }
        if (isFocusOwner()) {
            g2.setColor(Palette.alpha(variant == Variant.PRIMARY ? Palette.TEAL_DEEP : Palette.TEAL, 150));
            g2.setStroke(new BasicStroke(1.6f));
            g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 11, 11));
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
