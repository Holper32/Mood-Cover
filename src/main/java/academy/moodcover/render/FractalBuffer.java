package academy.moodcover.render;

import academy.moodcover.model.Pixel;
import academy.moodcover.model.RgbColor;
import java.awt.image.BufferedImage;

public class FractalBuffer {

    private static final double GAMMA = 2.2;
    private static final int MAX_CHANNEL_VALUE = 255;
    private static final int RED_SHIFT = 16;
    private static final int GREEN_SHIFT = 8;

    private final int width;
    private final int height;
    private final Pixel[][] pixels;

    public FractalBuffer(int width, int height) {
        this.width = width;
        this.height = height;
        this.pixels = new Pixel[width][height];
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                this.pixels[i][j] = new Pixel();
            }
        }
    }

    public void addHit(int px, int py, RgbColor color) {
        if (px < 0 || px >= width || py < 0 || py >= height) {
            return;
        }
        pixels[px][py].addHit(color);
    }

    public void merge(FractalBuffer other) {
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                pixels[i][j].merge(other.pixels[i][j]);
            }
        }
    }

    public BufferedImage toBufferedImage() {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        int maxHits = findMaxHitCount();
        if (maxHits == 0) {
            return image;
        }

        double logMax = Math.log10(maxHits);

        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                Pixel pixel = pixels[i][j];
                int hits = pixel.getHitCount();
                if (hits == 0) {
                    continue;
                }

                double avgR = pixel.getSumR() / hits;
                double avgG = pixel.getSumG() / hits;
                double avgB = pixel.getSumB() / hits;

                double alpha = (maxHits == 1) ? 1.0 : Math.log10(hits) / logMax;
                alpha = Math.pow(alpha, 1.0 / GAMMA);

                int r = (int) Math.clamp(Math.round(avgR * alpha * MAX_CHANNEL_VALUE), 0, MAX_CHANNEL_VALUE);
                int g = (int) Math.clamp(Math.round(avgG * alpha * MAX_CHANNEL_VALUE), 0, MAX_CHANNEL_VALUE);
                int b = (int) Math.clamp(Math.round(avgB * alpha * MAX_CHANNEL_VALUE), 0, MAX_CHANNEL_VALUE);

                int rgb = (r << RED_SHIFT) | (g << GREEN_SHIFT) | b;
                image.setRGB(i, j, rgb);
            }
        }
        return image;
    }

    private int findMaxHitCount() {
        int maxHit = 0;
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                maxHit = Math.max(maxHit, pixels[i][j].getHitCount());
            }
        }
        return maxHit;
    }
}
