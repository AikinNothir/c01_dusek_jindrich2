package rasterize;

import raster.Raster;
import geometry.Line;

import javax.swing.*;

import static java.awt.Color.black;

public class LineRasterizerTrivial extends LineRasterizer {

    public LineRasterizerTrivial(Raster raster) {
        super(raster);
    }

    @Override
    public void rasterize(int x1, int y1, int x2, int y2) {
        System.out.println("===== rasterize child =====");

        for (int x = x1; x > x2; x++ ) {

            int dy = (y2 - y1);
            int dx = (x2 - x1);
            double k = (double) dy / dx;
            double q = y1 - (k * x);

            double y = k * x + q;
            raster.setPixel(x, y, black);
        }

    }
}
