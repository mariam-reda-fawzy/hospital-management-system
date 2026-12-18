package gui.screens;

import Appointment.model.AppointmentPriority;
import Appointment.model.AppointmentStatus;
import gui.components.Avatar;
import gui.components.Formats;
import gui.components.Ui;
import java.awt.event.MouseEvent;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import gui.theme.Palette;
import gui.theme.Typography;
import people.Doctor;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Timeline board: one column per doctor, one row per hour, showing each
 * doctor's shift, slot grid and booked appointments for the selected date.
 */
class AvailabilityBoard extends JComponent {

    private static final int LABEL_W = 62;
    private static final int COL_W = 200;
    private static final int HEADER_H = 64;
    private static final int ROW_H = 52;

    /** A booked visit drawn on the board. */
    record Booking(String doctorId, LocalTime start, LocalTime end, String patient, AppointmentStatus status,
                   AppointmentPriority priority) {
    }

    private record Block(Rectangle2D.Float area, Booking booking) {
    }

    private List<Doctor> doctors = List.of();
    private List<Booking> bookings = List.of();
    private final List<Block> blocks = new ArrayList<>();
    private LocalDate date = LocalDate.now();
    private DayOfWeek day = date.getDayOfWeek();
    private int startHour = 8;
    private int endHour = 18;

    AvailabilityBoard() {
        setOpaque(false);
        setToolTipText("");
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        for (Block b : blocks) {
            if (b.area().contains(e.getPoint())) {
                Booking k = b.booking();
                return "<html><b>" + Ui.escape(k.patient()) + "</b><br>" + Formats.time(k.start()) + " – "
                        + Formats.time(k.end()) + " · " + Formats.appointmentLabel(k.status())
                        + " · " + Formats.priorityLabel(k.priority()) + " priority</html>";
            }
        }
        return null;
    }

    void setData(List<Doctor> doctors, LocalDate date, List<Booking> bookings) {
        this.bookings = List.copyOf(bookings);
        this.date = date;
        setData(doctors, date.getDayOfWeek());
    }

    private void setData(List<Doctor> doctors, DayOfWeek day) {
        this.doctors = List.copyOf(doctors);
        this.day = day;
        startHour = doctors.stream().mapToInt(d -> d.getStartTime().getHour()).min().orElse(8);
        endHour = doctors.stream().mapToInt(d -> d.getEndTime().getMinute() > 0
                ? d.getEndTime().getHour() + 1 : d.getEndTime().getHour()).max().orElse(18);
        endHour = Math.max(endHour, startHour + 1);
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(LABEL_W + doctors.size() * COL_W + 8, HEADER_H + (endHour - startHour) * ROW_H + 12);
    }

    private float yOf(LocalTime t) {
        float minutes = (t.getHour() - startHour) * 60f + t.getMinute();
        return HEADER_H + minutes / 60f * ROW_H;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int width = Math.max(getWidth(), getPreferredSize().width);
        int colW = doctors.isEmpty() ? COL_W : Math.max(COL_W, (width - LABEL_W - 8) / doctors.size());

        // hour grid
        g2.setFont(Typography.SMALL);
        FontMetrics fm = g2.getFontMetrics();
        for (int h = startHour; h <= endHour; h++) {
            float y = HEADER_H + (h - startHour) * ROW_H;
            g2.setColor(Palette.MUTED);
            String label = String.format("%02d:00", h);
            g2.drawString(label, LABEL_W - 12 - fm.stringWidth(label), y + 4);
            g2.setColor(Palette.LINE);
            g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{3, 4}, 0));
            g2.draw(new Line2D.Float(LABEL_W, y, LABEL_W + colW * doctors.size(), y));
        }
        g2.setStroke(new BasicStroke(1f));

        blocks.clear();
        for (int i = 0; i < doctors.size(); i++) {
            Doctor d = doctors.get(i);
            int x = LABEL_W + i * colW;
            paintHeader(g2, d, x, colW);
            if (d.getWorkingDays().contains(day)) {
                paintShift(g2, d, x, colW, !bookedNearStart(d));
            } else {
                paintOff(g2, x, colW);
            }
            paintBookings(g2, d, x, colW);
        }

        // "now" marker
        LocalTime now = LocalTime.now();
        if (date.equals(LocalDate.now()) && now.getHour() >= startHour && now.getHour() < endHour
                && !doctors.isEmpty()) {
            float y = yOf(now);
            g2.setColor(Palette.CORAL);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new Line2D.Float(LABEL_W, y, LABEL_W + colW * doctors.size(), y));
            g2.fill(new Ellipse2D.Float(LABEL_W - 5, y - 5, 10, 10));
            g2.setFont(Typography.TINY);
            g2.drawString("NOW", 8, y + 4);
        }
        g2.dispose();
    }

    private void paintHeader(Graphics2D g2, Doctor d, int x, int colW) {
        Avatar avatar = new Avatar(d.getName(), 34);
        avatar.setSize(34, 34);
        Graphics2D ag = (Graphics2D) g2.create(x + 10, 10, 34, 34);
        avatar.paint(ag);
        ag.dispose();
        g2.setFont(Typography.SMALL_BOLD);
        g2.setColor(Palette.INK);
        g2.drawString(ellipsize("Dr. " + d.getName(), g2.getFontMetrics(), colW - 66), x + 52, 24);
        g2.setFont(Typography.SMALL);
        g2.setColor(Palette.MUTED);
        g2.drawString(ellipsize(d.getDepartment().getName(), g2.getFontMetrics(), colW - 66), x + 52, 40);
    }

    /** True when a visit sits where the shift's label would be drawn. */
    private boolean bookedNearStart(Doctor d) {
        String doctorId = gui.integration.IdBridge.toAppointmentDoctor(d.getId());
        LocalTime labelEnd = d.getStartTime().plusMinutes(50);
        return bookings.stream().anyMatch(b -> b.doctorId().equals(doctorId) && b.start().isBefore(labelEnd));
    }

    private void paintShift(Graphics2D g2, Doctor d, int x, int colW, boolean label) {
        float y1 = yOf(d.getStartTime());
        float y2 = yOf(d.getEndTime());
        float bx = x + 8;
        float bw = colW - 16;
        RoundRectangle2D.Float block = new RoundRectangle2D.Float(bx, y1 + 2, bw, y2 - y1 - 4, 14, 14);
        g2.setPaint(new GradientPaint(bx, y1, Palette.ICE, bx, y2, Palette.ICE_SOFT));
        g2.fill(block);
        g2.setColor(Palette.TEAL);
        g2.fill(new RoundRectangle2D.Float(bx, y1 + 2, 5, y2 - y1 - 4, 5, 5));

        // slot ticks
        int slot = d.getAppointmentDuration();
        g2.setColor(Palette.alpha(Palette.TEAL, 45));
        LocalTime t = d.getStartTime().plusMinutes(slot);
        while (t.isBefore(d.getEndTime()) && t.isAfter(d.getStartTime())) {
            float y = yOf(t);
            g2.draw(new Line2D.Float(bx + 12, y, bx + bw - 8, y));
            t = t.plusMinutes(slot);
        }

        if (!label) {
            return;
        }
        long minutes = Duration.between(d.getStartTime(), d.getEndTime()).toMinutes();
        long slots = minutes / slot;
        g2.setFont(Typography.SMALL_BOLD);
        g2.setColor(Palette.TEAL_DEEP);
        g2.drawString(Formats.time(d.getStartTime()) + " – " + Formats.time(d.getEndTime()), bx + 16, y1 + 22);
        g2.setFont(Typography.SMALL);
        g2.setColor(Palette.MUTED);
        g2.drawString(slots + " slots · " + slot + " min", bx + 16, y1 + 38);
        if (!d.isActive()) {
            g2.setColor(Palette.CORAL_DARK);
            g2.drawString("Inactive", bx + 16, y1 + 54);
        }
    }

    /** Booked visits as solid blocks on top of the shift, coloured by status. */
    private void paintBookings(Graphics2D g2, Doctor d, int x, int colW) {
        String doctorId = gui.integration.IdBridge.toAppointmentDoctor(d.getId());
        for (Booking b : bookings) {
            if (!b.doctorId().equals(doctorId)) {
                continue;
            }
            float y1 = yOf(b.start());
            float y2 = Math.max(yOf(b.end()), y1 + 18);
            float bx = x + 22;
            float bw = colW - 34;
            Color fill = switch (b.status()) {
                case BOOKED -> Palette.TEAL;
                case CHECKED_IN -> Palette.TEAL_DARK;
                case IN_PROGRESS -> Palette.TEAL_DEEP;
                case COMPLETED -> Palette.alpha(Palette.MUTED, 150);
                case CANCELLED, NO_SHOW -> Palette.alpha(Palette.CORAL, 110);
            };
            RoundRectangle2D.Float shape = new RoundRectangle2D.Float(bx, y1 + 1.5f, bw, y2 - y1 - 3, 10, 10);
            g2.setColor(fill);
            g2.fill(shape);
            if (b.priority() == AppointmentPriority.URGENT || b.priority() == AppointmentPriority.HIGH) {
                g2.setColor(b.priority() == AppointmentPriority.URGENT ? Palette.CORAL : Palette.BLUSH);
                g2.fill(new RoundRectangle2D.Float(bx + bw - 8, y1 + 5, 4, Math.max(6, y2 - y1 - 10), 4, 4));
            }
            g2.setFont(Typography.SMALL_BOLD);
            g2.setColor(Palette.WHITE);
            FontMetrics fm = g2.getFontMetrics();
            float textY = y1 + Math.min((y2 - y1) / 2f + fm.getAscent() / 2f - 2, 17);
            g2.drawString(ellipsize(Formats.time(b.start()) + "  " + b.patient(), fm, (int) bw - 18), bx + 8, textY);
            blocks.add(new Block(new Rectangle2D.Float(bx, y1, bw, y2 - y1), b));
        }
    }

    private void paintOff(Graphics2D g2, int x, int colW) {
        float top = HEADER_H + 2;
        float bottom = HEADER_H + (endHour - startHour) * ROW_H - 2;
        RoundRectangle2D.Float block = new RoundRectangle2D.Float(x + 8, top, colW - 16, bottom - top, 14, 14);
        Graphics2D hatch = (Graphics2D) g2.create();
        hatch.clip(block);
        hatch.setColor(Palette.CANVAS);
        hatch.fill(block);
        hatch.setColor(new Color(0xE8EFF1));
        hatch.setStroke(new BasicStroke(1.2f));
        for (float i = -bottom; i < colW + bottom; i += 12) {
            hatch.draw(new Line2D.Float(x + i, top, x + i + (bottom - top), bottom));
        }
        hatch.dispose();
        g2.setFont(Typography.SMALL_BOLD);
        g2.setColor(Palette.MUTED);
        String text = "Off on " + Formats.day(day) + "s";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, x + (colW - fm.stringWidth(text)) / 2f, top + 28);
    }

    private static String ellipsize(String text, FontMetrics fm, int width) {
        if (fm.stringWidth(text) <= width) {
            return text;
        }
        String t = text;
        while (t.length() > 1 && fm.stringWidth(t + "…") > width) {
            t = t.substring(0, t.length() - 1);
        }
        return t + "…";
    }
}
