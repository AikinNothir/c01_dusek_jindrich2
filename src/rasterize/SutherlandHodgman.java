
package rasterize;

import geometry.Point;
import geometry.Polygon;

import java.util.ArrayList;
import java.util.List;

public class SutherlandHodgman {

    private static class Vertex {
        double x;
        double y;

        Vertex(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }

    public Polygon clip(Polygon subject, Polygon clipping) {
        List<Vertex> output = new ArrayList<>();
        List<Point> subjectPoints = subject.getPoints();
        List<Point> clippingPoints = clipping.getPoints();

        if (subjectPoints.size() < 3 || clippingPoints.size() < 3) {
            return new Polygon();
        }

        for (Point point : subjectPoints) {
            output.add(new Vertex(point.getX(), point.getY()));
        }

        double orientation = getOrientation(clippingPoints);

        for (int i = 0; i < clippingPoints.size(); i++) {
            Point a = clippingPoints.get(i);
            Point b = clippingPoints.get((i + 1) % clippingPoints.size());

            List<Vertex> input = output;
            output = new ArrayList<>();

            if (input.isEmpty()) {
                break;
            }

            Vertex previous = input.get(input.size() - 1);

            for (Vertex current : input) {
                boolean previousInside = isInside(previous, a, b, orientation);
                boolean currentInside = isInside(current, a, b, orientation);

                if (currentInside) {
                    if (!previousInside) {
                        output.add(intersection(previous, current, a, b));
                    }
                    output.add(current);
                } else if (previousInside) {
                    output.add(intersection(previous, current, a, b));
                }

                previous = current;
            }
        }

        Polygon result = new Polygon();

        for (Vertex vertex : output) {
            result.addPoint(new Point(
                    (int) Math.round(vertex.x),
                    (int) Math.round(vertex.y)
            ));
        }

        return result;
    }

    private boolean isInside(Vertex point, Point a, Point b, double orientation) {
        double cross = (b.getX() - a.getX()) * (point.y - a.getY())
                - (b.getY() - a.getY()) * (point.x - a.getX());

        return cross * orientation >= -0.000001;
    }

    private Vertex intersection(Vertex start, Vertex end, Point a, Point b) {
        double edgeX = b.getX() - a.getX();
        double edgeY = b.getY() - a.getY();

        double segmentX = end.x - start.x;
        double segmentY = end.y - start.y;

        double denominator = edgeX * segmentY - edgeY * segmentX;

        if (Math.abs(denominator) < 0.000001) {
            return new Vertex(start.x, start.y);
        }

        double t = (edgeX * (a.getY() - start.y)
                - edgeY * (a.getX() - start.x)) / denominator;

        return new Vertex(
                start.x + t * segmentX,
                start.y + t * segmentY
        );
    }

    private double getOrientation(List<Point> points) {
        double area = 0;

        for (int i = 0; i < points.size(); i++) {
            Point a = points.get(i);
            Point b = points.get((i + 1) % points.size());

            area += (double) a.getX() * b.getY()
                    - (double) b.getX() * a.getY();
        }

        return area >= 0 ? 1 : -1;
    }
}
