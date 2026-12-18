package gui.theme;

import java.awt.Color;

/**
 * Central colour tokens. Every screen pulls its colours from here so the
 * whole application stays visually consistent.
 */
public final class Palette {

    private Palette() {
    }

    // ---- Brand palette -------------------------------------------------
    public static final Color WHITE = new Color(0xFFFFFF);
    public static final Color TEAL = new Color(0x0086A3);
    public static final Color CORAL = new Color(0xD67F75);
    public static final Color BLUSH = new Color(0xF5E3E2);
    public static final Color ICE = new Color(0xCDE5EB);

    // ---- Supporting tones derived from the brand palette ---------------
    public static final Color TEAL_DARK = new Color(0x006D85);
    public static final Color TEAL_DEEP = new Color(0x0D4756);
    public static final Color CORAL_DARK = new Color(0xB35C52);
    public static final Color ICE_SOFT = new Color(0xE9F4F7);
    public static final Color BLUSH_SOFT = new Color(0xFBF2F1);
    public static final Color CANVAS = new Color(0xF5F9FA);
    public static final Color ROW_ALT = new Color(0xFAFCFD);
    public static final Color INK = new Color(0x17323C);
    public static final Color MUTED = new Color(0x6B858E);
    public static final Color LINE = new Color(0xE0EBEE);

    public static Color alpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, alpha)));
    }

    public static Color mix(Color a, Color b, double t) {
        double k = Math.max(0, Math.min(1, t));
        return new Color(
                (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * k),
                (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * k),
                (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * k));
    }

    /** A stable accent colour for a piece of text (used by avatars). */
    public static Color accentFor(String key) {
        Color[] options = {TEAL, CORAL, TEAL_DEEP, CORAL_DARK, TEAL_DARK};
        int h = key == null ? 0 : Math.abs(key.hashCode() % options.length);
        return options[h];
    }
}
