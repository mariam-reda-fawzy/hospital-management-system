package gui.shell;

import gui.NavItem;
import gui.Session;
import gui.components.AppButton;
import gui.components.Avatar;
import gui.components.BrandMark;
import gui.components.Icons;
import gui.components.RoundedPanel;
import gui.components.Ui;
import gui.theme.Palette;
import gui.theme.Typography;

import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

/** Left navigation rail; only shows the modules the signed-in role may open. */
class NavRail extends JPanel {

    private final Map<NavItem, NavButton> buttons = new EnumMap<>(NavItem.class);

    NavRail(Session session, Consumer<NavItem> onNavigate, Runnable onLogout) {
        super(new BorderLayout());
        setBackground(Palette.WHITE);
        setPreferredSize(new Dimension(236, 10));
        setBorder(new MatteBorder(0, 0, 0, 1, Palette.LINE));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(22, 16, 10, 16));

        JPanel brand = Ui.hstack(10, new BrandMark(38),
                Ui.vstack(0, Ui.label("Mediora", Typography.font(Font.BOLD, 18), Palette.TEAL_DEEP),
                        Ui.label("Hospital suite", Typography.SMALL, Palette.MUTED)));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(brand);
        top.add(Ui.gap(0, 18));

        for (NavItem.Group group : NavItem.Group.values()) {
            boolean header = false;
            for (NavItem item : NavItem.values()) {
                if (item.group() != group || !session.role().canAccess(item)) {
                    continue;
                }
                if (!header) {
                    JLabel label = Ui.label(group.label().toUpperCase(), Typography.TINY, Palette.MUTED);
                    label.setBorder(new EmptyBorder(12, 12, 6, 0));
                    label.setAlignmentX(Component.LEFT_ALIGNMENT);
                    top.add(label);
                    header = true;
                }
                NavButton b = new NavButton(item);
                b.addActionListener(e -> onNavigate.accept(item));
                buttons.put(item, b);
                top.add(b);
                top.add(Ui.gap(0, 3));
            }
        }

        // Signed-in user card ---------------------------------------------
        RoundedPanel user = new RoundedPanel(new BorderLayout(10, 0), Palette.ICE_SOFT, 18).padding(10, 10, 10, 6);
        user.add(new Avatar(session.userName(), 38), BorderLayout.WEST);
        user.add(Ui.vstack(0,
                Ui.label(session.userName(), Typography.SMALL_BOLD, Palette.INK),
                Ui.label(session.role().label(), Typography.SMALL, Palette.MUTED)), BorderLayout.CENTER);
        AppButton logout = new AppButton("", "logout", AppButton.Variant.GHOST).iconOnly("Sign out");
        logout.addActionListener(e -> onLogout.run());
        user.add(logout, BorderLayout.EAST);
        JPanel bottom = Ui.transparent(new BorderLayout());
        bottom.setBorder(new EmptyBorder(10, 14, 16, 14));
        bottom.add(user);

        add(top, BorderLayout.NORTH);
        add(bottom, BorderLayout.SOUTH);
    }

    void select(NavItem item) {
        buttons.forEach((key, button) -> button.setActive(key == item));
    }

    /** One navigation entry, painted by hand for full control over the look. */
    private static final class NavButton extends JButton {
        private final NavItem item;
        private boolean active;

        NavButton(NavItem item) {
            this.item = item;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setPreferredSize(new Dimension(200, 42));
            getAccessibleContext().setAccessibleName(item.label());
            setToolTipText(item.connected() ? null : item.label() + " · backend coming soon");
        }

        void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            boolean hover = getModel().isRollover();
            if (active) {
                g2.setPaint(new java.awt.GradientPaint(0, 0, Palette.TEAL, w, h, Palette.TEAL_DARK));
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 14, 14));
            } else if (hover) {
                g2.setColor(Palette.ICE_SOFT);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 14, 14));
            }
            if (isFocusOwner() && !active) {
                g2.setColor(Palette.alpha(Palette.TEAL, 140));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, 14, 14));
            }
            Color fg = active ? Palette.WHITE : Palette.TEAL_DEEP;
            Icon icon = Icons.get(item.icon(), 18, active ? Palette.WHITE : Palette.TEAL);
            icon.paintIcon(this, g2, 14, (h - 18) / 2);
            g2.setFont(active ? Typography.BODY_BOLD : Typography.BODY);
            g2.setColor(fg);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(item.label(), 44, (h - fm.getHeight()) / 2 + fm.getAscent());

            if (!item.connected()) {
                g2.setFont(Typography.TINY);
                fm = g2.getFontMetrics();
                String tag = "SOON";
                int tw = fm.stringWidth(tag) + 12;
                float tx = w - tw - 10;
                g2.setColor(active ? Palette.alpha(Palette.WHITE, 60) : Palette.BLUSH);
                g2.fill(new RoundRectangle2D.Float(tx, h / 2f - 9, tw, 18, 18, 18));
                g2.setColor(active ? Palette.WHITE : Palette.CORAL_DARK);
                g2.drawString(tag, tx + 6, h / 2f - 9 + (18 - fm.getHeight()) / 2f + fm.getAscent());
            } else if (active) {
                g2.setColor(Palette.CORAL);
                g2.fill(new Ellipse2D.Float(w - 20, h / 2f - 4, 8, 8));
            }
            g2.dispose();
        }
    }
}
