import java.awt.*;

public class Scoreboard extends Rectangle {

    private int player1HP = 100;
    private int player2HP = 100;

    private int player1Lives = 3;
    private int player2Lives = 3;

    private int gameWidth;
    private int gameHeight;
    private boolean gameOver = false;
    private String winner = "";

    public Scoreboard(int width, int height) {
        this.gameWidth = width;
        this.gameHeight = height;   
    }

    public void healPlayer(int player) {
        if (player == 1) {
            player1HP = Math.min(100, player1HP + 20); 
        } else {
            player2HP = Math.min(100, player2HP + 20); 
        }
    }

    public boolean damagePlayer(int player) {
        boolean lifeLost = false;

        if (player == 1) {
            player1HP -= 50;
            if (player1HP <= 0) {
                player1HP = 0;
                player1Lives--;
                lifeLost = true;
                if(player1Lives <= 0) {
                    gameOver = true;
                    winner = "Player 2 Wins the Game!";
                }
            }
        } else {
            player2HP -= 50;
            if (player2HP <= 0) {
                player2HP = 0;
                player2Lives--;
                lifeLost = true;
                if(player2Lives <= 0) {
                    gameOver = true;
                    winner = "Player 1 Wins the Game!";
                }
            }
        }
        return lifeLost;
    }

    public void resetHP() {
        player1HP = 100;
        player2HP = 100;
    }

    public boolean isGameOver() {
        return gameOver;
    }
    
    public void render(Graphics g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("Fira Code", Font.PLAIN, 20));

        g.drawString("P1 HP: " + player1HP, 50, 50);
        g.drawString("P2 HP: " + player2HP, gameWidth - 200, 50);
        
        g.setColor(Color.GREEN);
        g.drawString("Lives: " + player1Lives, 50, 80);
        g.drawString("Lives: " + player2Lives, gameWidth - 200, 80);

        if (gameOver) {
            g.setColor(Color.RED);
            g.drawString(winner, (gameWidth / 2) - 50 , (gameHeight / 2));
        }
    }

}
