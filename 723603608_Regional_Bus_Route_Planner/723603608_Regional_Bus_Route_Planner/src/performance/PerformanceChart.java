package performance;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import javax.imageio.ImageIO;

public class PerformanceChart {
    private static final Color INK = new Color(0x152D43);
    private static final Color TEAL = new Color(0x007975);
    private static final Color ORANGE = new Color(0xBE561B);

    private static int x(int n) {
        return 155 + (int) (945 * Math.log(n / 100.0) / Math.log(500));
    }

    private static int y(double ms, int low, int high) {
        return 585 - (int) (390 * (Math.log10(ms) - low) / (high - low));
    }

    public static void save(Path file, int[] sizes, double[] means, double[] reference) throws IOException {
        BufferedImage image = new BufferedImage(1280, 740, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, 1280, 740);
        g.setColor(INK);
        g.setFont(new Font("SansSerif", Font.BOLD, 36));
        g.drawString("Dijkstra running time by network size", 56, 59);
        g.setFont(new Font("SansSerif", Font.PLAIN, 20));
        g.drawString("Travel time from stop 1 to all stops   /   3 graphs per size   /   10 timed runs per graph", 58, 99);
        g.drawString("Time (ms)", 55, 157);
        g.setColor(TEAL);
        g.drawString("Measured mean", 420, 157);
        g.setColor(ORANGE);
        g.drawString("Dashed line: (V + E) log V scaled to 100 stops", 630, 157);
        int low = 0, high = 1;
        for (int i = 0; i < sizes.length; i++) {
            low = Math.min(low, (int)Math.floor(Math.log10(Math.min(means[i], reference[i]))));
            high = Math.max(high, (int)Math.ceil(Math.log10(Math.max(means[i], reference[i]))));
        }
        for (int e = low; e <= high; e++) {
            int row = y(Math.pow(10, e), low, high);
            g.setColor(new Color(0xDAE4E9));
            g.drawLine(140, row, 1220, row);
            g.setColor(INK);
            g.drawString(String.format(Locale.ROOT, "%." + Math.max(0, -e) + "f", Math.pow(10, e)), 52, row + 7);
        }
        for (int n : sizes) g.drawString(String.format(Locale.US, "%,d", n), x(n)-23, 628);
        g.drawString("Number of stops (V)", 532, 673);
        g.drawString("Both axes use logarithmic scales. Each graph has 3V two-way roads and 6V directed edges (E).", 58, 717);
        for (double[] series : new double[][] {reference, means}) {
            boolean actual = series == means;
            g.setColor(actual ? TEAL : ORANGE);
            g.setStroke(actual ? new BasicStroke(4) :
                    new BasicStroke(3, 0, 0, 10, new float[] {10, 8}, 0));
            for (int i = 1; i < sizes.length; i++) {
                g.drawLine(x(sizes[i-1]), y(series[i-1], low, high), x(sizes[i]), y(series[i], low, high));
            }
        }
        g.setFont(new Font("SansSerif", Font.BOLD, 19));
        for (int i = 0; i < sizes.length; i++) {
            int px = x(sizes[i]), py = y(means[i], low, high);
            g.fillOval(px-7, py-7, 14, 14);
            g.drawString(String.format(Locale.ROOT, "%.4f", means[i]), px+14, py+19);
        }
        g.dispose();
        ImageIO.write(image, "png", file.toFile());
    }
}
