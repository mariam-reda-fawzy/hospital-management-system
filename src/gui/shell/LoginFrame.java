package gui.shell;

import gui.AppContext;
import gui.Role;
import gui.Session;
import gui.components.AppButton;
import gui.components.BrandMark;
import gui.components.IconBadge;
import gui.components.TextInput;
import gui.components.Ui;
import gui.theme.Palette;
import gui.theme.Typography;
import auth.AuthService;
import gui.components.PasswordInput;

import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/** Sign-in screen: username and password, plus the role to work as (drives navigation). */
public class LoginFrame extends JFrame {

    private final AppContext ctx;
    private final List<RoleTile> tiles = new ArrayList<>();
    private final TextInput usernameField = new TextInput("Your staff username", "user");
    private final PasswordInput passwordField = new PasswordInput("Your password");
    private final JLabel usernameError = fieldError();
    private final JLabel passwordError = fieldError();
    private final JLabel errorLabel = Ui.label(" ", Typography.SMALL_BOLD, Palette.CORAL_DARK);
    private final AppButton signInButton = new AppButton("Sign in", "arrowRight", AppButton.Variant.PRIMARY);
    private final Timer lockTimer = new Timer(250, e -> updateLock());
    private final BrandPanel brand;
    private Role selectedRole = Role.ADMINISTRATOR;

    public LoginFrame(AppContext ctx) {
        super("Mediora · Sign in");
        this.ctx = ctx;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1120, 790);
        setMinimumSize(new Dimension(980, 760));
        setLocationRelativeTo(null);
        setIconImage(BrandMark.image(64));

        brand = new BrandPanel();
        brand.setPreferredSize(new Dimension(470, 10));
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Palette.WHITE);
        root.add(brand, BorderLayout.WEST);
        root.add(buildForm(), BorderLayout.CENTER);
        setContentPane(root);
    }

    private JComponent buildForm() {
        JPanel column = new JPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setOpaque(false);
        column.setPreferredSize(new Dimension(430, 700));

        JLabel title = Ui.label("Welcome back", Typography.font(Font.BOLD, 26), Palette.INK);
        JLabel sub = Ui.label("Sign in with your staff account and pick today's role.", Typography.BODY, Palette.MUTED);

        JLabel usernameLabel = Ui.label("USERNAME", Typography.TINY, Palette.MUTED);
        usernameLabel.setLabelFor(usernameField);
        usernameField.getAccessibleContext().setAccessibleName("Username");
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        usernameField.addActionListener(e -> passwordField.requestFocusInWindow());
        usernameField.onChange(() -> clearMessage(usernameError));

        JLabel passwordLabel = Ui.label("PASSWORD", Typography.TINY, Palette.MUTED);
        passwordLabel.setLabelFor(passwordField);
        passwordField.getAccessibleContext().setAccessibleName("Password");
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordField.addActionListener(e -> signIn());
        passwordField.onChange(() -> clearMessage(passwordError));

        JLabel roleLabel = Ui.label("WORK AS", Typography.TINY, Palette.MUTED);

        JPanel roles = Ui.transparent(new GridLayout(0, 1, 0, 6));
        for (Role role : Role.values()) {
            RoleTile tile = new RoleTile(role);
            tiles.add(tile);
            roles.add(tile);
        }
        tiles.get(0).setSelected(true);

        signInButton.setHorizontalTextPosition(AppButton.LEFT);
        signInButton.addActionListener(e -> signIn());
        JPanel buttonRow = Ui.transparent(new BorderLayout());
        buttonRow.add(signInButton, BorderLayout.CENTER);
        buttonRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JLabel foot = Ui.label("Your role decides which modules appear in the workspace.", Typography.SMALL, Palette.MUTED);

        for (JComponent c : new JComponent[]{title, sub, usernameLabel, usernameField, usernameError, passwordLabel,
                passwordField, passwordError, roleLabel, roles, errorLabel, buttonRow, foot}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        column.add(title);
        column.add(Ui.gap(0, 4));
        column.add(sub);
        column.add(Ui.gap(0, 22));
        column.add(usernameLabel);
        column.add(Ui.gap(0, 6));
        column.add(usernameField);
        column.add(Ui.gap(0, 4));
        column.add(usernameError);
        column.add(Ui.gap(0, 6));
        column.add(passwordLabel);
        column.add(Ui.gap(0, 6));
        column.add(passwordField);
        column.add(Ui.gap(0, 4));
        column.add(passwordError);
        column.add(Ui.gap(0, 8));
        column.add(roleLabel);
        column.add(Ui.gap(0, 6));
        column.add(roles);
        column.add(Ui.gap(0, 8));
        column.add(errorLabel);
        column.add(Ui.gap(0, 8));
        column.add(buttonRow);
        column.add(Ui.gap(0, 12));
        column.add(foot);

        JPanel holder = new JPanel(new GridBagLayout());
        holder.setBackground(Palette.WHITE);
        holder.add(column);
        SwingUtilities.invokeLater(() -> {
            usernameField.requestFocusInWindow();
            updateLock();
        });
        return holder;
    }

    private void select(Role role) {
        selectedRole = role;
        tiles.forEach(t -> t.setSelected(t.role == role));
    }

    private static JLabel fieldError() {
        JLabel label = Ui.label(" ", Typography.SMALL, Palette.CORAL_DARK);
        label.setIcon(null);
        return label;
    }

    private static void clearMessage(JLabel label) {
        label.setText(" ");
    }

    private void signIn() {
        AuthService auth = ctx.auth();
        if (auth.isLocked()) {
            updateLock();
            return;
        }
        String username = usernameField.getText();
        char[] password = passwordField.getPassword();
        try {
            // 1. Formats: each field gets its own message.
            String userProblem = AuthService.usernameProblem(username);
            String passProblem = AuthService.passwordProblem(new String(password));
            usernameError.setText(userProblem == null ? " " : userProblem);
            passwordError.setText(passProblem == null ? " " : passProblem);
            usernameField.setError(userProblem != null);
            passwordField.setError(passProblem != null);
            errorLabel.setText(" ");
            if (userProblem != null || passProblem != null) {
                (userProblem != null ? usernameField : passwordField).requestFocusInWindow();
                return;
            }

            // 2. Credentials.
            switch (auth.signIn(username, password)) {
                case SUCCESS -> {
                    MainFrame frame = new MainFrame(ctx, new Session(username, selectedRole));
                    frame.setVisible(true);
                    dispose();
                }
                case WRONG_CREDENTIALS -> {
                    int left = auth.attemptsLeft();
                    errorLabel.setText("Incorrect username or password. " + left + " attempt"
                            + (left == 1 ? "" : "s") + " left before a short lock.");
                    usernameField.setError(true);
                    passwordField.setError(true);
                    passwordField.setText("");
                    passwordField.requestFocusInWindow();
                }
                case LOCKED -> {
                    passwordField.setText("");
                    updateLock();
                }
            }
        } finally {
            java.util.Arrays.fill(password, '\0');
        }
    }

    /** Disables sign-in while the account is locked and shows a countdown. */
    private void updateLock() {
        AuthService auth = ctx.auth();
        boolean locked = auth.isLocked();
        signInButton.setEnabled(!locked);
        usernameField.setEnabled(!locked);
        passwordField.setEnabled(!locked);
        if (locked) {
            errorLabel.setText("Too many wrong attempts. Try again in " + auth.secondsLeft() + " s.");
            if (!lockTimer.isRunning()) {
                lockTimer.start();
            }
        } else {
            lockTimer.stop();
            if (errorLabel.getText().startsWith("Too many")) {
                errorLabel.setText(" ");
                passwordField.requestFocusInWindow();
            }
        }
    }

    @Override
    public void dispose() {
        brand.stop();
        lockTimer.stop();
        super.dispose();
    }

    /** Selectable card describing a role. */
    private final class RoleTile extends JPanel {
        private final Role role;
        private boolean selected;
        private boolean hover;

        RoleTile(Role role) {
            super(new BorderLayout(12, 0));
            this.role = role;
            setOpaque(false);
            setBorder(new EmptyBorder(6, 12, 6, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFocusable(true);
            getAccessibleContext().setAccessibleName(role.label() + " role");
            add(new IconBadge(role.icon(), 32, Palette.ICE_SOFT, Palette.TEAL, false), BorderLayout.WEST);
            add(Ui.vstack(0, Ui.label(role.label(), Typography.BODY_BOLD, Palette.INK),
                    Ui.label(role.description(), Typography.SMALL, Palette.MUTED)), BorderLayout.CENTER);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    select(role);
                    requestFocusInWindow();
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
            addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_SPACE || e.getKeyCode() == KeyEvent.VK_ENTER) {
                        select(role);
                    }
                }
            });
            addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(java.awt.event.FocusEvent e) {
                    repaint();
                }
            });
        }

        void setSelected(boolean selected) {
            this.selected = selected;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D.Float shape = new RoundRectangle2D.Float(1, 1, getWidth() - 3, getHeight() - 3, 16, 16);
            g2.setColor(selected ? Palette.ICE_SOFT : hover ? Palette.CANVAS : Palette.WHITE);
            g2.fill(shape);
            g2.setStroke(new BasicStroke(selected || isFocusOwner() ? 1.6f : 1f));
            g2.setColor(selected || isFocusOwner() ? Palette.TEAL : Palette.LINE);
            g2.draw(shape);
            // radio indicator
            int r = 18;
            float x = getWidth() - r - 16;
            float y = (getHeight() - r) / 2f;
            g2.setStroke(new BasicStroke(1.6f));
            g2.setColor(selected ? Palette.TEAL : Palette.LINE);
            g2.draw(new Ellipse2D.Float(x, y, r, r));
            if (selected) {
                g2.fill(new Ellipse2D.Float(x + 5, y + 5, r - 10, r - 10));
            }
            g2.dispose();
        }
    }

    /** Left brand panel with an animated heartbeat line. */
    private final class BrandPanel extends JPanel {
        private final Timer timer;
        private float offset;

        BrandPanel() {
            super(new BorderLayout());
            setBorder(new EmptyBorder(44, 44, 44, 44));
            JPanel top = Ui.hstack(12, new BrandMark(44),
                    Ui.vstack(0, Ui.label("Mediora", Typography.font(Font.BOLD, 22), Palette.WHITE),
                            Ui.label("Smart hospital suite", Typography.SMALL, Palette.ICE)));
            JPanel topHolder = Ui.transparent(new BorderLayout());
            topHolder.add(top, BorderLayout.WEST);

            JLabel headline = Ui.label("<html>Care,<br>connected.</html>", Typography.font(Font.BOLD, 40), Palette.WHITE);
            JLabel copy = Ui.label(Ui.wrap("One calm workspace for patients, doctors, pharmacy and billing.", 330),
                    Typography.BODY, Palette.alpha(Palette.WHITE, 220));
            JLabel stats = Ui.label(ctx.patients().getPatientCount() + " patients  ·  "
                    + ctx.doctors().getDoctorCount() + " doctors  ·  "
                    + ctx.medications().findAll().size() + " medications on record", Typography.SMALL_BOLD, Palette.ICE);

            add(topHolder, BorderLayout.NORTH);
            add(Ui.vstack(12, headline, copy, stats), BorderLayout.SOUTH);

            timer = new Timer(30, e -> {
                offset += 3.5f;
                repaint();
            });
            timer.start();
        }

        void stop() {
            timer.stop();
        }

        private double ecg(double p) {
            if (p > 96 && p < 112) {
                return -10 * Math.sin((p - 96) / 16 * Math.PI);
            }
            if (p >= 124 && p < 130) {
                return (p - 124) * 1.5;
            }
            if (p >= 130 && p < 138) {
                return 9 - (p - 130) * 7;
            }
            if (p >= 138 && p < 146) {
                return -47 + (p - 138) * 8.5;
            }
            if (p >= 146 && p < 152) {
                return 21 - (p - 146) * 3.5;
            }
            if (p > 172 && p < 204) {
                return -13 * Math.sin((p - 172) / 32 * Math.PI);
            }
            return 0;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, Palette.TEAL, w, h, Palette.TEAL_DEEP));
            g2.fillRect(0, 0, w, h);

            g2.setColor(Palette.alpha(Palette.CORAL, 170));
            g2.fill(new Ellipse2D.Float(w - 170, -60, 260, 260));
            g2.setColor(Palette.alpha(Palette.BLUSH, 60));
            g2.fill(new Ellipse2D.Float(-120, h - 300, 360, 360));
            g2.setColor(Palette.alpha(Palette.ICE, 70));
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new Ellipse2D.Float(w - 250, h * 0.28f, 190, 190));

            float base = h * 0.46f;
            float head = w * 0.7f;
            double period = 240;
            Path2D.Float trail = new Path2D.Float();
            Path2D.Float rest = new Path2D.Float();
            for (int x = 0; x <= w; x += 2) {
                double phase = ((x + offset) % period + period) % period;
                float y = (float) (base + ecg(phase));
                Path2D.Float p = x <= head ? trail : rest;
                if (p.getCurrentPoint() == null) {
                    p.moveTo(x, y);
                } else {
                    p.lineTo(x, y);
                }
                if (x <= head && x + 2 > head) {
                    rest.moveTo(x, y);
                }
            }
            g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setPaint(new GradientPaint(0, 0, Palette.alpha(Palette.WHITE, 0), head, 0, Palette.alpha(Palette.WHITE, 235)));
            g2.draw(trail);
            g2.setColor(Palette.alpha(Palette.WHITE, 40));
            g2.draw(rest);
            double headPhase = ((head + offset) % period + period) % period;
            float hy = (float) (base + ecg(headPhase));
            g2.setColor(Palette.alpha(Palette.WHITE, 70));
            g2.fill(new Ellipse2D.Float(head - 10, hy - 10, 20, 20));
            g2.setColor(Palette.WHITE);
            g2.fill(new Ellipse2D.Float(head - 4, hy - 4, 8, 8));
            g2.dispose();
        }
    }
}
