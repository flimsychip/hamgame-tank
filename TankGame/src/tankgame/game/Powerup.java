package tankgame.game;

import tankgame.util.Animation;
import tankgame.util.ResourceManager;

import java.awt.*;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;

public abstract class Powerup extends GameObject {
    protected static int getDefaultTime(Powerup p) {
        if(p instanceof Speed) { return 300; }
        if(p instanceof Spray) { return 500; }
        if(p instanceof Shield) { return 750; }
        return 0;
    }

    protected int time;
    protected Tank target = null;
    protected boolean pickedUp = false;

    protected Powerup(float x, float y, BufferedImage img) {
        super(x, y, img);
    }

    protected int getTimeRemaining() {
        return this.time;
    }

    protected boolean hasBeenPickedUp() {
        return this.pickedUp;
    }

    protected void updateEffect() {
        this.time--;
    }

    @Override
    protected void handleCollision(GameObject by, GameState state) {
        if(by instanceof Tank t) {
            state.add(new Animation(() -> new Point2D.Float(t.getX() + 20, t.getY() + 16), ResourceManager.getAnim("powerup")));
            ResourceManager.getSound("powerup").play(0.2f);
            this.pickedUp = true;
            this.target = t;

            for(Powerup p : t.getActivePowerups()) {
                if(p.getClass() == this.getClass()) {
                    p.time += Powerup.getDefaultTime(this);
                    state.remove(this);
                    return;
                }
            }

            this.time = Powerup.getDefaultTime(this);
            t.addPowerup(this);
        }
    }

    @Override
    protected void drawOnto(Graphics g) {
        if(!this.pickedUp) {
            super.drawOnto(g);
        }
    }

    protected void drawUI(Graphics g, int x, int y) {
        g.setColor(Color.WHITE);
        if(this.target.getID() == 1) {
            g.drawImage(this.img, x, y, null);
            g.drawString(this.time / 144 + "s " + this.time % 144 + "ms", x + 40, y + 10);
        } else {
            g.drawString(this.time / 144 + "s " + this.time % 144 + "ms", x - 60, y + 10);
            g.drawImage(this.img, x, y, null);
        }
    }
}
