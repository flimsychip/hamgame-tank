package tankgame.game;

import java.awt.image.BufferedImage;

public abstract class BreakableObject extends GameObject {
    protected int health;

    protected BreakableObject(float x, float y, BufferedImage img) {
        super(x, y, img);
    }

    protected void damage(int amount) {
        this.health -= amount;
    }

    protected boolean isDestroyed() {
        return this.health <= 0;
    }
}
