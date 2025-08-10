package tankgame.menus;

import tankgame.Launcher;

import javax.swing.*;
import java.awt.*;

public class HelpPanel extends Panel {
    public HelpPanel(Launcher lf) {
        super(lf);

        JLabel p1 = new JLabel("<html>player 1 controls: WASD + [SPACE]<br/>player 2 controls: ARROWS + [CTRL]<html>");
        JLabel p2 = new JLabel("<html>** [powerups] **<br/>hamster wheel: 2x speed<br/>hamster ball: shield<br/>big sunflower seed: rapid fire<br/>water bottle: +1 life<html>");
        p1.setForeground(Color.BLACK);
        p2.setForeground(Color.BLACK);
        p1.setFont(new Font("Verdana", Font.BOLD, 16));
        p2.setFont(new Font("Verdana", Font.BOLD, 14));
        p1.setBounds(90, 225, 450, 50);
        p2.setBounds(130, 285, 450, 100);

        JButton backButton = new JButton("back");
        backButton.setFont(new Font("Verdana", Font.BOLD, 24));
        backButton.setBounds((this.getWidth() + 250) / 2, 400, 250, 50);
        backButton.addActionListener((actionEvent -> lf.setFrame("start")));

        this.add(p1);
        this.add(p2);
        this.add(backButton);
    }
}
