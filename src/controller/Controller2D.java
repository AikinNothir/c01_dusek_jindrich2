package controller;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import java.util.List;


import geometry.Line;
import geometry.Point;
import rasterize.LineRasterizer;
import rasterize.LineRasterizerAligned;
import rasterize.LineRasterizerTrivial;
import rasterize.LineRasterizerGraphics;
import view.Panel;

public class Controller2D {
    private final Panel panel;
    private int startX, startY;
    private int endX, endY;

    private boolean drawing = false;
    private boolean alignedDrawing = false;

    private final List<Line> lines = new ArrayList<>();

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

                Point start = new Point(startX, startY);
                if (e.isShiftDown()) {
                    int dx = endX - startX;
                    int dy = endY - startY;

                    if (Math.abs(dx) > Math.abs(dy)) {
                        endY = startY;
                    } else {
                        endX = startX;
                    }
                }
                Point end = new Point(endX, endY);

                Line line = new Line(start, end);
                lines.add(line);

                drawing = false;
                drawScene();


            }
        });
        panel.addMouseMotionListener(new  MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                endX = e.getX();
                endY = e.getY();

                alignedDrawing = e.isShiftDown();

                drawScene();
            }}
        );
    }


    private void drawScene() {
        panel.getRaster().clear();
        LineRasterizer lineRasterizer =
                new LineRasterizerTrivial(panel.getRaster());
        for (Line line : lines) {
            lineRasterizer.rasterize(
                    line.getStart().getX(),
                    line.getStart().getY(),
                    line.getEnd().getX(),
                    line.getEnd().getY()
            );
        }

        LineRasterizer lineRasterizerAligned =
                new LineRasterizerAligned(panel.getRaster());
        if (drawing) {
            if (alignedDrawing) {
                lineRasterizerAligned.rasterize(startX, startY, endX, endY);
            } else {
                lineRasterizer.rasterize(startX, startY, endX, endY);
            }

        }
        panel.repaint();
    }
}
