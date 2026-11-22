package academy.moodcover.variation;

import academy.moodcover.model.Point;

public class Handkerchief implements Variation {

    @Override
    public Point apply(Point p) {
        double r = Math.hypot(p.x(), p.y());
        double o = Math.atan2(p.x(), p.y());
        double xNew = r * (Math.sin(o + r));
        double yNew = r * (Math.cos(o - r));
        return new Point(xNew, yNew);
    }
}
