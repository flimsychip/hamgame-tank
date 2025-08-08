package tankgame.game;

import java.awt.image.BufferedImage;

public class Spray extends Powerup {
    protected Spray(float x, float y, BufferedImage img) {
        super(x, y, img);
    }

    @Override
    protected void updateEffect() {
        this.time--;
        if(this.time <= 0) {
            this.target.setCD(300);
        }
    }

    @Override
    protected void handleCollision(GameObject by, GameState state) {
        super.handleCollision(by, state);
        this.target.setCD(100);
    }
}
