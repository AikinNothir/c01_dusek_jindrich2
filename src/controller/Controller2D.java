
package controller;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import java.util.List;

import geometry.Line;
import geometry.Point;
import geometry.Polygon;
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

    private final List<Polygon> polygons = new ArrayList<>();
    private Polygon currentPolygon = null;
    private int mouseX, mouseY;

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
            System.out.println("Line");
            drawScene();
        });

        toolbar.getPolygonButton().addActionListener(e -> {
            activeTool = Tool.POLYGON;
            drawing = false;
            System.out.println("Polygon");
            drawScene();
        });

        toolbar.getFillButton().addActionListener(e -> {
            activeTool = Tool.FILL;
            drawing = false;
            System.out.println("Fill");
            drawScene();
        });
    }

    private void initListeners() {
        panel.addMouseListener(new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {
                if (activeTool == Tool.LINE) {
                    if (e.getButton() == MouseEvent.BUTTON1) {
                        startX = e.getX();
                        startY = e.getY();

                        endX = startX;
                        endY = startY;

                        drawing = true;
                        drawScene();
                    }
                }  else if (activeTool == Tool.POLYGON) {

                    if (e.getButton() == MouseEvent.BUTTON1) {
                        if (currentPolygon == null) {
                            currentPolygon = new Polygon();
                        }

                        currentPolygon.addPoint(
                                new Point(e.getX(), e.getY())

                        );
                        System.out.println("Point set at:" + e.getX() + "," + e.getY() );
                        drawScene();
                    }
                    else if (e.getButton() == MouseEvent.BUTTON3) {
                        if (currentPolygon != null) {

                            if (currentPolygon.getPointCount() >= 3) {
                                polygons.add(currentPolygon);
                            }

                            currentPolygon = null;
                            drawScene();
                        }
                    }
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
            @Override
            public void mouseMoved(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();

                if (activeTool == Tool.POLYGON) {
                    drawScene();
                }
            }
        });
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

        for (Polygon polygon : polygons) {
            drawPolygon(polygon, true);
        }

        if (activeTool == Tool.POLYGON && currentPolygon != null) {
            drawPolygon(currentPolygon, false);
        }

        panel.repaint();
    }

    private void drawPolygon(Polygon polygon, boolean closed) {
        LineRasterizer lineRasterizer =
                new LineRasterizerTrivial(panel.getRaster());

        int count = polygon.getPointCount();

        for (int i = 0; i < count - 1; i++) {
            Point a = polygon.getPoint(i);
            Point b = polygon.getPoint(i + 1);

            lineRasterizer.rasterize(
                    a.getX(), a.getY(),
                    b.getX(), b.getY()
            );
        }

        if (closed && count >= 3) {
            Point first = polygon.getPoint(0);
            Point last = polygon.getPoint(count - 1);

            lineRasterizer.rasterize(
                    last.getX(), last.getY(),
                    first.getX(), first.getY()
            );
        }

        if (!closed && count > 0) {
            Point last = polygon.getPoint(count - 1);

            lineRasterizer.rasterize(
                    last.getX(), last.getY(),
                    mouseX, mouseY
            );
        }
    }
}

