package tankgame.game;

import java.awt.image.BufferedImage;

public class ExtraLife extends Powerup {
    protected ExtraLife(float x, float y, BufferedImage img) {
        super(x, y, img);
    }

    @Override
    protected void handleCollision(GameObject by, GameState state) {
        super.handleCollision(by, state);
        this.target.setLives(this.target.getLives() + 1);
    }
}
