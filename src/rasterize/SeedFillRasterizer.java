package rasterize;

import geometry.Point;
import raster.Raster;

import java.util.LinkedList;
import java.util.Queue;

public class SeedFillRasterizer {

    private Raster raster;

    public SeedFillRasterizer(Raster raster) {
        this.raster = raster;
    }

    public void fill(int x, int y, int boundaryColor, int fillColor) {
        Queue<Point> queue = new LinkedList<>();

        queue.add(new Point(x,y));
        Point point = queue.poll();
        while (!queue.isEmpty()) {
            point = queue.poll();
        }
    }
}
