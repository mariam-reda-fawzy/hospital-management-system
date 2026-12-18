package gui.dialogs;

import gui.components.AppButton;
import gui.components.IconBadge;
import gui.components.Icons;
import gui.components.RoundedPanel;
import gui.components.Ui;
import gui.theme.Palette;
import gui.theme.Typography;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.RootPaneContainer;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Template for every modal form: header, body, inline error banner and
 * footer buttons. Subclasses fill the body and override {@link #onSubmit()}.
 */
public abstract class BaseDialog extends JDialog {

    protected final JPanel body = Ui.transparent(new BorderLayout());
    protected final AppButton primary;
    protected final AppButton cancel = new AppButton("Cancel", AppButton.Variant.GHOST);
    private final RoundedPanel errorBanner;
    private final JLabel errorLabel = Ui.label("", Typography.SMALL_BOLD, Palette.CORAL_DARK);
    private boolean confirmed;

    protected BaseDialog(Window owner, String title, String subtitle, String icon, String primaryText) {
        super(owner, ModalityType.APPLICATION_MODAL);
        setUndecorated(true);
        setTitle(title);
        primary = new AppButton(primaryText, AppButton.Variant.PRIMARY);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Palette.WHITE);
        root.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Palette.ICE),
                new MatteBorder(4, 0, 0, 0, Palette.TEAL)));

        // Header ---------------------------------------------------------
        JPanel header = Ui.transparent(new BorderLayout(14, 0));
        header.setBorder(new EmptyBorder(20, 24, 14, 18));
        header.add(new IconBadge(icon, 42, Palette.ICE_SOFT, Palette.TEAL, false), BorderLayout.WEST);
        header.add(Ui.vstack(2,
                Ui.label(title, Typography.H1, Palette.INK),
                Ui.label(subtitle == null ? " " : subtitle, Typography.SMALL, Palette.MUTED)), BorderLayout.CENTER);
        AppButton close = new AppButton("", "x", AppButton.Variant.GHOST).iconOnly("Close");
        close.setIcon(Icons.get("x", 16, Palette.MUTED));
        close.addActionListener(e -> dispose());
        JPanel closeHolder = Ui.transparent(new BorderLayout());
        closeHolder.add(close, BorderLayout.NORTH);
        header.add(closeHolder, BorderLayout.EAST);
        enableDragging(header);

        // Body + error banner ---------------------------------------------
        body.setBorder(new EmptyBorder(6, 24, 4, 24));
        errorBanner = new RoundedPanel(new BorderLayout(10, 0), Palette.BLUSH_SOFT, 14)
                .withStroke(Palette.BLUSH)
                .padding(10, 12, 10, 12);
        JLabel alert = new JLabel(Icons.get("alert", 16, Palette.CORAL_DARK));
        alert.setVerticalAlignment(JLabel.TOP);
        errorBanner.add(alert, BorderLayout.WEST);
        errorBanner.add(errorLabel, BorderLayout.CENTER);
        errorBanner.setVisible(false);
        JPanel bannerHolder = Ui.transparent(new BorderLayout());
        bannerHolder.setBorder(new EmptyBorder(0, 24, 6, 24));
        bannerHolder.add(errorBanner);

        JPanel center = Ui.transparent(new BorderLayout());
        center.add(body, BorderLayout.CENTER);
        center.add(bannerHolder, BorderLayout.SOUTH);

        // Footer -----------------------------------------------------------
        JPanel footer = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 0, 0, 0, Palette.LINE), new EmptyBorder(14, 24, 18, 24)));
        footer.add(cancel);
        footer.add(primary);

        root.add(header, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);

        cancel.addActionListener(e -> dispose());
        primary.addActionListener(e -> submit());
        getRootPane().setDefaultButton(primary);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    /** Validates and performs the action. Return true to close the dialog. */
    protected abstract boolean onSubmit();

    /** Listeners told after any dialog successfully applies its change (used for autosave). */
    private static final java.util.List<Runnable> COMMIT_LISTENERS = new java.util.ArrayList<>();

    public static void addCommitListener(Runnable listener) {
        COMMIT_LISTENERS.add(listener);
    }

    private void submit() {
        try {
            if (onSubmit()) {
                confirmed = true;
                COMMIT_LISTENERS.forEach(Runnable::run);
                dispose();
            }
        } catch (IllegalArgumentException | IllegalStateException
                 | Appointment.exception.AppointmentException | java.util.NoSuchElementException ex) {
            // Backend validation failures arrive as exceptions; show them inline.
            showError(ex.getMessage() == null ? "Something went wrong." : ex.getMessage());
        }
    }

    protected void showError(String message) {
        errorLabel.setText(Ui.wrap(message, 400));
        errorBanner.setVisible(true);
        pack();
    }

    protected void showErrors(List<String> problems) {
        StringBuilder sb = new StringBuilder("<html>");
        for (String p : problems) {
            sb.append("• ").append(Ui.escape(p)).append("<br>");
        }
        errorLabel.setText(sb.append("</html>").toString());
        errorBanner.setVisible(true);
        pack();
    }

    protected void clearError() {
        errorBanner.setVisible(false);
    }

    /** Shows the dialog over a dimmed owner window; returns true if the user confirmed. */
    public boolean showDialog() {
        pack();
        Dimension size = getSize();
        setSize(Math.max(size.width, 460), size.height);
        setLocationRelativeTo(getOwner());
        Window owner = getOwner();
        if (owner instanceof RootPaneContainer container) {
            Component previous = container.getGlassPane();
            JComponent scrim = new JComponent() {
                @Override
                protected void paintComponent(Graphics g) {
                    g.setColor(Palette.alpha(Palette.TEAL_DEEP, 90));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            };
            container.setGlassPane(scrim);
            scrim.setVisible(true);
            try {
                setVisible(true);
            } finally {
                scrim.setVisible(false);
                container.setGlassPane(previous);
            }
        } else {
            setVisible(true);
        }
        return confirmed;
    }

    private void enableDragging(JComponent handle) {
        MouseAdapter drag = new MouseAdapter() {
            private Point start;

            @Override
            public void mousePressed(MouseEvent e) {
                start = e.getPoint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (start != null) {
                    Point loc = getLocation();
                    setLocation(loc.x + e.getX() - start.x, loc.y + e.getY() - start.y);
                }
            }
        };
        handle.addMouseListener(drag);
        handle.addMouseMotionListener(drag);
    }
}
