import javax.swing.JFrame;

public class Main {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Pixel Paddle");
        GameBoard game = new GameBoard();

        frame.add(game);
        frame.setResizable(false);
        frame.setBackground(java.awt.Color.BLACK);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setVisible(true);
        frame.setLocationRelativeTo(null);
    }
}
