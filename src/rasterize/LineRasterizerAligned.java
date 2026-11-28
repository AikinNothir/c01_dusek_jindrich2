package rasterize;

import geometry.Point;
import raster.Raster;

public class LineRasterizerAligned extends LineRasterizer {

    public LineRasterizerAligned(Raster raster) {
        super(raster);
    }

    //aligning algorithm - aligning endpoint to the nearest axis-aligned or diagonal
    public Point alignPoint(int x1, int y1, int x2, int y2) {
        int dx = x2 - x1;
        int dy = y2 - y1;

        //possible candidates for endpoint of an aligned line
        Point[] candidates = {
                new Point(x2, y1),
                new Point(x1, y2),
                new Point(
                        x1 + (int) Math.round((dx + dy) / 2.0),
                        y1 + (int) Math.round((dx + dy) / 2.0)
                ),
                new Point(
                        x1 + (int) Math.round((dx - dy) / 2.0),
                        y1 - (int) Math.round((dx - dy) / 2.0)
                )
        };

        Point closest = candidates[0];
        double minDistance = distanceSquared(x2, y2, closest);

        for (int i = 1; i < candidates.length; i++) {
            double distance = distanceSquared(x2, y2, candidates[i]);

            if (distance < minDistance) {
                minDistance = distance;
                closest = candidates[i];
            }
        }

        return closest;
    }

    private double distanceSquared(int x, int y, Point point) {
        double dx = x - point.getX();
        double dy = y - point.getY();

        return dx * dx + dy * dy;
    }

    //rasterize aligned line using DDA algorithm
    @Override
    public void rasterize(int x1, int y1, int x2, int y2) {
        Point end = alignPoint(x1, y1, x2, y2);

        int dx = end.getX() - x1;
        int dy = end.getY() - y1;

        int steps = Math.max(Math.abs(dx), Math.abs(dy));

        for (int i = 0; i <= steps; i++) {
            int x = x1 + (steps == 0 ? 0 : (int) Math.round((double) dx * i / steps));
            int y = y1 + (steps == 0 ? 0 : (int) Math.round((double) dy * i / steps));

            raster.setPixel(x, y, 0xffffff);
        }
    }
}