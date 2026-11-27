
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
import view.Panel;
import view.Toolbar;

public class Controller2D {

    private enum Tool {
        LINE,
        POLYGON,
        FILL
    }

    private final Panel panel;
    private Tool activeTool = Tool.LINE;

    private int startX, startY;
    private int endX, endY;

    private boolean drawing = false;
    private boolean alignedDrawing = false;

    private final List<Line> lines = new ArrayList<>();

    public Controller2D(Panel panel, Toolbar toolbar) {
        this.panel = panel;

        initToolbar(toolbar);
        initListeners();
        drawScene();
    }

    private void initToolbar(Toolbar toolbar) {
        toolbar.getLineButton().addActionListener(e -> {
            activeTool = Tool.LINE;
            drawing = false;
            drawScene();
        });

        toolbar.getPolygonButton().addActionListener(e -> {
            activeTool = Tool.POLYGON;
            drawing = false;
            drawScene();
        });

        toolbar.getFillButton().addActionListener(e -> {
            activeTool = Tool.FILL;
            drawing = false;
            drawScene();
        });
    }

    private void initListeners() {
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (activeTool != Tool.LINE) {
                    return;
                }

                if (e.getButton() == MouseEvent.BUTTON1) {
                    startX = e.getX();
                    startY = e.getY();

                    endX = startX;
                    endY = startY;

                    drawing = true;
                    drawScene();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (activeTool != Tool.LINE || !drawing) {
                    return;
                }

                if (e.getButton() == MouseEvent.BUTTON1) {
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
            }
        });

        panel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (activeTool != Tool.LINE || !drawing) {
                    return;
                }

                endX = e.getX();
                endY = e.getY();

                alignedDrawing = e.isShiftDown();

                drawScene();
            }
        });
    }

    private void drawScene() {
        panel.getRaster().clear();

        LineRasterizer lineRasterizer =
                new LineRasterizerTrivial(panel.getRaster());

        // Vykreslení uložených úseček
        for (Line line : lines) {
            lineRasterizer.rasterize(
                    line.getStart().getX(),
                    line.getStart().getY(),
                    line.getEnd().getX(),
                    line.getEnd().getY()
            );
        }

        // Vykreslení právě kreslené úsečky
        if (drawing) {
            if (alignedDrawing) {
                LineRasterizer lineRasterizerAligned =
                        new LineRasterizerAligned(panel.getRaster());

                lineRasterizerAligned.rasterize(
                        startX, startY, endX, endY
                );
            } else {
                lineRasterizer.rasterize(
                        startX, startY, endX, endY
                );
            }
        }

        panel.repaint();
    }
}
