package tankgame.game;

import tankgame.GameConstants;
import tankgame.Launcher;
import tankgame.util.MapLoader;
import tankgame.util.ResourceManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

public class GameWorld extends JPanel implements Runnable {

    private final Launcher lf;
    private BufferedImage world;
    private GameState gameState = new GameState();
    private Tank t1 = gameState.getT1();
    private Tank t2 = gameState.getT2();
    private boolean running;
    private boolean musicOn = false;
    private JButton musicButton;

    public GameWorld(Launcher lf) {
        this.lf = lf;
        this.setLayout(null);

        JButton endGameButton = new JButton("end game");
        endGameButton.setBounds(GameConstants.GAME_SCREEN_WIDTH - 120, 10, 100, 30);
        endGameButton.setFocusable(false);
        endGameButton.addActionListener(e -> {
            this.lf.setWinner("none");
            this.running = false;
        });
        this.add(endGameButton);

        this.musicButton = new JButton(new ImageIcon(ResourceManager.getSprite("musicoff")));
        this.musicButton.setBounds(GameConstants.GAME_SCREEN_WIDTH - 170, 5, 40, 40);
        this.musicButton.setFocusable(false);
        this.musicButton.setContentAreaFilled(false);
        this.musicButton.setBorderPainted(false);
        this.musicButton.addActionListener(e -> toggleMusic());
        this.add(this.musicButton);
    }

    private void toggleMusic() {
        if(this.musicOn) {
            ResourceManager.getSound("bg").stop();
            this.musicButton.setIcon(new ImageIcon(ResourceManager.getSprite("musicoff")));
        } else {
            ResourceManager.getSound("bg").loopCont();
            this.musicButton.setIcon(new ImageIcon(ResourceManager.getSprite("musicon")));
        }
        this.musicOn = !this.musicOn;
    }

    /**
     * Load all resources for Tank Wars Game. Set all Game Objects to their
     * initial state as well.
     */
    public void initializeGame() {
        this.world = new BufferedImage(GameConstants.WORLD_WIDTH,
                GameConstants.WORLD_HEIGHT,
                BufferedImage.TYPE_INT_RGB);
        int random = (int) Math.floor((Math.random() * 3) + 1);
        this.gameState.setObjList(MapLoader.loadObjs("map" + random));

        this.lf.getJf().addKeyListener(new TankControl(this.t1, KeyEvent.VK_W, KeyEvent.VK_S, KeyEvent.VK_A, KeyEvent.VK_D, KeyEvent.VK_SPACE));
        this.lf.getJf().addKeyListener(new TankControl(this.t2, KeyEvent.VK_UP, KeyEvent.VK_DOWN, KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT, KeyEvent.VK_CONTROL));
        this.gameState.add(this.t1);
        this.gameState.add(this.t2);
    }

    /**
     * Reset game to its initial state.
     */
    public void resetGame() {
        this.gameState.clear();
        ResourceManager.getSound("bg").stop();
        this.musicOn = false;
        this.musicButton.setIcon(new ImageIcon(ResourceManager.getSprite("musicoff")));
    }

    @Override
    public void run() {
        this.running = true;
        try {
            while(this.running && this.gameState.updateState()) {
                this.repaint();   // redraw game
                /*
                 * Sleep for 1000/144 ms (~6.9ms). This is done to have our
                 * loop run at a fixed rate per/sec.
                */
                Thread.sleep(1000 / 144);
            }
        } catch(InterruptedException ignored) {
            System.out.println(ignored);
        }
        // this is hardcoded because im too lazy to change the tank/projectile IDs to strings
        if(this.t1.isDestroyed()) { this.lf.setWinner("brown hammy"); }
        if(this.t2.isDestroyed()) { this.lf.setWinner("grey hammy"); }
        this.resetGame();
        this.lf.setFrame("end");
    }

    private void paintBg(Graphics g) {
        BufferedImage bg = ResourceManager.getSprite("bg");
        for(int x = 0; x < GameConstants.WORLD_WIDTH; x += bg.getWidth()) {
            for(int y = 0; y < GameConstants.WORLD_HEIGHT; y += bg.getHeight()) {
                g.drawImage(bg, x, y, null);
            }
        }
    }

    private void buildMinimap(Graphics2D g) {
        double scale = 0.15;
        double scaledW = GameConstants.WORLD_WIDTH * scale;
        double scaledH = GameConstants.WORLD_HEIGHT * scale;
        double sx = GameConstants.GAME_SCREEN_WIDTH / 2f - scaledW / 2f;
        double sy = GameConstants.GAME_SCREEN_HEIGHT - scaledH - 35;

        // tank under map check
        int t1x = (int) (t1.getX() - t1.getScreenX());
        int t1y = (int) (t1.getY() - t1.getScreenY());
        int t2x = (int) (t2.getX() - t2.getScreenX() + GameConstants.GAME_SCREEN_WIDTH / 2f);
        int t2y = (int) (t2.getY() - t2.getScreenY());
        Rectangle minimapBounds = new Rectangle((int) sx, (int) sy, (int)(scaledW), (int)(scaledH));
        if(minimapBounds.contains(t1x, t1y) || minimapBounds.contains(t2x, t2y)) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6f));
        } else {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
        }

        AffineTransform mmTransform = AffineTransform.getTranslateInstance(sx, sy);
        mmTransform.scale(scale, scale);
        BufferedImage minimap = this.world.getSubimage(0, 0, GameConstants.WORLD_WIDTH, GameConstants.WORLD_HEIGHT);

        g.drawImage(minimap, mmTransform, null);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2));
        g.drawRect((int) sx, (int) sy, (int) (scaledW), (int) (scaledH));
    }

    private void buildSplitScreen(Graphics g) {
        BufferedImage left = this.world.getSubimage(
                (int) this.t1.getScreenX(),
                (int) this.t1.getScreenY(),
                GameConstants.GAME_SCREEN_WIDTH / 2,
                GameConstants.GAME_SCREEN_HEIGHT);
        g.drawImage(left, 0, 0, null);

        g.setColor(Color.WHITE);
        g.fillRect(GameConstants.GAME_SCREEN_WIDTH / 2 - 2, 0, 4, GameConstants.GAME_SCREEN_HEIGHT);

        BufferedImage right = this.world.getSubimage(
                (int) this.t2.getScreenX(),
                (int) this.t2.getScreenY(),
                GameConstants.GAME_SCREEN_WIDTH / 2,
                GameConstants.GAME_SCREEN_HEIGHT);
        g.drawImage(right, GameConstants.GAME_SCREEN_WIDTH / 2, 0, null);
    }

    @Override
    public void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHints(GameConstants.RENDER_HINTS);

        Graphics2D buffer = this.world.createGraphics();
        paintBg(buffer);
        this.gameState.drawState(buffer);

        buildSplitScreen(g2);
        buildMinimap(g2);
        this.gameState.drawPowerups(g2);
    }
}
