package tankgame.game;

import tankgame.GameConstants;
import tankgame.Launcher;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;

public class GameWorld extends JPanel implements Runnable {

    private BufferedImage world;
    private BufferedImage bg;
    private Tank t1;
    private Tank t2;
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

    }

    /**
     * Load all resources for Tank Wars Game. Set all Game Objects to their
     * initial state as well.
     */
    public void InitializeGame() {
        this.world = new BufferedImage(GameConstants.GAME_SCREEN_WIDTH,
                GameConstants.GAME_SCREEN_HEIGHT,
                BufferedImage.TYPE_INT_RGB);

        BufferedImage t1img = null;
        BufferedImage t2img = null;
        try {
            /*
             * note class loaders read files from the out folder (build folder in Netbeans) and not the
             * current working directory. When running a jar, class loaders will read from within the jar.
             */
            t1img = ImageIO.read(
                    Objects.requireNonNull(GameWorld.class.getClassLoader().getResource("tank/tank1.png"),
                    "Could not find tank/tank1.png")
            );
            t2img = ImageIO.read(
                    Objects.requireNonNull(GameWorld.class.getClassLoader().getResource("tank/tank2.png"),
                            "Could not find tank/tank2.png")
            );
            this.bg = ImageIO.read(
                    Objects.requireNonNull(GameWorld.class.getClassLoader().getResource("floor/bg.bmp"),
                            "Could not find floor/bg.bmp")
            );
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
            ex.printStackTrace();
        }

        t1 = new Tank(300, 300, 0, 0, (short) 0, t1img);
        this.lf.getJf().addKeyListener(
            new TankControl(t1, KeyEvent.VK_W, KeyEvent.VK_S, KeyEvent.VK_A, KeyEvent.VK_D)
        );
        t2 = new Tank(400, 400, 0, 0, (short) 0, t2img);
        this.lf.getJf().addKeyListener(
            new TankControl(t2, KeyEvent.VK_UP, KeyEvent.VK_DOWN, KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT)
        );
    }

    @Override
    public void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHints(GameConstants.RENDER_HINTS);

        Graphics2D buffer = world.createGraphics();
        for (int y = 0; y < GameConstants.GAME_SCREEN_HEIGHT; y += this.bg.getHeight()) {
            for (int x = 0; x < GameConstants.GAME_SCREEN_WIDTH; x += this.bg.getWidth()) {
                buffer.drawImage(this.bg, x, y, null);
            }
        }
        this.t1.drawImage(buffer);
        this.t2.drawImage(buffer);

        g2.drawImage(world, 0, 0, null);
    }
}
