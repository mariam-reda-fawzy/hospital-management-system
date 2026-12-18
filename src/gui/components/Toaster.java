package gui.components;

import gui.theme.Palette;
import gui.theme.Typography;

import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JRootPane;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/** Non-blocking notifications that slide in at the top-right corner of a window. */
public final class Toaster {

    public enum Tone {
        SUCCESS(Palette.TEAL, "check"),
        INFO(Palette.TEAL_DEEP, "info"),
        WARNING(Palette.CORAL, "alert"),
        ERROR(Palette.CORAL_DARK, "x");

        private final Color color;
        private final String icon;

        Tone(Color color, String icon) {
            this.color = color;
            this.icon = icon;
        }
    }

    private static final int WIDTH = 350;

    private final JLayeredPane layer;
    private final List<Toast> toasts = new ArrayList<>();

    public Toaster(JRootPane root) {
        this.layer = root.getLayeredPane();
        layer.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                layoutToasts();
            }
        });
    }

    public void success(String title, String message) {
        show(title, message, Tone.SUCCESS);
    }

    public void info(String title, String message) {
        show(title, message, Tone.INFO);
    }

    public void error(String title, String message) {
        show(title, message, Tone.ERROR);
    }

    public void show(String title, String message, Tone tone) {
        Toast toast = new Toast(title, message == null ? "" : message, tone);
        toasts.add(0, toast);
        layer.add(toast, JLayeredPane.POPUP_LAYER);
        while (toasts.size() > 4) {
            Toast oldest = toasts.remove(toasts.size() - 1);
            layer.remove(oldest);
        }
        layoutToasts();
        toast.fade(true, null);
        Timer life = new Timer(4200, e -> dismiss(toast));
        life.setRepeats(false);
        life.start();
    }

    private void dismiss(Toast toast) {
        if (!toasts.contains(toast)) {
            return;
        }
        toast.fade(false, () -> {
            toasts.remove(toast);
            layer.remove(toast);
            layoutToasts();
        });
    }

    private void layoutToasts() {
        int y = 84;
        for (Toast toast : toasts) {
            toast.setBounds(layer.getWidth() - WIDTH - 28, y, WIDTH, toast.height);
            y += toast.height + 10;
        }
        layer.revalidate();
        layer.repaint();
    }

    private final class Toast extends JComponent {
        private final String title;
        private final List<String> lines;
        private final Tone tone;
        private final int height;
        private float alpha;

        @Override
        public javax.accessibility.AccessibleContext getAccessibleContext() {
            if (accessibleContext == null) {
                accessibleContext = new AccessibleJComponent() {
                    @Override
                    public javax.accessibility.AccessibleRole getAccessibleRole() {
                        return javax.accessibility.AccessibleRole.ALERT;
                    }
                };
            }
            return accessibleContext;
        }

        Toast(String title, String message, Tone tone) {
            this.title = title;
            this.tone = tone;
            FontMetrics fm = getFontMetrics(Typography.SMALL);
            this.lines = wrap(message, fm, WIDTH - 82, 3);
            this.height = 46 + lines.size() * 17;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText("Click to dismiss");
            getAccessibleContext().setAccessibleName(title + ". " + message);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    dismiss(Toast.this);
                }
            });
        }

        void fade(boolean in, Runnable done) {
            Timer anim = new Timer(15, null);
            anim.addActionListener(e -> {
                alpha = in ? Math.min(1f, alpha + 0.1f) : Math.max(0f, alpha - 0.1f);
                repaint();
                if ((in && alpha >= 1f) || (!in && alpha <= 0f)) {
                    anim.stop();
                    if (done != null) {
                        done.run();
                    }
                }
            });
            anim.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            int w = getWidth();
            int h = getHeight();
            for (int i = 4; i >= 1; i--) {
                g2.setColor(new Color(13, 71, 86, 10));
                g2.fill(new RoundRectangle2D.Float(4 - i, 4 - i + 2, w - 8 + 2f * i, h - 8 + 2f * i - 2, 18 + i, 18 + i));
            }
            g2.setColor(Palette.WHITE);
            g2.fill(new RoundRectangle2D.Float(4, 4, w - 9, h - 9, 18, 18));
            g2.setColor(tone.color);
            g2.fill(new RoundRectangle2D.Float(4, 4, 5, h - 9, 5, 5));

            g2.setColor(Palette.mix(tone.color, Palette.WHITE, 0.85));
            g2.fill(new Ellipse2D.Float(20, 16, 30, 30));
            Icon icon = Icons.get(tone.icon, 16, tone.color);
            icon.paintIcon(this, g2, 27, 23);

            g2.setFont(Typography.BODY_BOLD);
            g2.setColor(Palette.INK);
            g2.drawString(title, 62, 30);
            g2.setFont(Typography.SMALL);
            g2.setColor(Palette.MUTED);
            int y = 48;
            for (String line : lines) {
                g2.drawString(line, 62, y);
                y += 17;
            }
            g2.dispose();
        }
    }

    static List<String> wrap(String text, FontMetrics fm, int width, int maxLines) {
        List<String> lines = new ArrayList<>();
        if (text.isBlank()) {
            return lines;
        }
        StringBuilder line = new StringBuilder();
        for (String word : text.split("\\s+")) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (fm.stringWidth(candidate) > width && line.length() > 0) {
                lines.add(line.toString());
                line = new StringBuilder(word);
                if (lines.size() == maxLines) {
                    break;
                }
            } else {
                line = new StringBuilder(candidate);
            }
        }
        if (lines.size() < maxLines && line.length() > 0) {
            lines.add(line.toString());
        } else if (lines.size() == maxLines) {
            String last = lines.get(maxLines - 1);
            lines.set(maxLines - 1, BarChart.ellipsize(last + " …", fm, width));
        }
        return lines;
    }
}
