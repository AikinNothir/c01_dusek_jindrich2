package rasterize;

import geometry.Point;
import geometry.Polygon;
import raster.Raster;

public class PolygonRasterizer {

    private final LineRasterizer lineRasterizer;

    public PolygonRasterizer(Raster raster) {
        this.lineRasterizer = new LineRasterizerTrivial(raster);
    }

    public void rasterize(Polygon polygon, boolean closed) {
        rasterize(polygon, closed, null);
    }

    public void rasterize(Polygon polygon, boolean closed, Point cursor) {
        int count = polygon.getPointCount();

        if (count < 2) {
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

        if (closed && count >= 3) {
            Point first = polygon.getPoint(0);
            Point last = polygon.getPoint(count - 1);

            lineRasterizer.rasterize(
                    last.getX(), last.getY(),
                    first.getX(), first.getY()
            );
        }

        if (!closed && cursor != null) {
            Point last = polygon.getPoint(count - 1);

            lineRasterizer.rasterize(
                    last.getX(), last.getY(),
                    cursor.getX(), cursor.getY()
            );
        }
    }
}