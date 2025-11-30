import java.awt.*;
import java.util.Random;
import java.awt.image.ImageObserver;

public abstract class PowerUp extends Rectangle {

    protected Image texture;
    protected static final Random rng = new Random();
    
    public PowerUp(int gameWidth, int gameHeight, int size) {
        super(0, 0, size, size);
        int spawnX = rng.nextInt(gameWidth / 2) + (gameWidth / 4);
        int spawnY = rng.nextInt(gameHeight - size);
        this.setLocation(spawnX, spawnY);

    }

    public void render(Graphics g, ImageObserver observer) {
        if(texture != null) {
            g.drawImage(texture, x, y, observer);
        } else {
            g.setColor(Color.PINK);
            g.fillRect(x, y, width, height);
        }
    }

    public abstract void activate(GameBoard game, int playerID);
}

