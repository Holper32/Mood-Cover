package academy.moodcover.variation;

import academy.moodcover.model.Point;

public class Swirl implements Variation {

    @Override
    public Point apply(Point p) {
        double r2 = p.x() * p.x() + p.y() * p.y();
        double xNew = p.x() * Math.sin(r2) - p.y() * Math.cos(r2);
        double yNew = p.x() * Math.cos(r2) + p.y() * Math.sin(r2);
        return new Point(xNew, yNew);
    }
}
