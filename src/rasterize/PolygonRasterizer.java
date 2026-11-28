package rasterize;

import geometry.Point;
import geometry.Polygon;
import raster.Raster;

public class PolygonRasterizer {

    private final LineRasterizer lineRasterizer;

    public PolygonRasterizer(Raster raster) {
        this(raster, 0xffffff);
    }

    public PolygonRasterizer(Raster raster, int color) {
        this.lineRasterizer = new LineRasterizerBresenham(raster, color);
    }

    public void rasterize(Polygon polygon, boolean closed) {
        rasterize(polygon, closed, null);
    }

    public void rasterize(Polygon polygon, boolean closed, Point cursor) {
        int count = polygon.getPointCount();

        if (count < 2) {
            if (!closed && count == 1 && cursor != null) {
                Point first = polygon.getPoint(0);
                lineRasterizer.rasterize(
                        first.getX(), first.getY(),
                        cursor.getX(), cursor.getY()
                );
            }
            return;
        }

        for (int i = 0; i < count - 1; i++) {
            Point a = polygon.getPoint(i);
            Point b = polygon.getPoint(i + 1);

            lineRasterizer.rasterize(
                    a.getX(), a.getY(),
                    b.getX(), b.getY()
            );
        }

        Point first = polygon.getPoint(0);
        Point last = polygon.getPoint(count - 1);

        if (closed) {
            lineRasterizer.rasterize(
                    last.getX(), last.getY(),
                    first.getX(), first.getY()
            );
        } else if (cursor != null) {
            lineRasterizer.rasterize(
                    last.getX(), last.getY(),
                    cursor.getX(), cursor.getY()
            );

            lineRasterizer.rasterize(
                    cursor.getX(), cursor.getY(),
                    first.getX(), first.getY()
            );
        }
    }
}