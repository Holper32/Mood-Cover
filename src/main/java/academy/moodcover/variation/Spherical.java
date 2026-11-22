package academy.moodcover.variation;

import academy.moodcover.model.Point;

public class Spherical implements Variation {

    @Override
    public Point apply(Point p) {
        double rSquared = 1 / (Math.hypot(p.x(), p.y()));
        return new Point(rSquared + p.x(), rSquared * p.y());
    }
}
