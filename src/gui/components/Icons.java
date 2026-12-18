package gui.components;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Small vector icon set drawn with Java2D on a 24x24 grid, so the app needs
 * no image files and icons stay crisp at any size.
 */
public final class Icons {

    private static final Pattern TOKEN = Pattern.compile("[MLHVQCZ]|-?\\d*\\.?\\d+");

    private Icons() {
    }

    public static Icon get(String name, int size, Color color) {
        return new VectorIcon(name, size, color);
    }

    private static final class VectorIcon implements Icon {
        private final String name;
        private final int size;
        private final Color color;

        VectorIcon(String name, int size, Color color) {
            this.name = name;
            this.size = size;
            this.color = color;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);
            double s = size / 24.0;
            g2.scale(s, s);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            draw(g2, name);
            g2.dispose();
        }
    }

    private static void draw(Graphics2D g, String name) {
        switch (name) {
            case "grid" -> {
                rr(g, 3, 3, 7.5, 7.5, 2.5);
                rr(g, 13.5, 3, 7.5, 7.5, 2.5);
                rr(g, 3, 13.5, 7.5, 7.5, 2.5);
                rr(g, 13.5, 13.5, 7.5, 7.5, 2.5);
            }
            case "users" -> {
                circle(g, 9, 8, 3.4);
                path(g, "M3 20 Q3 14 9 14 Q15 14 15 20");
                circle(g, 17, 9, 2.6);
                path(g, "M16.5 14 Q21 14.2 21 19");
            }
            case "user" -> {
                circle(g, 12, 8, 4);
                path(g, "M4.5 21 Q4.5 14 12 14 Q19.5 14 19.5 21");
            }
            case "stethoscope" -> {
                path(g, "M6 3 V9 Q6 14 11 14 Q16 14 16 9 V3");
                path(g, "M11 14 V17 Q11 21 15 21 Q19 21 19 17 V15");
                circle(g, 19, 13, 2);
            }
            case "calendar" -> {
                rr(g, 3, 5, 18, 16, 3);
                line(g, 3, 10, 21, 10);
                line(g, 8, 3, 8, 7);
                line(g, 16, 3, 16, 7);
            }
            case "queue" -> {
                dot(g, 5, 6, 1.4);
                dot(g, 5, 12, 1.4);
                dot(g, 5, 18, 1.4);
                line(g, 9, 6, 20, 6);
                line(g, 9, 12, 20, 12);
                line(g, 9, 18, 16, 18);
            }
            case "clipboard" -> {
                rr(g, 5, 4, 14, 17, 2.5);
                rr(g, 9, 2.5, 6, 3.5, 1.5);
                line(g, 8.5, 11, 15.5, 11);
                line(g, 8.5, 15, 13.5, 15);
            }
            case "pill" -> {
                AffineTransform old = g.getTransform();
                g.rotate(-Math.PI / 4, 12, 12);
                rr(g, 3.5, 8.5, 17, 7, 7);
                line(g, 12, 8.5, 12, 15.5);
                g.setTransform(old);
            }
            case "receipt" -> {
                path(g, "M6 3 H18 V21 L15.5 19.3 L13 21 L10.5 19.3 L8 21 L6 19.3 Z");
                line(g, 9, 8, 15, 8);
                line(g, 9, 12, 15, 12);
                line(g, 9, 16, 12.5, 16);
            }
            case "chart" -> {
                line(g, 4, 20.5, 20, 20.5);
                rr(g, 5.5, 12, 3, 6, 1);
                rr(g, 10.5, 6, 3, 12, 1);
                rr(g, 15.5, 9, 3, 9, 1);
            }
            case "logout" -> {
                path(g, "M10 4 H6 Q4 4 4 6 V18 Q4 20 6 20 H10");
                path(g, "M15 8 L19 12 L15 16");
                line(g, 9, 12, 19, 12);
            }
            case "plus" -> {
                line(g, 12, 5, 12, 19);
                line(g, 5, 12, 19, 12);
            }
            case "search" -> {
                circle(g, 10.5, 10.5, 6);
                line(g, 15.2, 15.2, 20, 20);
            }
            case "bell" -> {
                path(g, "M6 17 V11 Q6 5 12 5 Q18 5 18 11 V17");
                line(g, 4, 17, 20, 17);
                path(g, "M10 20 Q12 22 14 20");
                line(g, 12, 3, 12, 5);
            }
            case "pulse" -> path(g, "M2 12 H7 L9.5 6 L13.5 18 L16 12 H22");
            case "edit" -> {
                path(g, "M4 20 L5 15.5 L15.5 5 Q17 3.5 18.5 5 L19 5.5 Q20.5 7 19 8.5 L8.5 19 Z");
                line(g, 13.5, 7, 17, 10.5);
            }
            case "trash" -> {
                line(g, 4, 7, 20, 7);
                path(g, "M6.5 7 L7.5 20 H16.5 L17.5 7");
                path(g, "M9.5 7 V4.5 H14.5 V7");
                line(g, 10.5, 11, 10.5, 16);
                line(g, 13.5, 11, 13.5, 16);
            }
            case "check" -> path(g, "M5 12.5 L10 17.5 L19 7");
            case "alert" -> {
                path(g, "M12 3.5 L21.5 20 H2.5 Z");
                line(g, 12, 10, 12, 14);
                dot(g, 12, 17, 1.1);
            }
            case "info" -> {
                circle(g, 12, 12, 9);
                line(g, 12, 11, 12, 16.5);
                dot(g, 12, 7.8, 1.1);
            }
            case "hospital" -> {
                rr(g, 4, 3, 16, 18, 2);
                line(g, 12, 7, 12, 13);
                line(g, 9, 10, 15, 10);
                path(g, "M10 21 V17 H14 V21");
            }
            case "clock" -> {
                circle(g, 12, 12, 9);
                path(g, "M12 7 V12 L15.5 14");
            }
            case "cash" -> {
                rr(g, 2.5, 6, 19, 12, 2.5);
                circle(g, 12, 12, 2.8);
                dot(g, 6, 12, 1);
                dot(g, 18, 12, 1);
            }
            case "box" -> {
                path(g, "M3 8 L12 3.5 L21 8 V16.5 L12 21 L3 16.5 Z");
                path(g, "M3 8 L12 12.5 L21 8");
                line(g, 12, 12.5, 12, 21);
            }
            case "shield" -> {
                path(g, "M12 3 L20 6 V11.5 Q20 18 12 21 Q4 18 4 11.5 V6 Z");
                path(g, "M9 12 L11.2 14.2 L15.5 9.8");
            }
            case "phone" -> path(g, "M6 3.5 H9 L10.5 8 L8.3 9.6 Q9.8 13.6 14.4 15.7 L16 13.5 L20.5 15 V18 "
                    + "Q20.5 20.5 18 20.5 Q10 20 5.5 14 Q3.5 10 3.5 6 Q3.5 3.5 6 3.5 Z");
            case "home" -> {
                path(g, "M3 11 L12 3.5 L21 11");
                path(g, "M5.5 9.5 V20 H18.5 V9.5");
                path(g, "M10 20 V14.5 H14 V20");
            }
            case "heart" -> path(g, "M12 20 Q3 14 3 8.5 Q3 4.5 7 4.5 Q10 4.5 12 7.5 "
                    + "Q14 4.5 17 4.5 Q21 4.5 21 8.5 Q21 14 12 20 Z");
            case "inbox" -> {
                path(g, "M3 13 L6 5 H18 L21 13 V19 H3 Z");
                path(g, "M3 13 H8 L9.5 15.5 H14.5 L16 13 H21");
            }
            case "percent" -> {
                circle(g, 7, 7, 2.5);
                circle(g, 17, 17, 2.5);
                line(g, 19, 5, 5, 19);
            }
            case "chevronDown" -> path(g, "M6 9 L12 15 L18 9");
            case "chevronUp" -> path(g, "M6 15 L12 9 L18 15");
            case "chevronRight" -> path(g, "M9 6 L15 12 L9 18");
            case "arrowRight" -> {
                line(g, 4, 12, 20, 12);
                path(g, "M14 6 L20 12 L14 18");
            }
            case "x" -> {
                line(g, 6, 6, 18, 18);
                line(g, 18, 6, 6, 18);
            }
            case "cross" -> {
                g.fill(new RoundRectangle2D.Double(9.25, 4, 5.5, 16, 2.5, 2.5));
                g.fill(new RoundRectangle2D.Double(4, 9.25, 16, 5.5, 2.5, 2.5));
            }
            case "truck" -> {
                path(g, "M3 6 H14 V16 H3 Z");
                path(g, "M14 10 H18 L21 13 V16 H14");
                circle(g, 7, 18, 2);
                circle(g, 17, 18, 2);
            }
            case "lock" -> {
                rr(g, 5, 10.5, 14, 10, 2.5);
                path(g, "M8 10.5 V7.5 Q8 3.5 12 3.5 Q16 3.5 16 7.5 V10.5");
                line(g, 12, 14.5, 12, 16.5);
            }
            case "eye" -> {
                path(g, "M2.5 12 Q7 5 12 5 Q17 5 21.5 12 Q17 19 12 19 Q7 19 2.5 12 Z");
                circle(g, 12, 12, 3);
            }
            case "eyeOff" -> {
                path(g, "M2.5 12 Q7 5 12 5 Q17 5 21.5 12 Q17 19 12 19 Q7 19 2.5 12 Z");
                line(g, 4, 4, 20, 20);
            }
            case "thermometer" -> {
                path(g, "M10 14.5 V5 Q10 3 12 3 Q14 3 14 5 V14.5");
                circle(g, 12, 17.5, 3.2);
                line(g, 12, 9, 12, 15);
            }
            case "drop" -> path(g, "M12 3.5 Q19 11 19 15 Q19 20.5 12 20.5 Q5 20.5 5 15 Q5 11 12 3.5 Z");
            case "flask" -> {
                path(g, "M9.5 3.5 V9 L4.5 18.5 Q4 20.5 6 20.5 H18 Q20 20.5 19.5 18.5 L14.5 9 V3.5");
                line(g, 8, 3.5, 16, 3.5);
                line(g, 7, 15, 17, 15);
            }
            case "play" -> path(g, "M7 4.5 L19 12 L7 19.5 Z");
            case "ticket" -> {
                path(g, "M3 7 H21 V10 Q19 10 19 12 Q19 14 21 14 V17 H3 V14 Q5 14 5 12 Q5 10 3 10 Z");
                line(g, 14, 7.5, 14, 9);
                line(g, 14, 11.3, 14, 12.7);
                line(g, 14, 15, 14, 16.5);
            }
            default -> circle(g, 12, 12, 8);
        }
    }

    private static void line(Graphics2D g, double x1, double y1, double x2, double y2) {
        g.draw(new Line2D.Double(x1, y1, x2, y2));
    }

    private static void circle(Graphics2D g, double cx, double cy, double r) {
        g.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
    }

    private static void dot(Graphics2D g, double cx, double cy, double r) {
        g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
    }

    private static void rr(Graphics2D g, double x, double y, double w, double h, double arc) {
        g.draw(new RoundRectangle2D.Double(x, y, w, h, arc * 2, arc * 2));
    }

    /** Tiny SVG-like path parser (absolute M, L, H, V, Q, C, Z commands). */
    private static void path(Graphics2D g, String d) {
        List<String> t = new ArrayList<>();
        Matcher m = TOKEN.matcher(d);
        while (m.find()) {
            t.add(m.group());
        }
        Path2D.Double p = new Path2D.Double();
        double cx = 0;
        double cy = 0;
        char cmd = 'M';
        int i = 0;
        while (i < t.size()) {
            String tok = t.get(i);
            if (Character.isLetter(tok.charAt(0))) {
                cmd = tok.charAt(0);
                i++;
                if (cmd == 'Z') {
                    p.closePath();
                    continue;
                }
            }
            switch (cmd) {
                case 'M' -> {
                    cx = num(t, i++);
                    cy = num(t, i++);
                    p.moveTo(cx, cy);
                    cmd = 'L';
                }
                case 'L' -> {
                    cx = num(t, i++);
                    cy = num(t, i++);
                    p.lineTo(cx, cy);
                }
                case 'H' -> {
                    cx = num(t, i++);
                    p.lineTo(cx, cy);
                }
                case 'V' -> {
                    cy = num(t, i++);
                    p.lineTo(cx, cy);
                }
                case 'Q' -> {
                    double x1 = num(t, i++);
                    double y1 = num(t, i++);
                    cx = num(t, i++);
                    cy = num(t, i++);
                    p.quadTo(x1, y1, cx, cy);
                }
                case 'C' -> {
                    double x1 = num(t, i++);
                    double y1 = num(t, i++);
                    double x2 = num(t, i++);
                    double y2 = num(t, i++);
                    cx = num(t, i++);
                    cy = num(t, i++);
                    p.curveTo(x1, y1, x2, y2, cx, cy);
                }
                default -> i++;
            }
        }
        g.draw(p);
    }

    private static double num(List<String> tokens, int index) {
        return Double.parseDouble(tokens.get(index));
    }
}
