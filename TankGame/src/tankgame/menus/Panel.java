package tankgame.menus;

import tankgame.Launcher;
import tankgame.util.ResourceManager;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public abstract class Panel extends JPanel {
    private final Launcher lf;
    private BufferedImage menuBackground;
    protected JButton start = new JButton();
    protected JButton exit = new JButton();

    public Panel(Launcher lf) {
        this.lf = lf;
        this.menuBackground = ResourceManager.getSprite("menu");
        this.setBackground(Color.BLACK);
        this.setLayout(null);

        this.start.setFont(new Font("Courier New", Font.BOLD, 24));
        this.start.setBounds((this.getWidth() + 250) / 2, 300, 250, 50);
        this.start.addActionListener((actionEvent -> this.lf.setFrame("game")));

        this.exit.setText("exit");
        this.exit.setFont(new Font("Courier New", Font.BOLD, 24));
        this.exit.setBounds((this.getWidth() + 250) / 2, 400, 250, 50);
        this.exit.addActionListener((actionEvent -> this.lf.closeGame()));
    }

    @Override
    public void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.drawImage(this.menuBackground, 0, 0, null);
    }
}
