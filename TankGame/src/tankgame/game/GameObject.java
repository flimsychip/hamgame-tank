package tankgame.game;

import tankgame.util.ResourceManager;

import java.awt.*;
import java.awt.image.BufferedImage;

public abstract class GameObject {
    protected float x;
    protected float y;
    protected BufferedImage img;
    protected Rectangle hitbox;

    protected GameObject(float x, float y, BufferedImage img) {
        this.x = x;
        this.y = y;
        this.img = img;
        this.hitbox = new Rectangle((int) x, (int) y, img.getWidth(), img.getHeight());
    }

    public static GameObject newInstance(String type, int x, int y) {
        return switch(type) {
            case "1" -> new UnbreakableWall(x, y, ResourceManager.getSprite("unbreakable"));
            case "2" -> new BreakableWall(x, y, ResourceManager.getSprite("breakable"));
            case "3" -> new Speed(x, y, ResourceManager.getSprite("speed"));
            case "4" -> new ExtraLife(x, y, ResourceManager.getSprite("life"));
            case "5" -> new Spray(x, y, ResourceManager.getSprite("spray"));
            case "6" -> new Shield(x, y, ResourceManager.getSprite("shield"));
            default -> throw new IllegalArgumentException("unknown object type: " + type);
        };
    }

    public float getX() { return this.x; }

    public float getY() { return this.y; }

    protected Rectangle getHitbox() { return this.hitbox.getBounds(); }

    protected abstract void handleCollision(GameObject by, GameState state);

    protected void drawOnto(Graphics g) {
        g.drawImage(this.img, (int) this.x, (int) this.y, null);
    }
}
