package controller;

import geometry.Line;
import geometry.Point;
import geometry.Polygon;
import rasterize.*;
import view.Panel;
import view.Toolbar;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class Controller2D {

    private enum Tool {LINE, POLYGON, BORDERFILL, BACKGROUNDFILL, SCANLINEFILL, CLIPPING, POLYGONCLIPPING}

    private final Panel panel;
    private final Toolbar toolbar;

    private Tool activeTool = Tool.LINE;

    private int startX, startY;
    private int endX, endY;
    private boolean drawing = false;
    private boolean alignedDrawing = false;

    private final List<Line> lines = new ArrayList<>();
    private final List<Polygon> polygons = new ArrayList<>();
    private final List<Polygon> scanlineFilledPolygons = new ArrayList<>();

    private Polygon currentPolygon = null;
    private boolean polygonPointDrawing = false;
    private int mouseX, mouseY;

    private final List<Point> borderFillPixels = new ArrayList<>();
    private final List<Point> backgroundFillPixels = new ArrayList<>();
    private static final int BOUNDARY_COLOR = 0xFFFFFF;
    private static final int BACKGROUND_FILL_COLOR = 0x0000FF;
    private static final int FILL_COLOR = 0xFF0000;

    //attributes for clipping
    private boolean clippingDrawing = false;
    private boolean clippingRectangleSet = false;

    private int clipStartX;
    private int clipStartY;
    private int clipEndX;
    private int clipEndY;

    private final SutherlandHodgman polygonClipper = new SutherlandHodgman();
    private final Polygon clippingPolygon;

    private final CohenSutherland clipper = new CohenSutherland();

    public Controller2D(Panel panel, Toolbar toolbar) {
        this.panel = panel;
        this.toolbar = toolbar;
        this.clippingPolygon = createClippingPolygon();

        initToolbar(toolbar);
        initListeners();
        initKeyBindings();
        drawScene();
    }


    //toolbar buttons
    private void initToolbar(Toolbar toolbar) {
        toolbar.getLineButton().addActionListener(e -> {
            activeTool = Tool.LINE;
            drawing = false;
            polygonPointDrawing = false;
            drawScene();
        });

        toolbar.getPolygonButton().addActionListener(e -> {
            activeTool = Tool.POLYGON;
            drawing = false;
            polygonPointDrawing = false;
            drawScene();
        });

        toolbar.getBorderFillButton().addActionListener(e -> {
            activeTool = Tool.BORDERFILL;
            drawing = false;
            polygonPointDrawing = false;
            drawScene();
        });

        toolbar.getBackgroundFillButton().addActionListener(e -> {
            activeTool = Tool.BACKGROUNDFILL;
            drawing = false;
            polygonPointDrawing = false;
            drawScene();
        });

        toolbar.getScanlineButton().addActionListener(e -> {
            activeTool = Tool.SCANLINEFILL;
            drawing = false;
            polygonPointDrawing = false;
            drawScene();
        });

        toolbar.getClippingButton().addActionListener(e -> {
            activeTool = Tool.CLIPPING;
            drawing = false;
            polygonPointDrawing = false;
            clippingDrawing = false;
            clippingRectangleSet = false;
            drawScene();
        });

        toolbar.getPolygonClippingButton().addActionListener(e -> {
            activeTool = Tool.POLYGONCLIPPING;
            drawing = false;
            polygonPointDrawing = false;
            clippingDrawing = false;
            clippingRectangleSet = false;
            drawScene();
        });
    }

    //mouse events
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
                        alignedDrawing = false;
                        drawScene();
                    }
                } else if (activeTool == Tool.POLYGON) {
                    if (e.getButton() == MouseEvent.BUTTON1) {
                        if (currentPolygon == null) {
                            currentPolygon = new Polygon();
                        }

                        mouseX = e.getX();
                        mouseY = e.getY();
                        polygonPointDrawing = true;
                        drawScene();

                    } else if (e.getButton() == MouseEvent.BUTTON3) {
                        polygonPointDrawing = false;

                        if (currentPolygon != null) {
                            if (currentPolygon.getPointCount() >= 3) {
                                polygons.add(currentPolygon);
                            }

                            currentPolygon = null;
                            drawScene();
                        }
                    }
                } else if (activeTool == Tool.BORDERFILL) {
                    if (e.getButton() == MouseEvent.BUTTON1) {
                        SeedFillRasterizer seedFillRasterizer = new SeedFillRasterizer(panel.getRaster());

                        borderFillPixels.addAll(seedFillRasterizer.fill(e.getX(), e.getY(), BOUNDARY_COLOR, FILL_COLOR));

                        drawScene();
                    }
                } else if (activeTool == Tool.BACKGROUNDFILL) {
                    if (e.getButton() == MouseEvent.BUTTON1) {
                        SeedFillRasterizer seedFillRasterizer = new SeedFillRasterizer(panel.getRaster());

                        backgroundFillPixels.addAll(seedFillRasterizer.fillBackground(e.getX(), e.getY(), BACKGROUND_FILL_COLOR));

                        drawScene();
                    }
                } else if (activeTool == Tool.SCANLINEFILL) {
                    if (e.getButton() == MouseEvent.BUTTON1) {
                        for (Polygon polygon : polygons) {
                            if (isPointInsidePolygon(e.getX(), e.getY(), polygon)) {
                                if (!scanlineFilledPolygons.contains(polygon)) {
                                    scanlineFilledPolygons.add(polygon);
                                }
                                break;
                            }
                        }

                        drawScene();
                    }
                } else if (activeTool == Tool.CLIPPING) {
                    if (e.getButton() == MouseEvent.BUTTON1) {
                        clipStartX = e.getX();
                        clipStartY = e.getY();
                        clipEndX = clipStartX;
                        clipEndY = clipStartY;

                        clippingDrawing = true;
                        clippingRectangleSet = false;

                        drawScene();
                    }
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (activeTool == Tool.CLIPPING && clippingDrawing &&
                        e.getButton() == MouseEvent.BUTTON1) {

                    clipEndX = e.getX();
                    clipEndY = e.getY();

                    clippingDrawing = false;
                    clippingRectangleSet = true;

                    drawScene();
                    return;
                }

                if (activeTool == Tool.POLYGON && e.getButton() == MouseEvent.BUTTON1 && polygonPointDrawing) {

                    currentPolygon.addPoint(new Point(e.getX(), e.getY()));

                    mouseX = e.getX();
                    mouseY = e.getY();
                    polygonPointDrawing = false;
                    drawScene();
                    return;
                }

                if (activeTool != Tool.LINE || !drawing) {
                    return;
                }

                if (e.getButton() == MouseEvent.BUTTON1) {
                    endX = e.getX();
                    endY = e.getY();

                    if (e.isShiftDown()) {
                        LineRasterizerAligned alignedRasterizer = new LineRasterizerAligned(panel.getRaster());

                        Point alignedPoint = alignedRasterizer.alignPoint(startX, startY, endX, endY);

                        endX = alignedPoint.getX();
                        endY = alignedPoint.getY();
                    }

                    Point start = new Point(startX, startY);
                    Point end = new Point(endX, endY);

                    lines.add(new Line(start, end));

                    drawing = false;
                    drawScene();
                }
            }
        });

        panel.addMouseMotionListener(new MouseMotionAdapter() {

            @Override
            public void mouseDragged(MouseEvent e) {
                if (activeTool == Tool.POLYGON && polygonPointDrawing) {
                    mouseX = e.getX();
                    mouseY = e.getY();
                    drawScene();
                    return;
                }

                if (activeTool == Tool.CLIPPING && clippingDrawing) {
                    clipEndX = e.getX();
                    clipEndY = e.getY();
                    drawScene();
                    return;
                }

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

                if (activeTool == Tool.POLYGON && currentPolygon != null) {
                    drawScene();
                }
            }
        });
    }

    //key events
    private void initKeyBindings() {
        panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_C, 0), "clearCanvas");

        panel.getActionMap().put("clearCanvas", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                clearCanvas();
            }
        });
    }

    //clearing method
    private void clearCanvas() {
        lines.clear();
        polygons.clear();
        scanlineFilledPolygons.clear();

        borderFillPixels.clear();
        backgroundFillPixels.clear();

        currentPolygon = null;

        drawing = false;
        alignedDrawing = false;
        polygonPointDrawing = false;

        clippingDrawing = false;
        clippingRectangleSet = false;

        activeTool = Tool.LINE;
        toolbar.getLineButton().setSelected(true);

        startX = 0;
        startY = 0;
        endX = 0;
        endY = 0;

        mouseX = 0;
        mouseY = 0;

        clipStartX = 0;
        clipStartY = 0;
        clipEndX = 0;
        clipEndY = 0;

        drawScene();
    }

    //rasterizing
    private void drawScene() {
        panel.getRaster().clear();

        //pixels from filling
        for (Point point : borderFillPixels) {
            panel.getRaster().setPixel(point.getX(), point.getY(), FILL_COLOR);
        }
        for (Point point : backgroundFillPixels) {
            panel.getRaster().setPixel(point.getX(), point.getY(), BACKGROUND_FILL_COLOR);
        }

        LineRasterizer lineRasterizer = new LineRasterizerBresenham(panel.getRaster());
        PolygonRasterizer polygonRasterizer = new PolygonRasterizer(panel.getRaster());
        PolygonRasterizer clippingPolygonRasterizer = new PolygonRasterizer(panel.getRaster(), 0x00FF00);
        ScanlineRasterizer scanlineRasterizer = new ScanlineRasterizer(panel.getRaster());

        for (Polygon polygon : scanlineFilledPolygons) {
            scanlineRasterizer.rasterize(polygon, FILL_COLOR);
        }

        for (Line line : lines) {
            if (activeTool == Tool.CLIPPING && clippingRectangleSet) {
                int minX = Math.min(clipStartX, clipEndX);
                int minY = Math.min(clipStartY, clipEndY);
                int maxX = Math.max(clipStartX, clipEndX);
                int maxY = Math.max(clipStartY, clipEndY);

                Line clippedLine = clipper.clip(line, minX, minY, maxX, maxY);

                if (clippedLine != null) {
                    lineRasterizer.rasterize(
                            clippedLine.getStart().getX(),
                            clippedLine.getStart().getY(),
                            clippedLine.getEnd().getX(),
                            clippedLine.getEnd().getY()
                    );
                }
            } else {
                lineRasterizer.rasterize(
                        line.getStart().getX(),
                        line.getStart().getY(),
                        line.getEnd().getX(),
                        line.getEnd().getY()
                );
            }
        }

        if (activeTool == Tool.POLYGONCLIPPING) {
            for (Polygon polygon : polygons) {
                Polygon clippedPolygon = polygonClipper.clip(polygon, clippingPolygon);

                if (clippedPolygon.getPointCount() >= 3) {
                    polygonRasterizer.rasterize(clippedPolygon, true);
                }
            }

            clippingPolygonRasterizer.rasterize(clippingPolygon, true);
        } else {
            for (Polygon polygon : polygons) {
                polygonRasterizer.rasterize(polygon, true);
            }
        }


        if (drawing) {
            if (alignedDrawing) {
                LineRasterizer lineRasterizerAligned = new LineRasterizerAligned(panel.getRaster());

                lineRasterizerAligned.rasterize(startX, startY, endX, endY);
            } else {
                lineRasterizer.rasterize(startX, startY, endX, endY);
            }
        }

        if (activeTool == Tool.POLYGON && currentPolygon != null) {
            Point cursor = polygonPointDrawing ? new Point(mouseX, mouseY) : null;

            polygonRasterizer.rasterize(currentPolygon, false, cursor);
        }

        if (activeTool == Tool.CLIPPING && (clippingDrawing || clippingRectangleSet)) {
            int minX = Math.min(clipStartX, clipEndX);
            int minY = Math.min(clipStartY, clipEndY);
            int maxX = Math.max(clipStartX, clipEndX);
            int maxY = Math.max(clipStartY, clipEndY);

            lineRasterizer.rasterize(minX, minY, maxX, minY);
            lineRasterizer.rasterize(maxX, minY, maxX, maxY);
            lineRasterizer.rasterize(maxX, maxY, minX, maxY);
            lineRasterizer.rasterize(minX, maxY, minX, minY);
        }

        panel.repaint();
    }

    //inside polygon check for Scanline
    private boolean isPointInsidePolygon(int x, int y, Polygon polygon) {
        List<Point> points = polygon.getPoints();
        boolean inside = false;

        for (int i = 0, j = points.size() - 1; i < points.size(); j = i++) {
            Point a = points.get(i);
            Point b = points.get(j);

            if ((a.getY() > y) != (b.getY() > y) &&
                    x < (double) (b.getX() - a.getX()) *
                            (y - a.getY()) / (b.getY() - a.getY()) + a.getX()) {
                inside = !inside;
            }
        }

        return inside;
    }

    //clipping polygon
    private Polygon createClippingPolygon() {
        Polygon polygon = new Polygon();

        polygon.addPoint(new Point(300, 200));
        polygon.addPoint(new Point(800, 200));
        polygon.addPoint(new Point(1000, 450));
        polygon.addPoint(new Point(700, 700));
        polygon.addPoint(new Point(250, 550));

        return polygon;
    }
}