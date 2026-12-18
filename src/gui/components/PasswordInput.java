package gui.components;

import gui.theme.Palette;
import gui.theme.Typography;

import javax.swing.Icon;
import javax.swing.JPasswordField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BasicStroke;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/** Rounded password field matching {@link TextInput}, with a lock icon and a show/hide toggle. */
public class PasswordInput extends JPasswordField {

    private static final int TOGGLE_W = 38;
    private static final char BULLET = '\u2022';

    private final String placeholder;
    private final Icon lock = Icons.get("lock", 16, Palette.MUTED);
    private boolean error;
    private boolean revealed;

    public PasswordInput(String placeholder) {
        this.placeholder = placeholder;
        setOpaque(false);
        setFont(Typography.BODY);
        setForeground(Palette.INK);
        setCaretColor(Palette.TEAL_DARK);
        setSelectionColor(Palette.ICE);
        setSelectedTextColor(Palette.INK);
        setEchoChar(BULLET);
        setBorder(new EmptyBorder(9, 36, 9, TOGGLE_W));
        getAccessibleContext().setAccessibleDescription(placeholder);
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
        MouseAdapter toggle = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                setCursor(overToggle(e) ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                        : Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (overToggle(e)) {
                    setRevealed(!revealed);
                    e.consume();
                }
            }
        };
        addMouseListener(toggle);
        addMouseMotionListener(toggle);
        onChange(() -> setError(false));
    }

    private boolean overToggle(MouseEvent e) {
        return e.getX() >= getWidth() - TOGGLE_W;
    }

    public void setRevealed(boolean revealed) {
        this.revealed = revealed;
        setEchoChar(revealed ? (char) 0 : BULLET);
        setToolTipText(revealed ? "Hide password" : "Show password");
        repaint();
    }

    public void setError(boolean error) {
        if (this.error != error) {
            this.error = error;
            repaint();
        }
    }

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
        lock.paintIcon(this, g3, 12, (h - lock.getIconHeight()) / 2);
        Icon eye = Icons.get(revealed ? "eyeOff" : "eye", 17, focus ? Palette.TEAL : Palette.MUTED);
        eye.paintIcon(this, g3, w - TOGGLE_W + 10, (h - eye.getIconHeight()) / 2);
        if (getPassword().length == 0 && placeholder != null) {
            g3.setFont(getFont());
            g3.setColor(Palette.alpha(Palette.MUTED, 170));
            FontMetrics fm = g3.getFontMetrics();
            g3.drawString(placeholder, getInsets().left, (h - fm.getHeight()) / 2 + fm.getAscent());
        }
        g3.dispose();
    }
}
