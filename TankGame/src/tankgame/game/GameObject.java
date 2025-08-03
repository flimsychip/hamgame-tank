package tankgame.game;

import tankgame.util.ResourceManager;

import java.awt.*;
import java.awt.image.BufferedImage;

public abstract class GameObject {
    protected float x;
    protected float y;
    protected BufferedImage img;

    protected GameObject(float x, float y, BufferedImage img) {
        this.x = x;
        this.y = y;
        this.img = img;
    }

    public static GameObject newInstance(String type, int x, int y) {
        return switch(type) {
            case "1" -> new UnbreakableWall(x, y, ResourceManager.getSprite("unbreakable"));
            case "2" -> new BreakableWall(x, y, ResourceManager.getSprite("unbreakable"));
            default -> throw new IllegalArgumentException("unknown object type: " + type);
        };
    }

    public float getX() { return this.x; }

    public float getY() { return this.y; }

    public void drawOnto(Graphics g) {
        g.drawImage(this.img, (int) this.x, (int) this.y, null);
    }
}
