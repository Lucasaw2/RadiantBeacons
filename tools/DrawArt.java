import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Draws the mod icon (512x512) and the CurseForge banner (1200x300) from original pixel art: a beacon on a pyramid
 * made of mixed minerals (the idea of the mod), with its light beam. Nothing is taken from the game files.
 * Run from the repository root:  java tools/DrawArt.java <icon.png> <banner.png>
 */
public class DrawArt {
    private static final int GRID = 32;

    // Mineral blocks: base, light edge, dark edge
    private static final int[] IRON = {0xD6D6D6, 0xFFFFFF, 0x9C9C9C};
    private static final int[] GOLD = {0xF4CB35, 0xFFF0A0, 0xC08A14};
    private static final int[] EMERALD = {0x3FCF68, 0x9DF4B5, 0x1D8A3D};
    private static final int[] DIAMOND = {0x5CE0D8, 0xC6FFFB, 0x27A098};
    private static final int[] NETHERITE = {0x4B4146, 0x716469, 0x2C2629};

    public static void main(String[] args) throws Exception {
        BufferedImage art = pixelArt();

        BufferedImage icon = new BufferedImage(512, 512, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = icon.createGraphics();
        sky(g, 512, 512);
        stars(g, 512, 512, 16, 7, 8);
        glow(g, 256, 232, 190);
        beamGlow(g, 256, 0, 280, 96);
        g.drawImage(art, 0, 0, 512, 512, null);
        g.dispose();
        write(icon, args[0]);

        BufferedImage banner = new BufferedImage(1200, 300, BufferedImage.TYPE_INT_ARGB);
        Graphics2D b = banner.createGraphics();
        sky(b, 1200, 300);
        stars(b, 1200, 300, 40, 21, 4);
        glow(b, 136, 132, 120);
        glow(b, 1064, 132, 120);
        beamGlow(b, 136, 0, 162, 48);
        beamGlow(b, 1064, 0, 162, 48);
        b.drawImage(art, 8, 22, 256, 256, null);
        BufferedImage mirrored = new BufferedImage(GRID, GRID, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < GRID; y++) for (int x = 0; x < GRID; x++) mirrored.setRGB(x, y, art.getRGB(GRID - 1 - x, y));
        b.drawImage(mirrored, 936, 22, 256, 256, null);
        b.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        text(b, "Radiant Beacons", new Font("Segoe UI Black", Font.BOLD, 72), 150, 0xFFE27A, 4);
        text(b, "Mixed pyramids  -  5th layer  -  Area effects  -  Netherite",
                new Font("Segoe UI", Font.BOLD, 21), 200, 0xD8F6FF, 2);
        b.dispose();
        write(banner, args[1]);
    }

    /** The 32x32 pixel art, on a transparent background. */
    private static BufferedImage pixelArt() {
        BufferedImage a = new BufferedImage(GRID, GRID, BufferedImage.TYPE_INT_ARGB);
        // Light beam (2 pixels wide, with a soft halo) from the top of the image down to the beacon
        for (int y = 0; y <= 12; y++) {
            set(a, 14, y, 0x5FD6E8, 110);
            set(a, 17, y, 0x5FD6E8, 110);
            set(a, 15, y, 0xC8F8FF, 255);
            set(a, 16, y, 0xFFFFFF, 255);
        }
        // Beacon block (4x4): glass frame, bright core, obsidian base
        for (int y = 13; y <= 16; y++) for (int x = 14; x <= 17; x++) set(a, x, y, 0x9FEFF5, 255);
        set(a, 15, 14, 0xFFFFFF, 255); set(a, 16, 14, 0xFFFFFF, 255);
        set(a, 15, 15, 0xE6FFFF, 255); set(a, 16, 15, 0xE6FFFF, 255);
        for (int x = 14; x <= 17; x++) set(a, x, 16, 0x2A1F3D, 255);
        set(a, 14, 13, 0xFFFFFF, 255); set(a, 17, 15, 0x5FC9D6, 255);
        // Pyramid: 3 layers of 4x4 mineral blocks, mixed like a real Radiant Beacons pyramid
        int[][][] layers = {
                {EMERALD, DIAMOND, GOLD},
                {IRON, GOLD, NETHERITE, EMERALD, DIAMOND},
                {DIAMOND, EMERALD, IRON, GOLD, IRON, NETHERITE, EMERALD}};
        for (int layer = 0; layer < layers.length; layer++) {
            int count = layers[layer].length;
            int left = 16 - count * 2;
            int top = 17 + layer * 4;
            for (int i = 0; i < count; i++) block(a, left + i * 4, top, layers[layer][i]);
        }
        // Dark ground line under the pyramid
        for (int x = 0; x < GRID; x++) set(a, x, 29, 0x101626, 255);
        return a;
    }

    private static void block(BufferedImage a, int x0, int y0, int[] c) {
        for (int y = 0; y < 4; y++) {
            for (int x = 0; x < 4; x++) {
                int color = c[0];
                if (y == 0 || x == 0) color = c[1];
                if (y == 3 || x == 3) color = c[2];
                set(a, x0 + x, y0 + y, color, 255);
            }
        }
        set(a, x0 + 1, y0 + 1, c[1], 255); // small shine
    }

    private static void set(BufferedImage a, int x, int y, int rgb, int alpha) {
        a.setRGB(x, y, (alpha << 24) | rgb);
    }

    private static void sky(Graphics2D g, int w, int h) {
        g.setPaint(new GradientPaint(0, 0, new Color(0x070B1E), 0, h, new Color(0x1C2B52)));
        g.fillRect(0, 0, w, h);
    }

    private static void stars(Graphics2D g, int w, int h, int count, long seed, int maxSize) {
        java.util.Random r = new java.util.Random(seed);
        for (int i = 0; i < count; i++) {
            int size = r.nextInt(3) < 2 ? 4 : maxSize;
            g.setColor(new Color(255, 255, 255, 120 + r.nextInt(120)));
            g.fillRect(r.nextInt(w / 4) * 4, r.nextInt(h * 3 / 5 / 4) * 4, size, size);
        }
    }

    private static void glow(Graphics2D g, int cx, int cy, int radius) {
        g.setPaint(new RadialGradientPaint(cx, cy, radius, new float[]{0f, 1f},
                new Color[]{new Color(120, 230, 255, 120), new Color(120, 230, 255, 0)}));
        g.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);
    }

    /** A soft vertical light around the beam, brightest in the middle. */
    private static void beamGlow(Graphics2D g, int cx, int top, int bottom, int halfWidth) {
        Color clear = new Color(120, 230, 255, 0);
        g.setPaint(new LinearGradientPaint(cx - halfWidth, 0, cx + halfWidth, 0, new float[]{0f, 0.5f, 1f},
                new Color[]{clear, new Color(120, 230, 255, 90), clear}));
        g.fillRect(cx - halfWidth, top, halfWidth * 2, bottom - top);
    }

    private static void text(Graphics2D g, String s, Font font, int y, int rgb, int shadow) {
        g.setFont(font);
        int x = (1200 - g.getFontMetrics().stringWidth(s)) / 2;
        g.setColor(new Color(0x05081A));
        g.drawString(s, x + shadow, y + shadow);
        g.setColor(new Color(rgb));
        g.drawString(s, x, y);
    }

    private static void write(BufferedImage image, String path) throws Exception {
        File file = new File(path);
        if (file.getParentFile() != null) file.getParentFile().mkdirs();
        ImageIO.write(image, "png", file);
    }
}
