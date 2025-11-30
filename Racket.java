import java.awt.*;
import java.awt.event.*;

public class Racket extends Rectangle {

    int id;
    int ySpeed;
    int speed = 10;

    public Racket(int x, int y, int width, int height, int id) {
        super(x, y, width, height);
        this.id = id;
    }

    public void keyPressed(KeyEvent e) {
        switch (id) {
            case 1:
                if (e.getKeyCode() == KeyEvent.VK_W) setYDirection(-speed);
                if (e.getKeyCode() == KeyEvent.VK_S) setYDirection(speed);
                break;
            case 2:
                if (e.getKeyCode() == KeyEvent.VK_UP) setYDirection(-speed);
                if (e.getKeyCode() == KeyEvent.VK_DOWN) setYDirection(speed);
                break;
        }
    }

    public void keyReleased(KeyEvent e) {
        switch (id) {
            case 1:
                if (e.getKeyCode() == KeyEvent.VK_W || e.getKeyCode() == KeyEvent.VK_S) setYDirection(0);
                break;
            case 2:
                if (e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_DOWN) setYDirection(0);
                break;
        }
    }

    public void setYDirection(int yDirection) {
        ySpeed = yDirection;
    }

    public void move() {
        y += ySpeed;
    }

    public void render(Graphics g) {
        g.setColor(id == 1 ? Color.BLACK : Color.RED);
        g.fillRoundRect(x, y, width, height, 15, 15);
    }
}
