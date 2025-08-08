package tankgame.menus;

import tankgame.Launcher;

import javax.swing.*;
import java.awt.*;

public class StartMenuPanel extends Panel {
    public StartMenuPanel(Launcher lf) {
        super(lf);

        this.start.setText("start game");
        JButton helpButton = new JButton("help");
        helpButton.setFont(new Font("Courier New", Font.BOLD, 24));
        helpButton.setBounds((this.getWidth() + 250) / 2, 350, 250, 50);
        helpButton.addActionListener((actionEvent -> lf.setFrame("help")));

        this.add(this.start);
        this.add(helpButton);
        this.add(this.exit);
    }
}
