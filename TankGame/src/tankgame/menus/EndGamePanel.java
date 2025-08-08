package tankgame.menus;

import tankgame.Launcher;

import javax.swing.*;
import java.awt.*;

public class EndGamePanel extends Panel {
    private JLabel winner = new JLabel();

    public EndGamePanel(Launcher lf) {
        super(lf);

        this.winner.setText("winner: none");
        this.winner.setForeground(Color.WHITE);
        this.winner.setFont(new Font("Courier New", Font.BOLD, 24));
        this.winner.setBounds((this.getWidth() + 300) / 2, 250, 300, 50);
        this.start.setText("restart game");

        this.add(this.winner);
        this.add(this.start);
        this.add(this.exit);
    }

    public void setWinner(String winner) {
        this.winner.setText("winner: " + winner);
    }
}
