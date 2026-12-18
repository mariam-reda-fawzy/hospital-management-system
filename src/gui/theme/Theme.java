package gui.theme;

import javax.swing.BorderFactory;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.MetalLookAndFeel;

/** Installs the global Swing defaults (fonts, selection colours, tooltips...). */
public final class Theme {

    private Theme() {
    }

    public static void install() {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (UnsupportedLookAndFeelException ignored) {
            // The default look and feel is still usable.
        }

        FontUIResource body = new FontUIResource(Typography.BODY);
        String[] fontKeys = {
                "Label.font", "Button.font", "TextField.font", "PasswordField.font", "TextArea.font",
                "ComboBox.font", "List.font", "Table.font", "TableHeader.font", "Spinner.font",
                "FormattedTextField.font", "CheckBox.font", "RadioButton.font", "ToggleButton.font",
                "MenuItem.font", "Menu.font", "PopupMenu.font", "OptionPane.messageFont",
                "OptionPane.buttonFont", "TabbedPane.font", "TitledBorder.font"
        };
        for (String key : fontKeys) {
            UIManager.put(key, body);
        }

        ColorUIResource white = new ColorUIResource(Palette.WHITE);
        ColorUIResource ink = new ColorUIResource(Palette.INK);
        ColorUIResource ice = new ColorUIResource(Palette.ICE);

        UIManager.put("Panel.background", white);
        UIManager.put("Label.foreground", ink);
        UIManager.put("TextField.selectionBackground", ice);
        UIManager.put("TextField.selectionForeground", ink);
        UIManager.put("FormattedTextField.selectionBackground", ice);
        UIManager.put("FormattedTextField.selectionForeground", ink);
        UIManager.put("ComboBox.background", white);
        UIManager.put("ComboBox.foreground", ink);
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(Palette.ICE_SOFT));
        UIManager.put("ComboBox.selectionForeground", ink);
        UIManager.put("List.selectionBackground", new ColorUIResource(Palette.ICE_SOFT));
        UIManager.put("List.selectionForeground", ink);
        UIManager.put("ToolTip.background", new ColorUIResource(Palette.TEAL_DEEP));
        UIManager.put("ToolTip.foreground", white);
        UIManager.put("ToolTip.font", new FontUIResource(Typography.SMALL));
        UIManager.put("ToolTip.border", new BorderUIResource.EmptyBorderUIResource(6, 10, 6, 10));
        UIManager.put("PopupMenu.background", white);
        UIManager.put("PopupMenu.border", new BorderUIResource(BorderFactory.createLineBorder(Palette.LINE)));
        UIManager.put("ScrollPane.border", new BorderUIResource(BorderFactory.createEmptyBorder()));
        UIManager.put("CheckBox.background", white);
        UIManager.put("Button.disabledText", new ColorUIResource(Palette.MUTED));
    }
}
