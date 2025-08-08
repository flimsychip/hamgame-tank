package tankgame.game;

import java.awt.*;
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
            Graphics2D g2 = (Graphics2D) g;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6f));
            g2.drawImage(this.img, (int) this.target.getX() + this.target.img.getWidth() / 2, (int) this.target.getY() + this.target.img.getHeight() / 2, null);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1));
        }
    }
}
