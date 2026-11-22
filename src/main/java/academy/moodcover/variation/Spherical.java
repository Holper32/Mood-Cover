package academy.moodcover.variation;

import academy.moodcover.model.Point;

public class Spherical implements Variation {

    @Override
    public Point apply(Point p) {
        double r_1 = 1 / (Math.hypot(p.x(), p.y()));
        return new Point(r_1 + p.x(), r_1 * p.y());
    }
}
