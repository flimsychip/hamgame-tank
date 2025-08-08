package tankgame.menus;

import tankgame.Launcher;

import javax.swing.*;
import java.awt.*;

public class HelpPanel extends Panel {
    public HelpPanel(Launcher lf) {
        super(lf);

        JLabel p1 = new JLabel("player 1 controls: WASD + [SPACE]");
        JLabel p2 = new JLabel("player 2 controls: ARROWS + [CTRL]");
        p1.setForeground(Color.WHITE);
        p2.setForeground(Color.WHITE);
        p1.setFont(new Font("Courier New", Font.BOLD, 16));
        p2.setFont(new Font("Courier New", Font.BOLD, 16));
        p1.setBounds(95, 300, 450, 50);
        p2.setBounds(95, 325, 450, 50);

        JButton backButton = new JButton("back");
        backButton.setFont(new Font("Courier New", Font.BOLD, 24));
        backButton.setBounds((this.getWidth() + 250) / 2, 400, 250, 50);
        backButton.addActionListener((actionEvent -> lf.setFrame("start")));

        this.add(p1);
        this.add(p2);
        this.add(backButton);
    }
}
