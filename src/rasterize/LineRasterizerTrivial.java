package rasterize;

import raster.Raster;

import javax.swing.*;

public class LineRasterizerTrivial extends LineRasterizer {

    public LineRasterizerTrivial(Raster raster) {
        super(raster);
    }

    @Override
    public void rasterize(int x1, int y1, int x2, int y2) {
        System.out.println("===== rasterize child =====");
            int dy = (y2 - y1);
            int dx = (x2 - x1);

            double k = (double) dy / dx;
            double q = y1 - (k * x1);

        if ( Math.abs(dx) > Math.abs(dy)){
            int stepX = (x1 < x2) ? 1 : -1;

            for (int x = x1; (x2 - x) * stepX >= 0; x += stepX) {
                double y = k * x + q;
                raster.setPixel(x, (int) Math.round(y), 0xffffff);
            }
        } else if( dx != 0) {
            int stepY = (y1 < y2) ? 1 : -1;

            for (int y = y1; (y2 - y) * stepY >= 0; y += stepY) {
                double x = (y - q) / k;
                raster.setPixel((int) Math.round(x), y, 0xffffff);
            }
        } else {
            int stepY = (y1 < y2) ? 1 : -1;
            for (int y = y1; (y2 - y) * stepY >= 0; y += stepY) {
                int x = x1;
                raster.setPixel(x, y, 0xffffff);
            }


        }



    }
}
