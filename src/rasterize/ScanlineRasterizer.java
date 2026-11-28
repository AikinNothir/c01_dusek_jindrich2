package rasterize;

import geometry.Point;
import geometry.Polygon;
import raster.Raster;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ScanlineRasterizer {

    private final Raster raster;

    public ScanlineRasterizer(Raster raster) {
        this.raster = raster;
    }

    public void rasterize(Polygon polygon, int color) {
        List<Point> points = polygon.getPoints();

        if (points.size() < 3) {
            return;
        }

        int minY = raster.getHeight();
        int maxY = 0;

        for (Point point : points) {
            minY = Math.min(minY, point.getY());
            maxY = Math.max(maxY, point.getY());
        }

        for (int y = minY; y <= maxY; y++) {
            List<Double> intersections = new ArrayList<>();

            for (int i = 0; i < points.size(); i++) {
                Point a = points.get(i);
                Point b = points.get((i + 1) % points.size());

                if ((a.getY() <= y && b.getY() > y) ||
                        (b.getY() <= y && a.getY() > y)) {

                    double x = a.getX() +
                            (double) (y - a.getY()) *
                                    (b.getX() - a.getX()) /
                                    (b.getY() - a.getY());

                    intersections.add(x);
                }
            }

            //intersection sorting algorithm
            Collections.sort(intersections);

            for (int i = 0; i + 1 < intersections.size(); i += 2) {
                int startX = (int) Math.ceil(intersections.get(i));
                int endX = (int) Math.floor(intersections.get(i + 1));

                for (int x = startX; x <= endX; x++) {
                    if (x >= 0 && x < raster.getWidth() &&
                            y >= 0 && y < raster.getHeight()) {
                        raster.setPixel(x, y, color);
                    }
                }
            }
        }
    }
}