package game;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class Input implements KeyListener {

    public boolean up, down, left, right;
    public boolean place;
    public boolean placePressed;
    public boolean key1, key2, key3;

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {

            case KeyEvent.VK_W -> up = true;
            case KeyEvent.VK_S -> down = true;
            case KeyEvent.VK_A -> left = true;
            case KeyEvent.VK_D -> right = true;

            case KeyEvent.VK_E -> {
                if (!place) placePressed = true;
                place = true;
            }

            case KeyEvent.VK_1 -> key1 = true;
            case KeyEvent.VK_2 -> key2 = true;
            case KeyEvent.VK_3 -> key3 = true;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {

            case KeyEvent.VK_W -> up = false;
            case KeyEvent.VK_S -> down = false;
            case KeyEvent.VK_A -> left = false;
            case KeyEvent.VK_D -> right = false;

            case KeyEvent.VK_E -> place = false;

            case KeyEvent.VK_1 -> key1 = false;
            case KeyEvent.VK_2 -> key2 = false;
            case KeyEvent.VK_3 -> key3 = false;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {}
}
