package tankgame.game;

import tankgame.util.Animation;
import tankgame.util.ResourceManager;

import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.awt.image.RescaleOp;

public class BreakableWall extends BreakableObject {
    protected BreakableWall(float x, float y, BufferedImage img) {
        super(x, y, img);
        this.health = 2;
    }

    @Override
    protected void handleCollision(GameObject hit, GameState state) {
        RescaleOp op = new RescaleOp(0.6f, -1, null);
        this.img = op.filter(this.img, null);
        if(this.isDestroyed()) {
            ResourceManager.getSound("wallcrumble").play(0.4f);
            state.add(new Animation(() -> new Point2D.Float(this.x + 16, this.y + 16),
                    ResourceManager.getAnim("wallcrumble")));
            if(Math.random() > 0.5) {
                String randomNum = String.valueOf((int) Math.floor(Math.random() * 4) + 3);
                state.add(GameObject.newInstance(randomNum, (int) this.x, (int) this.y));
            }
        }
    }
}