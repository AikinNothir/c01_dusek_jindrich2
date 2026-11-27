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

        queue.add(new Point(x, y));


        while (!queue.isEmpty()) {
            Point point = queue.poll();
            //border check
            if (point.getX() < 0 || point.getY() < 0 ||
                    point.getX() >= raster.getWidth() ||
                    point.getY() >= raster.getHeight()) {
                continue;
            }
            int color = raster.getPixel(point.getX(), point.getY());

            //adding neighbour pixels 4-way
            if (color != fillColor && color != boundaryColor) {
                raster.setPixel(point.getX(), point.getY(), fillColor);
                queue.add(new Point(point.getX()+1, point.getY()));
                queue.add(new Point(point.getX(), point.getY()+1));
                queue.add(new Point(point.getX()-1, point.getY()));
                queue.add(new Point(point.getX(), point.getY()-1));

            }

        }
    }
}
