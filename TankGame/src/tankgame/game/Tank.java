package tankgame.game;

import tankgame.GameConstants;
import tankgame.util.ResourceManager;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.EnumSet;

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
    private float R = 3;
    private float ROTATIONSPEED = 2.0f;

    private long lastShot = 0;
    private int cd = 300;
    private int ID;

    protected Tank(int id, float x, float y, float angle, int health, BufferedImage img) {
        super(x, y, health, img);
        this.ID = id;
        this.angle = angle;
    }

    public float getScreenX() { return this.sx; }

    public float getScreenY() { return this.sy; }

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

        this.hitbox.setLocation((int) this.x, (int) this.y);
        centerScreen();

        if(this.keysPressed.contains(Direction.SHOOT) && System.currentTimeMillis() > this.lastShot + this.cd) {
            this.lastShot = System.currentTimeMillis();
            Projectile p = new Projectile(this.ID, (int) this.x + 25, (int) this.y + 25, this.angle, ResourceManager.getSprite("projectile"));
            state.add(p);
        }
    }

    private void rotateLeft() {
        this.angle -= this.ROTATIONSPEED;
    }

    private void rotateRight() {
        this.angle += this.ROTATIONSPEED;
    }

    private void moveBackwards() {
        vx = Math.round(R * Math.cos(Math.toRadians(angle)));
        vy = Math.round(R * Math.sin(Math.toRadians(angle)));
        x -= vx;
        y -= vy;
        checkBorder();
    }

    private void moveForwards() {
        vx = Math.round(R * Math.cos(Math.toRadians(angle)));
        vy = Math.round(R * Math.sin(Math.toRadians(angle)));
        x += vx;
        y += vy;
        checkBorder();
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

    // this is to help fix my jitter bug

//    private void centerScreen() {
//        this.sx = this.x - GameConstants.GAME_SCREEN_WIDTH / 4f;
//        this.sy = this.y - GameConstants.GAME_SCREEN_HEIGHT / 2f;
//        if(this.sx < 0) {
//            this.sx = 0;
//        }
//        if(this.sx > GameConstants.WORLD_WIDTH - GameConstants.GAME_SCREEN_WIDTH / 2f) {
//            this.sx = GameConstants.WORLD_WIDTH - GameConstants.GAME_SCREEN_WIDTH / 2f;
//        }
//        if(this.sy < 0) {
//            this.sy = 0;
//        }
//        if(this.sy > GameConstants.WORLD_HEIGHT - GameConstants.GAME_SCREEN_HEIGHT) {
//            this.sy = GameConstants.WORLD_HEIGHT - GameConstants.GAME_SCREEN_HEIGHT;
//        }
//    }
//
//    private void checkBorder() {
//        if (x < 30) {
//            x = 30;
//        }
//        if (x >= GameConstants.WORLD_WIDTH - TANK_DIST_FROM_EDGE_X) {
//            x = GameConstants.WORLD_WIDTH - TANK_DIST_FROM_EDGE_X;
//        }
//        if (y < 30) {
//            y = 30;
//        }
//        if (y >= GameConstants.WORLD_HEIGHT - TANK_DIST_FROM_EDGE_Y) {
//            y = GameConstants.WORLD_HEIGHT - TANK_DIST_FROM_EDGE_Y;
//        }
//    }

    @Override
    public void drawOnto(Graphics g) {
        AffineTransform rotation = AffineTransform.getTranslateInstance(x, y);
        rotation.rotate(Math.toRadians(angle), this.img.getWidth() / 2.0, this.img.getHeight() / 2.0);
        Graphics2D g2d = (Graphics2D) g;
        g2d.drawImage(this.img, rotation, null);
    }
}
