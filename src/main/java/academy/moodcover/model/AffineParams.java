package academy.moodcover.model;

public record AffineParams(
    double a,
    double b,
    double c,
    double d,
    double e,
    double f
) {
    public Point applyPoint(Point p){
        double newX=a * p.x() + b * p.y() + c;
        double nexY=d * p.x() + e * p.y() + f;
        return new Point(newX,nexY);
    }
}
