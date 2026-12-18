package gui.screens;

import Appointment.model.Appointment;
import Appointment.model.QueueStatus;
import gui.NavItem;
import gui.Shell;
import gui.components.ActivityList;
import gui.components.AppButton;
import gui.components.BarChart;
import gui.components.Card;
import gui.components.DonutChart;
import gui.components.EmptyState;
import gui.components.Formats;
import gui.components.MeterBar;
import gui.components.RoundedPanel;
import gui.components.Scroll;
import gui.components.ScrollablePanel;
import gui.components.StatCard;
import gui.components.Ui;
import gui.theme.Palette;
import gui.theme.Typography;
import model.billing.Invoice;
import model.billing.InvoiceStatus;
import model.pharmacy.Medication;
import people.Department;
import people.Doctor;

import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** Overview of the whole hospital, built from live backend data. */
public class DashboardScreen extends ScreenPanel {

    private final JLabel greeting = Ui.label("", Typography.DISPLAY, Palette.WHITE);
    private final JLabel dateLine = Ui.label("", Typography.SMALL_BOLD, Palette.ICE);
    private final JLabel summary = Ui.label("", Typography.BODY, Palette.alpha(Palette.WHITE, 230));

    private final StatCard patientsCard = new StatCard("Registered patients", "users", Palette.TEAL);
    private final StatCard doctorsCard = new StatCard("Doctors on staff", "stethoscope", Palette.TEAL_DEEP);
    private final StatCard stockCard = new StatCard("Stock alerts", "pill", Palette.CORAL);
    private final StatCard revenueCard = new StatCard("Revenue collected", "cash", Palette.CORAL_DARK);

    private final BarChart departmentChart = new BarChart();
    private final DonutChart invoiceChart = new DonutChart();
    private final ActivityList activity = new ActivityList();
    private final JPanel watchlist = new JPanel();
    private final JPanel schedule = new JPanel();

    public DashboardScreen(Shell shell) {
        super(shell);
        ScrollablePanel page = new ScrollablePanel(new GridBagLayout());

        JPanel stats = Ui.transparent(new GridLayout(1, 4, 14, 0));
        stats.add(patientsCard);
        stats.add(doctorsCard);
        stats.add(stockCard);
        stats.add(revenueCard);

        departmentChart.setEmptyText("Add doctors to see the team breakdown");
        Card deptCard = new Card("Team by department", "Active doctors in each department").body(departmentChart);
        Card invoiceCard = new Card("Invoice health", "Invoices by payment state").body(invoiceChart);

        watchlist.setLayout(new BoxLayout(watchlist, BoxLayout.Y_AXIS));
        watchlist.setOpaque(false);
        Card activityCard = new Card("Recent activity", "Live feed from across the hospital").body(Scroll.of(activity));
        Card watchCard = new Card("Stock watchlist", "At or below reorder level").body(Scroll.of(watchlist));
        schedule.setLayout(new BoxLayout(schedule, BoxLayout.Y_AXIS));
        schedule.setOpaque(false);
        Card scheduleCard = new Card("Today's appointments", "In order of time").body(Scroll.of(schedule));

        Dimension lower = new Dimension(10, 330);
        activityCard.setPreferredSize(lower);
        watchCard.setPreferredSize(lower);
        scheduleCard.setPreferredSize(lower);
        deptCard.setPreferredSize(new Dimension(10, 300));
        invoiceCard.setPreferredSize(new Dimension(10, 300));

        place(page, hero(), 0, 0, 3, 1, 0);
        place(page, stats, 0, 1, 3, 1, 0);
        place(page, deptCard, 0, 2, 2, 0.62, 0);
        place(page, invoiceCard, 2, 2, 1, 0.38, 0);
        place(page, activityCard, 0, 3, 1, 0.34, 0);
        place(page, watchCard, 1, 3, 1, 0.33, 0);
        place(page, scheduleCard, 2, 3, 1, 0.33, 0);
        GridBagConstraints filler = new GridBagConstraints();
        filler.gridy = 4;
        filler.weighty = 1;
        page.add(Ui.transparent(new BorderLayout()), filler);

        add(Scroll.of(page), BorderLayout.CENTER);
        shell.context().activity().addListener(e -> {
            if (isShowing()) {
                activity.setEntries(ctx.activity().recent(12));
            }
        });
    }

    private static void place(JPanel page, JComponent c, int x, int y, int w, double weightX, double weightY) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = x;
        g.gridy = y;
        g.gridwidth = w;
        g.weightx = weightX == 0 ? 1 : weightX;
        g.weighty = weightY;
        g.fill = GridBagConstraints.BOTH;
        g.insets = new Insets(0, 0, 16, x + w >= 3 ? 0 : 16);
        page.add(c, g);
    }

    private JComponent hero() {
        RoundedPanel hero = new RoundedPanel(new BorderLayout(20, 0), Palette.TEAL, 26) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.clip(bodyShape());
                int w = getWidth();
                int h = getHeight();
                g2.setColor(Palette.alpha(Palette.CORAL, 150));
                g2.fill(new Ellipse2D.Float(w - 190, -70, 230, 230));
                g2.setColor(Palette.alpha(Palette.WHITE, 26));
                g2.fill(new Ellipse2D.Float(w - 330, h - 70, 200, 200));
                g2.setColor(Palette.alpha(Palette.ICE, 60));
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new Ellipse2D.Float(w - 120, h - 90, 150, 150));
                // ECG trace
                Path2D.Float ecg = new Path2D.Float();
                float base = h * 0.62f;
                float x0 = w * 0.38f;
                ecg.moveTo(x0, base);
                ecg.lineTo(x0 + 90, base);
                ecg.lineTo(x0 + 104, base - 12);
                ecg.lineTo(x0 + 116, base);
                ecg.lineTo(x0 + 130, base);
                ecg.lineTo(x0 + 138, base + 10);
                ecg.lineTo(x0 + 150, base - 46);
                ecg.lineTo(x0 + 162, base + 18);
                ecg.lineTo(x0 + 172, base);
                ecg.lineTo(x0 + 210, base);
                ecg.lineTo(x0 + 226, base - 12);
                ecg.lineTo(x0 + 242, base);
                ecg.lineTo(w, base);
                g2.setColor(Palette.alpha(Palette.WHITE, 70));
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(ecg);
                g2.dispose();
            }
        };
        hero.withGradient(Palette.TEAL_DEEP).withShadow().padding(26, 30, 26, 30);

        JPanel text = Ui.vstack(6, dateLine, greeting, summary);
        hero.add(text, BorderLayout.CENTER);

        JPanel actions = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        int count = 0;
        for (NavItem item : NavItem.values()) {
            if (item != NavItem.DASHBOARD && item.connected() && shell.session().role().canAccess(item) && count < 3) {
                AppButton b = new AppButton(item.label(), item.icon(), AppButton.Variant.ON_DARK);
                b.addActionListener(e -> shell.navigate(item));
                actions.add(b);
                count++;
            }
        }
        JPanel actionHolder = Ui.transparent(new GridBagLayout());
        actionHolder.add(actions);
        hero.add(actionHolder, BorderLayout.EAST);
        return hero;
    }

    @Override
    public String title() {
        return "Dashboard";
    }

    @Override
    public String subtitle() {
        return "Hospital operations at a glance";
    }

    @Override
    public void refresh() {
        int hour = LocalTime.now().getHour();
        String part = hour < 12 ? "Good morning" : hour < 17 ? "Good afternoon" : "Good evening";
        greeting.setText(part + ", " + Formats.firstName(shell.session().userName()));
        dateLine.setText(Formats.LONG_DATE.format(LocalDate.now()).toUpperCase()
                + "   ·   " + shell.session().role().label().toUpperCase() + " WORKSPACE");

        List<Medication> low = ctx.pharmacy().getLowStockMedications();
        List<Invoice> invoices = ctx.billing().getAllInvoices();
        long open = invoices.stream().filter(i -> i.getStatus() != InvoiceStatus.PAID).count();
        List<Appointment> today = ctx.appointments().getAppointments().stream()
                .filter(a -> a.getDate().equals(LocalDate.now()))
                .sorted(java.util.Comparator.comparing(Appointment::getStartTime)).toList();
        long waiting = ctx.appointments().getQueue().stream()
                .filter(t -> t.getQueueStatus() == QueueStatus.WAITING).count();
        summary.setText(today.size() + " appointment" + (today.size() == 1 ? "" : "s") + " today  ·  "
                + waiting + " waiting in the queue  ·  "
                + low.size() + " medication" + (low.size() == 1 ? " needs" : "s need") + " restocking  ·  "
                + open + " unpaid invoice" + (open == 1 ? "" : "s"));
        refreshSchedule(today);

        // Stat cards -------------------------------------------------------
        patientsCard.setValue(String.valueOf(ctx.patients().getPatientCount()));
        patientsCard.setCaption("in the patient directory");
        List<Doctor> doctors = ctx.doctors().getAllDoctors();
        long active = doctors.stream().filter(Doctor::isActive).count();
        doctorsCard.setValue(active + " active");
        doctorsCard.setCaption(doctors.size() + " total across " + ctx.departments().getDepartmentCount() + " departments");
        stockCard.setValue(String.valueOf(low.size()));
        stockCard.setCaption(low.isEmpty() ? "everything is well stocked" : "medications need reordering");
        revenueCard.setValue(Formats.moneyShort(ctx.reports().getTotalPaymentsReceived()));
        revenueCard.setCaption(Formats.moneyShort(ctx.reports().getTotalOutstandingBalance()) + " still outstanding");

        // Charts -------------------------------------------------------------
        List<BarChart.Bar> bars = new ArrayList<>();
        int max = 0;
        for (Department d : ctx.departments().getAllDepartments()) {
            max = Math.max(max, countActive(d));
        }
        for (Department d : ctx.departments().getAllDepartments()) {
            int n = countActive(d);
            bars.add(new BarChart.Bar(d.getName(), n, n == max && n > 0 ? Palette.CORAL : Palette.TEAL));
        }
        departmentChart.setBars(bars);

        invoiceChart.setData(List.of(
                new DonutChart.Slice("Paid", ctx.reports().getPaidInvoices().size(), Palette.TEAL),
                new DonutChart.Slice("Partially paid", ctx.reports().getPartiallyPaidInvoices().size(), Palette.CORAL),
                new DonutChart.Slice("Unpaid", ctx.reports().getUnpaidInvoices().size(), Palette.TEAL_DEEP)
        ), String.valueOf(ctx.reports().getTotalInvoices()), "invoices");

        activity.setEntries(ctx.activity().recent(12));
        refreshWatchlist(low);
    }

    private int countActive(Department d) {
        return (int) ctx.doctors().searchDoctorsByDepartment(d.getName()).stream().filter(Doctor::isActive).count();
    }

    private void refreshSchedule(List<Appointment> today) {
        schedule.removeAll();
        if (today.isEmpty()) {
            EmptyState none = new EmptyState("calendar", "No appointments today",
                    "Bookings for today will show up here.", 52);
            none.setAlignmentX(Component.LEFT_ALIGNMENT);
            schedule.add(none);
        }
        for (Appointment a : today) {
            JPanel row = Ui.transparent(new BorderLayout(10, 0));
            row.setBorder(new EmptyBorder(6, 0, 6, 0));
            row.add(Ui.label(Formats.time(a.getStartTime()), Typography.BODY_BOLD, Palette.TEAL_DARK), BorderLayout.WEST);
            row.add(Ui.vstack(0, Ui.label(ctx.patientName(a.getPatientId()), Typography.SMALL_BOLD, Palette.INK),
                    Ui.label(ctx.doctorName(a.getDoctorId()), Typography.SMALL, Palette.MUTED)), BorderLayout.CENTER);
            row.add(new gui.components.Chip(Formats.appointmentLabel(a.getStatus()), Formats.appointmentKind(a.getStatus())),
                    BorderLayout.EAST);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
            schedule.add(row);
        }
        schedule.revalidate();
        schedule.repaint();
    }

    private void refreshWatchlist(List<Medication> low) {
        watchlist.removeAll();
        if (low.isEmpty()) {
            EmptyState ok = new EmptyState("check", "All stocked up", "Every medication is above its reorder level.", 52);
            ok.setAlignmentX(Component.LEFT_ALIGNMENT);
            watchlist.add(ok);
        }
        for (Medication m : low) {
            int qty = ctx.inventory().getQuantity(m.getId());
            JPanel row = Ui.transparent(new BorderLayout(0, 6));
            row.setBorder(new EmptyBorder(6, 0, 8, 0));
            JPanel top = Ui.transparent(new BorderLayout());
            top.add(Ui.vstack(0, Ui.label(m.getMedicineName(), Typography.BODY_BOLD, Palette.INK),
                    Ui.label(m.getCategory(), Typography.SMALL, Palette.MUTED)), BorderLayout.CENTER);
            top.add(Ui.label(qty == 0 ? "Out of stock" : qty + " left", Typography.SMALL_BOLD,
                    qty == 0 ? Palette.CORAL_DARK : Palette.CORAL), BorderLayout.EAST);
            MeterBar bar = new MeterBar(6);
            double scale = Math.max(1, m.getReorderLevel() * 2.0);
            bar.setValue(qty / scale, qty == 0 ? Palette.CORAL_DARK : Palette.CORAL);
            bar.setMarker(m.getReorderLevel() / scale);
            row.add(top, BorderLayout.NORTH);
            row.add(bar, BorderLayout.CENTER);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
            watchlist.add(row);
        }
        watchlist.revalidate();
        watchlist.repaint();
    }
}
