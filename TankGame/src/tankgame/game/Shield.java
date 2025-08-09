package tankgame.game;

import tankgame.util.ResourceManager;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

public class Shield extends Powerup {
    protected Shield(float x, float y, BufferedImage img) {
        super(x, y, img);
    }

    @Override
    protected void handleCollision(GameObject by, GameState state) {
        super.handleCollision(by, state);
    }

    @Override
    protected void drawOnto(Graphics g) {
        super.drawOnto(g);
        if(this.pickedUp && this.time > 0) {
            AffineTransform at = AffineTransform.getTranslateInstance(this.target.getX() - this.target.img.getWidth() / 4f, this.target.getY() - this.target.img.getHeight() / 4f);
            at.scale(1.25, 1.25);
            Graphics2D g2 = (Graphics2D) g;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6f));
            g2.drawImage(ResourceManager.getSprite("bigshield"), at, null);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1));
        }
    }
}
