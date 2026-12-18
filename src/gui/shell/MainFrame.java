package gui.shell;

import gui.ActivityFeed;
import gui.AppContext;
import gui.NavItem;
import gui.Session;
import gui.Shell;
import gui.components.BrandMark;
import gui.components.Toaster;
import gui.dialogs.ConfirmDialog;
import gui.screens.AppointmentsScreen;
import gui.screens.BillingScreen;
import gui.screens.DashboardScreen;
import gui.screens.DoctorsScreen;
import gui.screens.PatientsScreen;
import gui.screens.PharmacyScreen;
import gui.screens.ConsultationsScreen;
import gui.screens.QueueScreen;
import gui.screens.ReportsScreen;
import gui.screens.ScreenPanel;
import gui.theme.Palette;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.geom.Ellipse2D;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

/** The application window: navigation rail, top bar and the module screens. */
public class MainFrame extends JFrame implements Shell {

    private final AppContext ctx;
    private final Session session;
    private final Toaster toaster;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<NavItem, ScreenPanel> screens = new EnumMap<>(NavItem.class);
    private final NavRail rail;
    private final TopBar topBar;
    private final Consumer<ActivityFeed.Entry> feedListener;

    public MainFrame(AppContext ctx, Session session) {
        super("Mediora · Hospital Suite");
        this.ctx = ctx;
        this.session = session;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1400, 880);
        setMinimumSize(new Dimension(1200, 740));
        setLocationRelativeTo(null);
        setIconImage(BrandMark.image(64));

        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Palette.alpha(Palette.ICE, 70));
                g2.fill(new Ellipse2D.Float(getWidth() - 360, -220, 520, 420));
                g2.setColor(Palette.alpha(Palette.BLUSH, 90));
                g2.fill(new Ellipse2D.Float(getWidth() - 140, getHeight() - 160, 320, 320));
                g2.dispose();
            }
        };
        root.setBackground(Palette.CANVAS);

        rail = new NavRail(session, this::navigate, this::logout);
        topBar = new TopBar(ctx.activity());
        content.setOpaque(false);
        JPanel main = new JPanel(new BorderLayout());
        main.setOpaque(false);
        main.add(topBar, BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);
        root.add(rail, BorderLayout.WEST);
        root.add(main, BorderLayout.CENTER);
        setContentPane(root);

        toaster = new Toaster(getRootPane());

        for (NavItem item : NavItem.values()) {
            if (session.role().canAccess(item)) {
                ScreenPanel screen = createScreen(item);
                screens.put(item, screen);
                content.add(screen, item.name());
            }
        }

        feedListener = entry -> {
            topBar.notifyNew();
            if (entry.kind() == ActivityFeed.Kind.WARNING || entry.kind() == ActivityFeed.Kind.DANGER) {
                toaster.show(entry.title(), entry.detail(),
                        entry.kind() == ActivityFeed.Kind.DANGER ? Toaster.Tone.ERROR : Toaster.Tone.WARNING);
            }
        };
        ctx.activity().addListener(feedListener);

        navigate(NavItem.DASHBOARD);
    }

    private ScreenPanel createScreen(NavItem item) {
        return switch (item) {
            case DASHBOARD -> new DashboardScreen(this);
            case PATIENTS -> new PatientsScreen(this);
            case DOCTORS -> new DoctorsScreen(this);
            case APPOINTMENTS -> new AppointmentsScreen(this);
            case QUEUE -> new QueueScreen(this);
            case CONSULTATIONS -> new ConsultationsScreen(this);
            case PHARMACY -> new PharmacyScreen(this);
            case BILLING -> new BillingScreen(this);
            case REPORTS -> new ReportsScreen(this);
        };
    }

    @Override
    public void navigate(NavItem item) {
        ScreenPanel screen = screens.get(item);
        if (screen == null) {
            toaster.error("Not available", "Your role doesn't include " + item.label() + ".");
            return;
        }
        screen.refresh();
        cards.show(content, item.name());
        rail.select(item);
        topBar.setScreen(screen.title(), screen.subtitle());
    }

    @Override
    public void openConsultation(String consultationId) {
        if (screens.get(NavItem.CONSULTATIONS) instanceof ConsultationsScreen consultations) {
            consultations.focus(consultationId);
        }
        navigate(NavItem.CONSULTATIONS);
    }

    private void logout() {
        if (ConfirmDialog.ask(this, "Sign out?", "You'll return to the sign-in screen. Data entered in this "
                + "session stays available.", "Sign out", false)) {
            ctx.activity().removeListener(feedListener);
            dispose();
            new LoginFrame(ctx).setVisible(true);
        }
    }

    @Override
    public AppContext context() {
        return ctx;
    }

    @Override
    public Session session() {
        return session;
    }

    @Override
    public Toaster toaster() {
        return toaster;
    }

    @Override
    public Window window() {
        return this;
    }
}
