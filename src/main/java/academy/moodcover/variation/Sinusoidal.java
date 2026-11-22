package academy.moodcover.variation;

import academy.moodcover.model.Point;

public class Sinusoidal implements Variation {

    private static final double EPSILON = 1e-10;

    @Override
    public Point apply(Point p) {
        return new Point(Math.sin(p.x()), Math.sin(p.y()));
    }
}
