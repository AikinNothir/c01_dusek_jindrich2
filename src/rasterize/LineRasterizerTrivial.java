package rasterize;

import raster.Raster;
import geometry.Line;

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
            if (x1 < x2) {
                for (int x = x1; x <= x2; x++) {
                    double y = k * x + q;
                    raster.setPixel(x, (int) Math.round(y), 0xffffff);
                }
            } else {
                for (int x = x2; x <= x1; x++) {
                    double y = k * x + q;
                    raster.setPixel(x, (int) Math.round(y), 0xffffff);
                }
            }
        } else if( dx != 0) {
            if (y1 < y2) {
                for (int y = y1; y <= y2; y++ ) {
                    double x = (y - q)/k;
                    raster.setPixel((int) Math.round(x), y, 0xffffff);
                }
            } else  {
                for (int y = y2; y <= y1; y++ ) {
                    double x = (y - q)/k;
                    raster.setPixel((int) Math.round(x), y, 0xffffff);
                }
            }

        } else {
            if (y1 < y2) {
                for (int y = y1; y <= y2; y++ ) {
                    int x = x1;
                    raster.setPixel(x, y, 0xffffff);
                }
            } else {
                for (int y = y2; y <= y1; y++ ) {
                    int x = x1;
                    raster.setPixel(x, y, 0xffffff);
                }
            }

        }



    }
}
