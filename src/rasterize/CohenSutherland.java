
package rasterize;

import geometry.Line;
import geometry.Point;

public class CohenSutherland {

    private static final int INSIDE = 0;
    private static final int LEFT = 1;
    private static final int RIGHT = 2;
    private static final int TOP = 4;
    private static final int BOTTOM = 8;

    public Line clip(Line line, int minX, int minY, int maxX, int maxY) {
        double x1 = line.getStart().getX();
        double y1 = line.getStart().getY();
        double x2 = line.getEnd().getX();
        double y2 = line.getEnd().getY();

        while (true) {
            int code1 = computeCode(x1, y1, minX, minY, maxX, maxY);
            int code2 = computeCode(x2, y2, minX, minY, maxX, maxY);

            if ((code1 | code2) == 0) {
                return new Line(
                        new Point((int) Math.round(x1), (int) Math.round(y1)),
                        new Point((int) Math.round(x2), (int) Math.round(y2))
                );
            }

            if ((code1 & code2) != 0) {
                return null;
            }

            int codeOut = code1 != 0 ? code1 : code2;

            double x = 0;
            double y = 0;

            if ((codeOut & TOP) != 0) {
                x = x1 + (x2 - x1) * (minY - y1) / (y2 - y1);
                y = minY;
            } else if ((codeOut & BOTTOM) != 0) {
                x = x1 + (x2 - x1) * (maxY - y1) / (y2 - y1);
                y = maxY;
            } else if ((codeOut & RIGHT) != 0) {
                y = y1 + (y2 - y1) * (maxX - x1) / (x2 - x1);
                x = maxX;
            } else if ((codeOut & LEFT) != 0) {
                y = y1 + (y2 - y1) * (minX - x1) / (x2 - x1);
                x = minX;
            }

            if (codeOut == code1) {
                x1 = x;
                y1 = y;
            } else {
                x2 = x;
                y2 = y;
            }
        }
    }

    private int computeCode(double x, double y, int minX, int minY, int maxX, int maxY) {
        int code = INSIDE;

        if (x < minX) {
            code |= LEFT;
        } else if (x > maxX) {
            code |= RIGHT;
        }

        if (y < minY) {
            code |= TOP;
        } else if (y > maxY) {
            code |= BOTTOM;
        }

        return code;
    }
}
