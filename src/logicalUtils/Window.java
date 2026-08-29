package logicalUtils;

import javax.swing.*;
import java.awt.*;

import game.Game;
import game.TileMap;

public class Window {

    public Window( String title, Game game) {
        int width = TileMap.TILE_SIZE*30;
        int height = TileMap.TILE_SIZE*20;
        JFrame frame = new JFrame(title);

        frame.setPreferredSize(new Dimension(width, height));
        frame.setMaximumSize(new Dimension(width, height));
        frame.setMinimumSize(new Dimension(width, height));

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.add(game);
        frame.setVisible(true);

        game.start();
    }
}
