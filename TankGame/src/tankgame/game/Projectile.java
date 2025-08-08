package tankgame.game;

import tankgame.GameConstants;
import tankgame.util.ResourceManager;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

public class Projectile extends GameObject implements Movable {
    private float angle;
    private int ownerID;

    protected Projectile(int id, int x, int y, float angle, BufferedImage img) {
        super(x, y, img);
        this.ownerID = id;
        this.angle = angle;
    }

    protected int getOwnerID() {
        return this.ownerID;
    }

    @Override
    public void update(GameState state) {
        this.x += Math.round(4 * Math.cos(Math.toRadians(angle)));
        this.y += Math.round(4 * Math.sin(Math.toRadians(angle)));
        this.hitbox.setLocation((int) this.x, (int) this.y);
        if(this.x < 0 || this.x > GameConstants.WORLD_WIDTH || this.y < 0 || this.y > GameConstants.WORLD_HEIGHT) {
            state.remove(this);
        }
    }

    @Override
    protected void handleCollision(GameObject by, GameState state) {
        if(by instanceof Tank t && t.getID() == this.ownerID) { return; }
        if(by instanceof Powerup) { return; }

        ResourceManager.getSound("bullethit").play(0.2f);
        state.remove(this);
        if(by instanceof BreakableObject b) {
            b.damage(1);
            b.handleCollision(this, state);
        }
    }

    @Override
    protected void drawOnto(Graphics g) {
        AffineTransform rotation = AffineTransform.getTranslateInstance(x, y);
        rotation.rotate(Math.toRadians(angle), this.img.getWidth() / 2.0, this.img.getHeight() / 2.0);
        Graphics2D g2d = (Graphics2D) g;
        g2d.drawImage(this.img, rotation, null);
    }
}
