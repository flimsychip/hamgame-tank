package tankgame.game;

import tankgame.GameConstants;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.EnumSet;

public class Tank extends GameObject {
    private static final float TANK_DIST_FROM_EDGE_X = 85;
    private static final float TANK_DIST_FROM_EDGE_Y = 75;
    
    public enum Direction {UP, DOWN, LEFT, RIGHT, SHOOT}
    private final EnumSet<Direction> keysPressed = EnumSet.noneOf(Direction.class);

    private float sx;
    private float sy;
    private float vx;
    private float vy;

    private float angle;
    private float R = 3;
    private float ROTATIONSPEED = 2.0f;

    Tank(float x, float y, float vx, float vy, float angle, BufferedImage img) {
        super(x, y, img);
        this.vx = vx;
        this.vy = vy;
        this.angle = angle;
    }

    public float getX() { return this.x; }

    public float getY() { return this.y; }

    void setX(float x){ this.x = x; }

    void setY(float y) { this.y = y;}

    public float getScreenX() { return this.sx; }

    public float getScreenY() { return this.sy; }

    public void pressed(Direction dir) {
        keysPressed.add(dir);
    }

    public void released(Direction dir) {
        keysPressed.remove(dir);
    }

    void update() {
        if (this.keysPressed.contains(Direction.UP)) {
            this.moveForwards();
        }
        if (this.keysPressed.contains(Direction.DOWN)) {
            this.moveBackwards();
        }
        if (this.keysPressed.contains(Direction.LEFT)) {
            this.rotateLeft();
        }
        if (this.keysPressed.contains(Direction.RIGHT)) {
            this.rotateRight();
        }
        centerScreen();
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

    public void drawOnto(Graphics g) {
        AffineTransform rotation = AffineTransform.getTranslateInstance(x, y);
        rotation.rotate(Math.toRadians(angle), this.img.getWidth() / 2.0, this.img.getHeight() / 2.0);
        Graphics2D g2d = (Graphics2D) g;
        g2d.drawImage(this.img, rotation, null);
    }
}
