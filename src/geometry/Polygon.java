package geometry;

import java.util.ArrayList;
import java.util.List;

public class Polygon {
    private final List<Point> points;

    public Polygon() {
        points = new ArrayList<>();
    }

    public void addPoint(Point point) {
        if (point == null) {
            throw new IllegalArgumentException("Point cannot be null");
        }
        points.add(point);
    }

    public void removePoint(int index) {
        points.remove(index);
    }

    public Point getPoint(int index) {
        return points.get(index);
    }

    public List<Point> getPoints() {
        return points;
    }

    public int getPointCount() {
        return points.size();
    }
}
