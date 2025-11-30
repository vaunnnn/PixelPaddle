import javax.swing.ImageIcon;

public class HealthPowerUp extends PowerUp {
    
    public HealthPowerUp(int width, int height, int size) {
        super(width, height, size);
        this.texture = new ImageIcon("images/healthpack.png").getImage();
    }

    @Override
    public void activate(GameBoard game, int playerID) {
        game.getScoreboard().healPlayer(playerID);
    }
}
