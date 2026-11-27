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

    //borderFill algorithm
    public List<Point> fill(int x, int y, int boundaryColor, int fillColor) {
        Queue<Point> queue = new LinkedList<>();
        List<Point> filledPixels = new ArrayList<>();

        //checks borders and if the pixel is not border or fillColor
        if (x < 0 || y < 0 || x >= raster.getWidth() || y >= raster.getHeight()) {
            return filledPixels;
        }

        int startColor = raster.getPixel(x, y);

        if (startColor == boundaryColor || startColor == fillColor) {
            return filledPixels;
        }

        //adding to queue, setting color and storing in a list
        queue.add(new Point(x, y));
        raster.setPixel(x, y, fillColor);
        filledPixels.add(new Point(x, y));

        //seedfill algorithm itself
        while (!queue.isEmpty()) {
            Point point = queue.poll();

            //4-way filling
            int[][] directions = {
                    {1, 0},
                    {0, 1},
                    {-1, 0},
                    {0, -1}
            };

            //neighbours
            for (int[] direction : directions) {
                int nextX = point.getX() + direction[0];
                int nextY = point.getY() + direction[1];

                //border check
                if (nextX < 0 || nextY < 0 ||
                        nextX >= raster.getWidth() ||
                        nextY >= raster.getHeight()) {
                    continue;
                }

                //neighbour color check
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

    //backgroundFill algorithm
    public final List<Point> fillBackground(int x, int y, int fillColor ){
        Queue<Point> queue = new LinkedList<>();
        List<Point> filledPixels = new ArrayList<>();

        //border check
        if (x < 0 || y < 0 || x >= raster.getWidth() || y >= raster.getHeight()) {
            return filledPixels;
        }

        //check if not filling the same colour
        int startColor = raster.getPixel(x, y);
        if (startColor == fillColor) {
            return filledPixels;
        }

        queue.add(new Point(x, y));
        raster.setPixel(x, y, fillColor);
        filledPixels.add(new Point(x, y));

        while (!queue.isEmpty()) {
            Point point = queue.poll();

            //4-way filling, directions of other pixels
            int[][] directions = {
                    {1, 0},
                    {0, 1},
                    {-1, 0},
                    {0, -1}
            };

            //setting coordinates of neighbour for each field of directions collection
            for (int[] direction : directions) {
                int nextX = point.getX() + direction[0];
                int nextY = point.getY() + direction[1];

                //neighbour out of borders check
                if (nextX < 0 || nextY < 0 ||
                        nextX >= raster.getWidth() ||
                        nextY >= raster.getHeight()) {
                    continue;
                }

                //check if neighbour IS colored with background
                int color = raster.getPixel(nextX, nextY);
                if (color == startColor) {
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