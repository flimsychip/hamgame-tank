package tankgame.game;

import tankgame.GameConstants;
import tankgame.Launcher;
import tankgame.util.MapLoader;
import tankgame.util.ResourceManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class GameWorld extends JPanel implements Runnable {

    private BufferedImage world;
    private Tank t1;
    private Tank t2;
    private List<GameObject> objs = new ArrayList<>();
    private final Launcher lf;

    /**
     *
     */
    public GameWorld(Launcher lf) {
        this.lf = lf;
    }

    @Override
    public void run() {
        try {
            while (true) {
                this.t1.update(); // update tank
                this.t2.update();
                this.repaint();   // redraw game
                /*
                 * Sleep for 1000/144 ms (~6.9ms). This is done to have our 
                 * loop run at a fixed rate per/sec. 
                */
                Thread.sleep(1000 / 144);
            }
        } catch (InterruptedException ignored) {
            System.out.println(ignored);
        }
    }

    /**
     * Reset game to its initial state.
     */
    public void resetGame() {
        this.objs.clear();
    }

    /**
     * Load all resources for Tank Wars Game. Set all Game Objects to their
     * initial state as well.
     */
    public void InitializeGame() {
        this.world = new BufferedImage(GameConstants.WORLD_WIDTH,
                GameConstants.WORLD_HEIGHT,
                BufferedImage.TYPE_INT_RGB);
        this.objs = MapLoader.loadObjs("map1");

        t1 = new Tank(300, 300, 0, 0, (short) 0, ResourceManager.getSprite("tank1"));
        t2 = new Tank(300, 400, 0, 0, (short) 0, ResourceManager.getSprite("tank2"));
        this.lf.getJf().addKeyListener(new TankControl(t1, KeyEvent.VK_W, KeyEvent.VK_S, KeyEvent.VK_A, KeyEvent.VK_D));
        this.lf.getJf().addKeyListener(new TankControl(t2, KeyEvent.VK_UP, KeyEvent.VK_DOWN, KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT));
        this.objs.add(t1);
        this.objs.add(t2);
    }

    @Override
    public void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHints(GameConstants.RENDER_HINTS);

        Graphics2D buffer = this.world.createGraphics();
        BufferedImage bg = ResourceManager.getSprite("bg");
        for(int y = 0; y < GameConstants.WORLD_HEIGHT; y += bg.getHeight()) {
            for(int x = 0; x < GameConstants.WORLD_WIDTH; x += bg.getWidth()) {
                buffer.drawImage(bg, x, y, null);
            }
        }
        for(GameObject obj : objs) {
            obj.drawOnto(buffer);
        }

        g2.drawImage(this.world, 0, 0, null);
    }
}
