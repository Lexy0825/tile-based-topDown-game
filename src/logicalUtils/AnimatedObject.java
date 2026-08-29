package logicalUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import logicalUtils.*;

public class AnimatedObject {

    private final int frameCount;
    private final BufferedImage[] frames;

    private int currentFrame = 0;
    private long lastFrameTime = 0;
    private final int frameDelay; // ms tra un frame e l'altro

    private final String name;
    private final String relativePath;
    private final String ext;

    public AnimatedObject(String name, int frameCount, String relativePath, String typeOfExt, int frameDelay) throws Exception {

        if (frameCount < 2) {
            throw new IllegalArgumentException("Oggetto non animato: servono almeno 2 frame.");
        }

        this.name = name;
        this.frameCount = frameCount;
        this.relativePath = relativePath;
        this.ext = "." + typeOfExt;
        this.frameDelay = frameDelay;

        frames = new BufferedImage[frameCount];

        for (int i = 0; i < frameCount; i++) {

            String path = relativePath + name + (i + 1) + ext;

            var url = AnimatedObject.class.getResource(path);

            if (url == null) {
                throw new RuntimeException("File non trovato: " + path);
            }

            frames[i] = ImageIO.read(url);
        }
    }

    // Aggiorna l’animazione in base al tempo
    public void update() {
        long now = System.currentTimeMillis();

        if (now - lastFrameTime > frameDelay) {
            currentFrame = (currentFrame + 1) % frameCount;
            lastFrameTime = now;
        }
    }

    // Restituisce il frame corrente
    public BufferedImage getCurrentFrame() {
        return frames[currentFrame];
    }

    public int getCurrentIndex() {
        return currentFrame;
    }

    public int getFrameCount() {
        return frameCount;
    }
}
