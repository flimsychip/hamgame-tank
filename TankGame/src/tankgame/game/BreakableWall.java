package tankgame.game;

import java.awt.image.BufferedImage;

public class BreakableWall extends BreakableObject {
    protected BreakableWall(float x, float y, int health, BufferedImage img) {
        super(x, y, health, img);
    }
}