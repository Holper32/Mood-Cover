package academy.moodcover.variation;

import academy.moodcover.model.Point;

public class Horseshoe implements Variation {

    private static final double EPSILON = 1e-10;

    @Override
    public Point apply(Point p) {
        double r = Math.hypot(p.x(), p.y());
        if (r < EPSILON) {
            return new Point(0, 0);
        }
        double xNew = ((p.x() - p.y()) * (p.x() + p.y())) / r;
        double yNew = (2.0 * p.x() * p.y()) / r;
        return new Point(xNew, yNew);
    }
}
