package pharmacie;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.imageio.ImageIO;
import javax.swing.JComponent;

/** Logo PharmaCare : image PNG avec fond transparent, sans dependance externe.
 * L'image est placee dans assets/logo_pharmacare.png (racine du projet).
 */
public final class LogoMark extends JComponent {
    private static final BufferedImage SOURCE = load();

    public LogoMark(int size) {
        Dimension dimension = new Dimension(size, size);
        setPreferredSize(dimension);
        setMinimumSize(dimension);
        setMaximumSize(dimension);
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            setup(g);
            g.drawImage(SOURCE, 0, 0, getWidth(), getHeight(), null);
        } finally {
            g.dispose();
        }
    }

    /** Image de fenetre utilisee par LoginFrame et MainFrame. */
    public static BufferedImage icon(int size) {
        BufferedImage output = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = output.createGraphics();
        try {
            setup(g);
            g.drawImage(SOURCE, 0, 0, size, size, null);
        } finally {
            g.dispose();
        }
        return output;
    }

    private static void setup(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);
    }

    private static BufferedImage load() {
        // For future packaging as a jar, when resources are on the classpath.
        try (InputStream input = LogoMark.class.getResourceAsStream("/pharmacie/logo_pharmacare.png")) {
            if (input != null) {
                BufferedImage image = ImageIO.read(input);
                if (image != null) return image;
            }
        } catch (IOException ignored) {
            // Fall back to the assets folder used by run.sh and run.bat.
        }
        Path file = Paths.get("assets", "logo_pharmacare.png");
        if (Files.isRegularFile(file)) {
            try {
                BufferedImage image = ImageIO.read(file.toFile());
                if (image != null) return image;
            } catch (IOException ignored) {
                // Draw a minimal fallback below.
            }
        }
        BufferedImage fallback = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = fallback.createGraphics();
        try {
            g.setColor(new java.awt.Color(0x08766F));
            g.fillRoundRect(27, 8, 10, 48, 5, 5);
            g.fillRoundRect(8, 27, 48, 10, 5, 5);
        } finally {
            g.dispose();
        }
        return fallback;
    }
}
