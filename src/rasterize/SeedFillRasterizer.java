package rasterize;

import geometry.Point;
import raster.Raster;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class SeedFillRasterizer {

    private final Raster raster;

    public SeedFillRasterizer(Raster raster) {
        this.raster = raster;
    }

    public List<Point> fill(int x, int y, int boundaryColor, int fillColor) {
        Queue<Point> queue = new LinkedList<>();
        List<Point> filledPixels = new ArrayList<>();

        if (x < 0 || y < 0 || x >= raster.getWidth() || y >= raster.getHeight()) {
            return filledPixels;
        }

        int startColor = raster.getPixel(x, y);

        if (startColor == boundaryColor || startColor == fillColor) {
            return filledPixels;
        }

        queue.add(new Point(x, y));
        raster.setPixel(x, y, fillColor);
        filledPixels.add(new Point(x, y));

        while (!queue.isEmpty()) {
            Point point = queue.poll();

            int[][] directions = {
                    {1, 0},
                    {0, 1},
                    {-1, 0},
                    {0, -1}
            };

            for (int[] direction : directions) {
                int nextX = point.getX() + direction[0];
                int nextY = point.getY() + direction[1];

                if (nextX < 0 || nextY < 0 ||
                        nextX >= raster.getWidth() ||
                        nextY >= raster.getHeight()) {
                    continue;
                }

                int color = raster.getPixel(nextX, nextY);

                if (color != boundaryColor && color != fillColor) {
                    raster.setPixel(nextX, nextY, fillColor);

                    Point nextPoint = new Point(nextX, nextY);
                    queue.add(nextPoint);
                    filledPixels.add(nextPoint);
                }
            }
        }

        return filledPixels;
    }
}