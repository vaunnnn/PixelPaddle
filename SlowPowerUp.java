import javax.swing.ImageIcon;

public class SlowPowerUp extends PowerUp {
    
    public SlowPowerUp(int width, int height, int size) {
        super(width, height, size);
        this.texture = new ImageIcon("images/ballslow.png").getImage();
    }

    @Override
    public void activate(GameBoard game, int playerID) {
        GameBall ball = game.getBall();
        ball.setXSpeed(ball.getXSpeed() / 2);
        ball.setYSpeed(ball.getYSpeed() / 2);
    }
}
