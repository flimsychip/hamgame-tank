package tankgame.util;

import tankgame.game.GameObject;

import java.awt.*;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.function.Supplier;

public class Animation {
    private final Supplier<Point2D.Float> posFunc;
    private List<BufferedImage> frames;
    private int currentFrame;
    private long delay = 30;
    private long lastFrameTime = 0;
    private boolean running = false;

    public Animation(Supplier<Point2D.Float> posFunc, List<BufferedImage> frames) {
        this.posFunc = posFunc;
        this.frames = frames;
        this.currentFrame = 0;
        this.running = true;
    }

    public boolean isRunning() {
        return this.running;
    }

    public void update() {
        if(System.currentTimeMillis() > this.lastFrameTime + this.delay) {
            this.lastFrameTime = System.currentTimeMillis();
            this.currentFrame++;
            if(this.currentFrame == this.frames.size()) {
                this.running = false;
            }
        }
    }

    public void render(Graphics g) {
        if(this.running) {
            Point2D.Float pos = this.posFunc.get();
            BufferedImage frame = this.frames.get(this.currentFrame);
            g.drawImage(frame, (int) (pos.x - frame.getWidth() / 2f), (int) (pos.y - frame.getHeight() / 2f), null);
        }
    }
}
