package academy.moodcover.variation;

import academy.moodcover.model.Point;

public class Linear implements Variation {
    @Override
    public Point apply(Point p) {
        return new Point(p.x(), p.y());
    }
}
