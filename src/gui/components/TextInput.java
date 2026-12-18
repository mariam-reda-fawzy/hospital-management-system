package gui.components;

import gui.theme.Palette;
import gui.theme.Typography;

import javax.swing.Icon;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;

/** Rounded text field with placeholder text, optional leading icon and an error state. */
public class TextInput extends JTextField {

    private final String placeholder;
    private final Icon leading;
    private boolean error;

    public TextInput(String placeholder) {
        this(placeholder, null);
    }

    public TextInput(String placeholder, String iconName) {
        this.placeholder = placeholder;
        this.leading = iconName == null ? null : Icons.get(iconName, 16, Palette.MUTED);
        setOpaque(false);
        setFont(Typography.BODY);
        setForeground(Palette.INK);
        setCaretColor(Palette.TEAL_DARK);
        setSelectionColor(Palette.ICE);
        setSelectedTextColor(Palette.INK);
        setBorder(new EmptyBorder(9, leading != null ? 36 : 12, 9, 12));
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
        if (placeholder != null) {
            getAccessibleContext().setAccessibleDescription(placeholder);
        }
        onChange(() -> setError(false));
    }

    public void setError(boolean error) {
        if (this.error != error) {
            this.error = error;
            repaint();
        }
    }

    /** Runs the callback whenever the text changes. */
    public void onChange(Runnable callback) {
        getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                callback.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                callback.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                callback.run();
            }
        });
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, Math.max(d.height, 38));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g2.setColor(isEnabled() ? Palette.WHITE : Palette.CANVAS);
        g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 12, 12));
        boolean focus = isFocusOwner();
        g2.setColor(error ? Palette.CORAL : focus ? Palette.TEAL : Palette.LINE);
        g2.setStroke(new BasicStroke(error || focus ? 1.6f : 1f));
        g2.draw(new RoundRectangle2D.Float(0.8f, 0.8f, w - 2.6f, h - 2.6f, 12, 12));
        g2.dispose();

        super.paintComponent(g);

        Graphics2D g3 = (Graphics2D) g.create();
        g3.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (leading != null) {
            leading.paintIcon(this, g3, 12, (h - leading.getIconHeight()) / 2);
        }
        if (getText().isEmpty() && placeholder != null) {
            g3.setFont(getFont());
            g3.setColor(Palette.alpha(Palette.MUTED, 170));
            FontMetrics fm = g3.getFontMetrics();
            g3.drawString(placeholder, getInsets().left, (h - fm.getHeight()) / 2 + fm.getAscent());
        }
        g3.dispose();
    }
}
