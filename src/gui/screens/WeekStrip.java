package gui.screens;

import gui.components.Formats;
import gui.theme.Palette;
import gui.theme.Typography;
import people.Doctor;

import javax.swing.JComponent;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Dimension;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

/** Seven day tiles showing which days a doctor works and their hours. */
class WeekStrip extends JComponent {

    private Doctor doctor;

    WeekStrip() {
        setPreferredSize(new Dimension(7 * 66, 84));
        setOpaque(false);
    }

    void setDoctor(Doctor doctor) {
        this.doctor = doctor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int gap = 8;
        int n = 7;
        float w = (getWidth() - gap * (n - 1f)) / n;
        int h = getHeight() - 8;
        List<DayOfWeek> working = doctor == null ? List.of() : doctor.getWorkingDays();
        DayOfWeek today = LocalDate.now().getDayOfWeek();
        for (int i = 0; i < n; i++) {
            DayOfWeek day = DayOfWeek.of(i + 1);
            float x = i * (w + gap);
            boolean works = working.contains(day);
            RoundRectangle2D.Float tile = new RoundRectangle2D.Float(x, 6, w, h, 16, 16);
            if (works) {
                g2.setPaint(new GradientPaint(x, 6, Palette.TEAL, x + w, 6 + h, Palette.TEAL_DEEP));
                g2.fill(tile);
            } else {
                g2.setColor(Palette.CANVAS);
                g2.fill(tile);
                g2.setColor(Palette.LINE);
                g2.draw(tile);
            }
            g2.setFont(Typography.SMALL_BOLD);
            FontMetrics fm = g2.getFontMetrics();
            String label = Formats.day(day).toUpperCase();
            g2.setColor(works ? Palette.WHITE : Palette.MUTED);
            g2.drawString(label, x + (w - fm.stringWidth(label)) / 2, 6 + h / 2f - 6);
            g2.setFont(Typography.SMALL);
            fm = g2.getFontMetrics();
            String sub = works ? Formats.time(doctor.getStartTime()) + "–" + Formats.time(doctor.getEndTime()) : "Off";
            g2.setColor(works ? Palette.alpha(Palette.WHITE, 220) : Palette.alpha(Palette.MUTED, 170));
            g2.drawString(sub, x + (w - fm.stringWidth(sub)) / 2, 6 + h / 2f + 14);
            if (day == today) {
                g2.setColor(Palette.CORAL);
                g2.fill(new Ellipse2D.Float(x + w / 2 - 4, 0, 8, 8));
            }
        }
        g2.dispose();
    }
}
