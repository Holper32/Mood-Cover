package academy.moodcover.variation;

import academy.moodcover.model.Point;

public class Sinusoidal implements Variation {

    @Override
    public Point apply(Point p) {
        return new Point(Math.sin(p.x()), Math.sin(p.y()));
    }
}
