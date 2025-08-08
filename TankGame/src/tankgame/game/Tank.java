package tankgame.game;

import tankgame.GameConstants;
import tankgame.util.Animation;
import tankgame.util.ResourceManager;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

public class Tank extends BreakableObject implements Movable {
    private static final float TANK_DIST_FROM_EDGE_X = 75;
    private static final float TANK_DIST_FROM_EDGE_Y = 90;
    
    public enum Direction {UP, DOWN, LEFT, RIGHT, SHOOT}
    private final EnumSet<Direction> keysPressed = EnumSet.noneOf(Direction.class);

    private float sx;
    private float sy;
    private float vx;
    private float vy;

    private float angle;
    private float R = 2;
    private float ROTATIONSPEED = 1.5f;

    private long lastShot = 0;
    private int cd = 300;

    private int ID;
    private int lives = 3;
    private List<Powerup> activePowerups = new ArrayList<>();

    protected Tank(int id, float x, float y, float angle, BufferedImage img) {
        super(x, y, img);
        this.ID = id;
        this.angle = angle;
        this.health = 2;
    }

    protected int getID() { return this.ID; }

    protected float getScreenX() { return this.sx; }

    protected float getScreenY() { return this.sy; }

    protected int getLives() { return this.lives; }

    protected void setLives(int lives) { this.lives = lives; }

    protected void setSpeed(float speed) { this.R = speed; }

    protected void setCD(int cd) { this.cd = cd; }

    protected List<Powerup> getActivePowerups() { return this.activePowerups; }

    protected void addPowerup(Powerup p) { this.activePowerups.add(p); }

    public void pressed(Direction dir) {
        keysPressed.add(dir);
    }

    public void released(Direction dir) {
        keysPressed.remove(dir);
    }

    @Override
    public void update(GameState state) {
        if(this.keysPressed.contains(Direction.UP)) {
            this.moveForwards();
        }
        if(this.keysPressed.contains(Direction.DOWN)) {
            this.moveBackwards();
        }
        if(this.keysPressed.contains(Direction.LEFT)) {
            this.rotateLeft();
        }
        if(this.keysPressed.contains(Direction.RIGHT)) {
            this.rotateRight();
        }
        if(this.keysPressed.contains(Direction.SHOOT) && System.currentTimeMillis() > this.lastShot + this.cd) {
            this.lastShot = System.currentTimeMillis();
            this.shoot(state);
        }

        this.hitbox.setLocation((int) this.x, (int) this.y);
        this.centerScreen();
    }

    private void shoot(GameState state) {
        Projectile p = new Projectile(this.ID, (int) this.x + 25, (int) this.y + 25, this.angle, ResourceManager.getSprite("projectile"));
        state.add(p);
        ResourceManager.getSound("shot").play(0.4f);
        state.add(new Animation(() -> new Point2D.Float(
                this.x + this.img.getWidth() / 2f + this.getBarrelX(),
                this.y + this.img.getHeight() / 2f + this.getBarrelY()
                ),
                ResourceManager.getAnim("shot"))
        );
    }

    private float getBarrelX() { return (float) (25 * Math.cos(Math.toRadians(this.angle))); }

    private float getBarrelY() { return (float) (25 * Math.sin(Math.toRadians(this.angle))); }

    private void rotateLeft() {
        this.angle -= this.ROTATIONSPEED;
    }

    private void rotateRight() {
        this.angle += this.ROTATIONSPEED;
    }

    private void moveBackwards() {
        this.vx = Math.round(this.R * Math.cos(Math.toRadians(this.angle)));
        this.vy = Math.round(this.R * Math.sin(Math.toRadians(this.angle)));
        this.x -= this.vx;
        this.y -= this.vy;
        checkBorder();
    }

    private void moveForwards() {
        this.vx = Math.round(this.R * Math.cos(Math.toRadians(this.angle)));
        this.vy = Math.round(this.R * Math.sin(Math.toRadians(this.angle)));
        this.x += this.vx;
        this.y += this.vy;
        checkBorder();
    }

    @Override
    protected void handleCollision(GameObject by, GameState state) {
        if(by instanceof Projectile p && p.getOwnerID() == this.ID) { return; }

        if(by instanceof Powerup p) {
            if(!p.hasBeenPickedUp()) { p.handleCollision(this, state); }
            return;
        }
        if(this.keysPressed.contains(Direction.UP)) {
            this.x -= this.vx;
            this.y -= this.vy;
        } else if(this.keysPressed.contains(Direction.DOWN)) {
            this.x += this.vx;
            this.y += this.vy;
        }
    }

    @Override
    protected void damage(int amount) {
        for(Powerup p : this.activePowerups) {
            if(p instanceof Shield) { return; }
        }
        this.health -= amount;
        if(this.health <= 0) {
            this.lives -= 1;
            this.health = 2;
            this.x = (float) Math.random() * 1800;
            this.y = (float) Math.random() * 1300;
            this.angle = 270;
        }
    }

    @Override
    protected boolean isDestroyed() {
        return this.lives <= 0;
    }

    protected void reset() {
        this.lives = 3;
        this.health = 2;
        this.lastShot = 0;
        this.activePowerups.clear();
        this.keysPressed.clear();
        // hardcoded instead of adding more fields, game won't ever have more than 2 players
        if(this.ID == 1) {
            this.x = 300;
            this.y = 300;
        } else {
            this.x = 1700;
            this.y = 1200;
        }
    }

    private float boundsCheck(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private void centerScreen() {
        this.sx = boundsCheck(this.x - GameConstants.GAME_SCREEN_WIDTH / 4f, 0, GameConstants.WORLD_WIDTH - GameConstants.GAME_SCREEN_WIDTH / 2f);
        this.sy = boundsCheck(this.y - GameConstants.GAME_SCREEN_HEIGHT / 2f, 0, GameConstants.WORLD_HEIGHT - GameConstants.GAME_SCREEN_HEIGHT);
    }

    private void checkBorder() {
        this.x = boundsCheck(this.x, 30, GameConstants.WORLD_WIDTH - TANK_DIST_FROM_EDGE_X);
        this.y = boundsCheck(this.y, 30, GameConstants.WORLD_HEIGHT - TANK_DIST_FROM_EDGE_Y);
    }

    @Override
    public void drawOnto(Graphics g) {
        AffineTransform rotation = AffineTransform.getTranslateInstance(x, y);
        rotation.rotate(Math.toRadians(angle), this.img.getWidth() / 2.0, this.img.getHeight() / 2.0);
        Graphics2D g2d = (Graphics2D) g;
        g2d.drawImage(this.img, rotation, null);
        for(int i = 0; i < this.lives; i++) {
            int posAdjust = (20 * i) - (10 * (this.lives - 3)) - 3;
            if(i == (this.lives - 1) && this.health == 1) {
                g.drawImage(ResourceManager.getSprite("halfheart"), (int) this.x + posAdjust, (int) this.y - 20, null);
            } else if(this.lives >= i + 1) {
                g.drawImage(ResourceManager.getSprite("fullheart"), (int) this.x + posAdjust, (int) this.y - 20, null);
            } else {
                g.drawImage(ResourceManager.getSprite("emptyheart"), (int) this.x + posAdjust, (int) this.y - 20, null);
            }
        }
    }
}
