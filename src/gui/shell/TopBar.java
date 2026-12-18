package gui.shell;

import gui.ActivityFeed;
import gui.components.ActivityList;
import gui.components.Formats;
import gui.components.Icons;
import gui.components.RoundedPanel;
import gui.components.Scroll;
import gui.components.Ui;
import gui.theme.Palette;
import gui.theme.Typography;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.time.LocalDate;

/** Screen title, today's date and the notification bell. */
class TopBar extends JPanel {

    private final JLabel title = Ui.label("", Typography.H1, Palette.INK);
    private final JLabel subtitle = Ui.label("", Typography.SMALL, Palette.MUTED);
    private final BellButton bell;

    TopBar(ActivityFeed feed) {
        super(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(22, 24, 16, 24));
        add(Ui.vstack(2, title, subtitle), BorderLayout.WEST);

        RoundedPanel datePill = new RoundedPanel(new BorderLayout(8, 0), Palette.WHITE, 20)
                .withStroke(Palette.LINE).padding(9, 14, 9, 16);
        datePill.add(new JLabel(Icons.get("calendar", 16, Palette.TEAL)), BorderLayout.WEST);
        datePill.add(Ui.label(Formats.LONG_DATE.format(LocalDate.now()), Typography.SMALL_BOLD, Palette.TEAL_DEEP),
                BorderLayout.CENTER);

        bell = new BellButton(feed);
        JPanel right = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.add(datePill);
        right.add(bell);
        add(right, BorderLayout.EAST);
    }

    void setScreen(String titleText, String subtitleText) {
        title.setText(titleText);
        subtitle.setText(subtitleText);
    }

    void notifyNew() {
        bell.bump();
    }

    /** Round bell button with an unread badge; opens a popup with recent activity. */
    private static final class BellButton extends JButton {
        private final ActivityFeed feed;
        private int unread;

        BellButton(ActivityFeed feed) {
            this.feed = feed;
            setPreferredSize(new Dimension(42, 42));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText("Notifications");
            getAccessibleContext().setAccessibleName("Notifications");
            addActionListener(e -> openPopup());
        }

        void bump() {
            unread++;
            repaint();
        }

        private void openPopup() {
            unread = 0;
            repaint();
            JPopupMenu popup = new JPopupMenu();
            popup.setBorder(BorderFactory.createLineBorder(Palette.LINE));
            JPanel content = new JPanel(new BorderLayout(0, 10));
            content.setBackground(Palette.WHITE);
            content.setBorder(new EmptyBorder(16, 18, 14, 18));
            content.add(Ui.vstack(2, Ui.label("Notifications", Typography.H2, Palette.INK),
                    Ui.label("Latest activity in this session", Typography.SMALL, Palette.MUTED)), BorderLayout.NORTH);
            ActivityList list = new ActivityList();
            list.setEntries(feed.recent(15));
            JScrollPane scroll = Scroll.of(list);
            scroll.setPreferredSize(new Dimension(360, 330));
            content.add(scroll, BorderLayout.CENTER);
            popup.add(content);
            popup.show(this, getWidth() - 400, getHeight() + 8);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int s = Math.min(getWidth(), getHeight()) - 2;
            g2.setColor(getModel().isRollover() ? Palette.ICE_SOFT : Palette.WHITE);
            g2.fill(new Ellipse2D.Float(1, 1, s, s));
            g2.setColor(Palette.LINE);
            g2.draw(new Ellipse2D.Float(1, 1, s, s));
            Icons.get("bell", 18, Palette.TEAL_DEEP).paintIcon(this, g2, (s - 18) / 2 + 1, (s - 18) / 2 + 1);
            if (unread > 0) {
                String text = unread > 9 ? "9+" : String.valueOf(unread);
                g2.setFont(Typography.TINY);
                FontMetrics fm = g2.getFontMetrics();
                int bw = Math.max(18, fm.stringWidth(text) + 8);
                g2.setColor(Palette.CORAL);
                g2.fill(new java.awt.geom.RoundRectangle2D.Float(getWidth() - bw, 0, bw, 18, 18, 18));
                g2.setColor(Palette.WHITE);
                g2.drawString(text, getWidth() - bw + (bw - fm.stringWidth(text)) / 2f,
                        (18 - fm.getHeight()) / 2f + fm.getAscent());
            }
            g2.dispose();
        }
    }
}
