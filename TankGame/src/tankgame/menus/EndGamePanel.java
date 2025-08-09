package tankgame.menus;

import tankgame.Launcher;
import tankgame.util.ResourceManager;

import javax.swing.*;
import java.awt.*;

public class EndGamePanel extends Panel {
    private JLabel winner = new JLabel();

    public EndGamePanel(Launcher lf) {
        super(lf);

        this.winner.setText("winner: none");
        this.winner.setForeground(Color.RED);
        this.winner.setFont(new Font("Verdana", Font.BOLD, 24));
        this.winner.setBounds(100, 300, 350, 50);
        this.start.setText("restart game");
        this.start.setBounds((this.getWidth() + 250) / 2, 350, 250, 50);

        this.add(this.winner);
        this.add(this.start);
        this.add(this.exit);
    }

    public void setWinner(String winner) {
        this.winner.setText("winner: " + winner);
        if(winner.equals("grey hammy")) {
            this.menuBackground = ResourceManager.getSprite("greywin");
        } else {
            this.menuBackground = ResourceManager.getSprite("brownwin");
        }
    }
}
