package controller;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

import rasterize.LineRasterizerAligned;
import view.Panel;
import rasterize.LineRasterizer;
import rasterize.LineRasterizerTrivial;
import rasterize.LineRasterizerGraphics;

public class Controller2D {
    private final Panel panel;
    private int startX, startY;
    private int endX, endY;

    private boolean drawing = false;

    public Controller2D(Panel panel) {
        this.panel = panel;

        initListeners();
        drawScene();
    }

    private void initListeners() {
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                startX = e.getX();
                startY = e.getY();
                endX = startX;
                endY = startY;
                drawing = true;
                drawScene();
            }


            public void mouseReleased(MouseEvent e) {
                endX = e.getX();
                endY = e.getY();
                drawing = false;
                panel.repaint();
            }
        });
        panel.addMouseMotionListener(new  MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                endX = e.getX();
                endY = e.getY();
                panel.repaint();
                drawScene();
            }}
        );
    }


    private void drawScene() {
        panel.getRaster().clear();
        LineRasterizer lineRasterizer =
                new LineRasterizerTrivial(panel.getRaster());
        LineRasterizer lineRasterizerAligned =
                new LineRasterizerAligned(panel.getRaster());
        if (drawing) {
            lineRasterizer.rasterize(startX,startY,endX, endY);
        } //else if (drawing &&  )
        panel.repaint();
    }
}
