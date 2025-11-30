import java.awt.*;

public class GameBall extends Rectangle {

    private int xSpeed;
    private int ySpeed;

    public GameBall(int posX, int posY, int ballWidth, int ballHeight) {
        super(posX, posY, ballWidth, ballHeight);
    }

    public void setXSpeed(int newXSpeed) {
        this.xSpeed = newXSpeed;
    }

    public void setYSpeed(int newYSpeed) {
        this.ySpeed = newYSpeed;
    }

    public int getXSpeed() {
        return xSpeed;
    }

    public int getYSpeed() {
        return ySpeed;
    }

    public void updatePosition() {
        x += xSpeed;
        y += ySpeed;
    }

    public void render(Graphics graphics) {
        graphics.setColor(Color.WHITE);
        graphics.fillOval(x, y, width, height);
    }
}
