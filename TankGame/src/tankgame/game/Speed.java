package tankgame.game;

import java.awt.image.BufferedImage;

public class Speed extends Powerup {
    protected Speed(float x, float y, BufferedImage img) {
        super(x, y, img);
    }

    @Override
    protected void updateEffect() {
        this.time--;
        if(this.time <= 0) {
            this.target.setSpeed(2);
        }
    }

    @Override
    protected void handleCollision(GameObject by, GameState state) {
        super.handleCollision(by, state);
        this.target.setSpeed(4);
    }
}
