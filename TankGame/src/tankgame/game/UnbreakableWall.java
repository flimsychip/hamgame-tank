package tankgame.game;

import java.awt.image.BufferedImage;

public class UnbreakableWall extends GameObject {
    protected UnbreakableWall(int x, int y, BufferedImage img) {
        super(x, y, img);
    }

    @Override
    protected void handleCollision(GameObject hit, GameState state) {}
}
