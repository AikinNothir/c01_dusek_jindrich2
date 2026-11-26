package controller;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

import view.Panel;
import rasterize.LineRasterizer;
import rasterize.LineRasterizerTrivial;
import rasterize.LineRasterizerGraphics;

public class Controller2D {
    private final Panel panel;

    public Controller2D(Panel panel) {
        this.panel = panel;

        initListeners();
        drawScene();
    }

    private void initListeners() {
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {

            }
        });
    }

    private void drawScene() {
        panel.getRaster().clear();

        LineRasterizer lineRasterizer =
                new LineRasterizerTrivial(panel.getRaster());

        lineRasterizer.rasterize(100, 100, 100, 150);
        lineRasterizer.rasterize(100, 150, 150, 150);
        lineRasterizer.rasterize(150, 150, 150, 100);
        lineRasterizer.rasterize(150, 100, 100, 100);


        panel.repaint();
    }
}
