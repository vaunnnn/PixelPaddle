import javax.swing.ImageIcon;

public class GrowPowerUp extends PowerUp {
    
    public GrowPowerUp(int width, int height, int size) {
        super(width, height, size);
        this.texture = new ImageIcon("images/paddlegrow.png").getImage();
    }

    @Override
    public void activate(GameBoard game, int playerID) {
        game.activatePaddleGrow(playerID);
    }
}

