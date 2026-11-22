package academy.moodcover.model;

public class Pixel {
    private int hitCount;
    private double sumR;
    private double sumG;
    private double sumB;

    public void addHit(RgbColor color) {
        this.hitCount++;
        this.sumR += color.r();
        this.sumG += color.g();
        this.sumB += color.b();
    }

    public void merge(Pixel other) {
        this.hitCount += other.hitCount;
        this.sumR += other.sumR;
        this.sumG += other.sumG;
        this.sumB += other.sumB;
    }

    public int getHitCount() {
        return hitCount;
    }

    public double getSumR() {
        return sumR;
    }

    public double getSumG() {
        return sumG;
    }

    public double getSumB() {
        return sumB;
    }
}
