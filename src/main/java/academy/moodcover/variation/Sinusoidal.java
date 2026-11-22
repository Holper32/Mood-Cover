package academy.moodcover.variation;

import academy.moodcover.model.Point;

public class Sinusoidal implements Variation {

    @Override
    public Point apply(Point p) {
        double r2 = p.x() * p.x() + p.y() * p.y();
        if (r2 < 1e-10) {
            return new Point(0, 0);
        }
        return new Point(p.x() / r2, p.y() / r2);
    }
}
