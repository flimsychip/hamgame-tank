package tankgame.game;

import java.awt.image.BufferedImage;

public class BreakableWall extends BreakableObject {
    protected BreakableWall(float x, float y, BufferedImage img) {
        super(x, y, img);
        this.health = 2;
    }

    @Override
    protected void handleCollision(GameObject hit, GameState state) {}
}