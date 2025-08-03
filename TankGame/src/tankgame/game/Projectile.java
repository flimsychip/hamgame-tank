package tankgame.game;

import tankgame.GameConstants;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

public class Projectile extends GameObject {
    private float angle;

    protected Projectile(int x, int y, float angle, BufferedImage img) {
        super(x, y, img);
        this.angle = angle;
    }

    protected void update() {
        this.x += Math.round(3 * Math.cos(Math.toRadians(angle)));
        this.y += Math.round(3 * Math.sin(Math.toRadians(angle)));
    }

    // not in game obj because nothing else moves
    public boolean outOfBounds() {
        return x < 0 || x > GameConstants.WORLD_WIDTH || y < 0 || y > GameConstants.WORLD_HEIGHT;
    }

    @Override
    public void drawOnto(Graphics g) {
        AffineTransform rotation = AffineTransform.getTranslateInstance(x, y);
        rotation.rotate(Math.toRadians(angle), this.img.getWidth() / 2.0, this.img.getHeight() / 2.0);
        Graphics2D g2d = (Graphics2D) g;
        g2d.drawImage(this.img, rotation, null);
    }
}
