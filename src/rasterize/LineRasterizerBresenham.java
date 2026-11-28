
package rasterize;

import raster.Raster;

public class LineRasterizerBresenham extends LineRasterizer {

    private final int color;

    public LineRasterizerBresenham(Raster raster) {
        this(raster, 0xffffff);
    }

    public LineRasterizerBresenham(Raster raster, int color) {
        super(raster);
        this.color = color;
    }

    //Bresenham algorithm
    @Override
    public void rasterize(int x1, int y1, int x2, int y2) {
        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);

        int sx = x1 < x2 ? 1 : -1;
        int sy = y1 < y2 ? 1 : -1;

        int error = dx - dy;

        while (true) {
            raster.setPixel(x1, y1, color);

            if (x1 == x2 && y1 == y2) {
                break;
            }

            int error2 = 2 * error;

            if (error2 > -dy) {
                error -= dy;
                x1 += sx;
            }

            if (error2 < dx) {
                error += dx;
                y1 += sy;
            }
        }
    }
}
