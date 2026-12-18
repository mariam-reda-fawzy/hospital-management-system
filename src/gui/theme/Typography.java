package gui.theme;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Type scale used across the application. */
public final class Typography {

    private Typography() {
    }

    private static final String FAMILY = pickFamily();

    public static final Font DISPLAY = font(Font.BOLD, 28);
    public static final Font H1 = font(Font.BOLD, 21);
    public static final Font H2 = font(Font.BOLD, 15);
    public static final Font H3 = font(Font.BOLD, 13);
    public static final Font BODY = font(Font.PLAIN, 13);
    public static final Font BODY_BOLD = font(Font.BOLD, 13);
    public static final Font SMALL = font(Font.PLAIN, 12);
    public static final Font SMALL_BOLD = font(Font.BOLD, 12);
    public static final Font TINY = font(Font.BOLD, 10);
    public static final Font STAT = font(Font.BOLD, 26);

    public static Font font(int style, int size) {
        return new Font(FAMILY, style, size);
    }

    private static String pickFamily() {
        String[] preferred = {"Segoe UI", "Inter", "Helvetica Neue", "Arial"};
        Set<String> available = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String family : preferred) {
            if (available.contains(family)) {
                return family;
            }
        }
        return Font.SANS_SERIF;
    }
}
