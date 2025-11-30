import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import javax.swing.*;

public class GameBoard extends JPanel implements Runnable {

    //initialize the screen, ball, and paddle sizes
    private static final int WIDTH = 1000;
    private static final int HEIGHT = (int) (WIDTH * 0.5555);
    private static final Dimension SCREEN = new Dimension(WIDTH, HEIGHT);

    //object sizes
    private static final int BALL_SIZE = 15;
    private static final int PADDLE_W = 20;
    private static final int PADDLE_H = 100;


    //list to hold current active powerup objects on screen
    private java.util.List<PowerUp> powerUps; 
    private long lastPowerUpSpawnTime = 0; //timestamp of the last powerup spawn

    //spawn interval (10 seconds) in nanoseconds
    private final long POWERUP_SPAWN_INTERVAL = 10_000_000_000L; 
    private static final int POWERUP_SIZE = 30; 

    //for growth powerup
    private static final long PADDLE_GROW_DURATION = 10000; 
    private long leftPaddleGrowEnd = 0;
    private long rightPaddleGrowEnd = 0;
    private final int PADDLE_GROW_HEIGHT = 150;

    private double speedMultiplier = 1.0;
    private int currentRound = 1;

    private Thread gameLoop;
    private Image buffer;
    private Graphics graphics;
    private Random rand;
    private Racket leftPaddle, rightPaddle;
    private GameBall ball;
    private Scoreboard scoreboard;
    private Image backgroundImg;

    public GameBoard() {
        initObjects();
        setFocusable(true);
        addKeyListener(new KeyHandler());
        setPreferredSize(SCREEN);
        //load background image
        backgroundImg = new ImageIcon("images/tabletennis.png").getImage();
        //starts the loop
        gameLoop = new Thread(this);
        gameLoop.start();
    }

    private void initObjects() {
        rand = new Random();
        createPaddles();
        createBall();
        scoreboard = new Scoreboard(WIDTH, HEIGHT);
        powerUps = new java.util.ArrayList<>();
    }

    public Scoreboard getScoreboard() { return scoreboard; }
    public GameBall getBall() { return ball; }


    private void createBall() {
        int baseSpeed = (int)(2 * speedMultiplier);

        //creates a ball in the center with a random initial Y position
        ball = new GameBall(
                (WIDTH / 2) - (BALL_SIZE / 2),
                rand.nextInt(HEIGHT - BALL_SIZE),
                BALL_SIZE,
                BALL_SIZE);

        int dirX = (rand.nextBoolean() ? 1 : -1);
        int dirY = (rand.nextBoolean() ? 1 : -1);
        ball.setXSpeed(dirX * baseSpeed);
        ball.setXSpeed(dirY * baseSpeed);
    }

    private void createPaddles() {
        leftPaddle = new Racket(5, (HEIGHT / 2) - (PADDLE_H / 2), PADDLE_W, PADDLE_H, 1);
        rightPaddle = new Racket(WIDTH - PADDLE_W - 5, (HEIGHT / 2) - (PADDLE_H / 2), PADDLE_W, PADDLE_H, 2);
    }

    private PowerUp spawnRandomPowerUp() {
        int type = rand.nextInt(3);
        if (type == 0) return new HealthPowerUp(WIDTH, HEIGHT, POWERUP_SIZE);
        if (type == 1) return new GrowPowerUp(WIDTH, HEIGHT, POWERUP_SIZE);
        return new SlowPowerUp(WIDTH, HEIGHT, POWERUP_SIZE);
    }

    public void activatePaddleGrow(int playerID) {
        long growTime = System.nanoTime() + (PADDLE_GROW_DURATION * 1_000_000);
        if(playerID == 1) {
            leftPaddle.height = PADDLE_GROW_HEIGHT;
            leftPaddleGrowEnd = growTime;
        } else {
            rightPaddle.height = PADDLE_GROW_HEIGHT;
            rightPaddleGrowEnd = growTime;
        }
    }

    public void nextRound() {
        currentRound++;
        speedMultiplier += 0.5;
        scoreboard.resetHP();
        createBall();
        createPaddles();
        powerUps.clear();
    }

    //adds it to the screen
    @Override
    public void paint(Graphics g) {
        buffer = createImage(getWidth(), getHeight());
        graphics = buffer.getGraphics();
        draw(graphics); //draws all the elements to buffer
        g.drawImage(buffer, 0, 0, this); //draws the buffered image
    }


    //drawing the sprites and uis
    private void draw(Graphics g) {

        g.drawImage(backgroundImg, 0, 0, getWidth(), getHeight(), this);

        leftPaddle.render(g);
        rightPaddle.render(g);
        
        for (PowerUp pu : powerUps) {
            pu.render(g, this);
        }
        ball.render(g);
        scoreboard.render(g);
        
        g.setColor(Color.YELLOW);
        g.drawString("Round " + currentRound + " (Speed: " + speedMultiplier + "x)", WIDTH/2 - 50, 20);

        //forces all of the sprites to be rendered all at once
        Toolkit.getDefaultToolkit().sync();
    }


    //resets the paddles back to its normal state if duration is expired
    private void checkPowerUpTimers(long now) {
        // check if the current time ('now') is past the paddle's grow end time 
        // and if the paddle is currently the enlarged size, we reset it back

        if (now > leftPaddleGrowEnd && leftPaddle.height == PADDLE_GROW_HEIGHT) {
            leftPaddle.height = PADDLE_H; 
        }
        if (now > rightPaddleGrowEnd && rightPaddle.height == PADDLE_GROW_HEIGHT) {
            rightPaddle.height = PADDLE_H; 
        }
    }

    //moves the rectangles to the next iteration
    private void moveAll() {
        leftPaddle.move();
        rightPaddle.move();
        ball.updatePosition();
    }

    private void checkCollisions() {

        //checks every power ups in the list to see if the ball intersected with a powerup, if it did save and break
        PowerUp hitPowerUp = null;
        // iterate over all active power-ups to check for intersection with the ball
        for (PowerUp pu : powerUps) {
            if (ball.intersects(pu)) {
                hitPowerUp = pu;
                break;
            }
        }

        //if it hit a powerup
        if (hitPowerUp != null) {
            //when ball is moving to the right set playerID: 1, else 2
            int playerID = (ball.getXSpeed() > 0) ? 1 : 2;
            hitPowerUp.activate(this, playerID);
            powerUps.remove(hitPowerUp);
        }
        
        //if it hits an edge, we set the Y speed to the opposite, so if it hits 0, we set the Y speed to the opposite so we increase the Y
        if (ball.y <= 0 || ball.y >= HEIGHT - BALL_SIZE) {
            ball.setYSpeed(-ball.getYSpeed());
        }

        //if the ball intersects to a paddle, it reverses the X direction and increases the speed
        if (ball.intersects(leftPaddle)) {

            int minSpeed = (int)(2 * speedMultiplier);
            int newSpeed = Math.abs(ball.getXSpeed() + 1);

            ball.setXSpeed(Math.max(minSpeed, newSpeed));
            ball.setYSpeed(ball.getYSpeed() > 0 ? ball.getYSpeed() + 1 : ball.getYSpeed() - 1);
        }

        if (ball.intersects(rightPaddle)) {
            int minSpeed = (int)(2 * speedMultiplier);
            int newSpeed = Math.abs(ball.getXSpeed()) + 1;

            ball.setXSpeed(-(Math.max(minSpeed, newSpeed)));
            ball.setYSpeed(ball.getYSpeed() > 0 ? ball.getYSpeed() + 1 : ball.getYSpeed() - 1);
        }

        //to keep the paddles to not exceed the boundary
        leftPaddle.y = Math.max(0, Math.min(leftPaddle.y, HEIGHT - leftPaddle.height));
        rightPaddle.y = Math.max(0, Math.min(rightPaddle.y, HEIGHT - rightPaddle.height));

        //if ball goes past left, score on player 2 and damage player 1
        if (ball.x <= 0) {
            boolean lifeLost = scoreboard.damagePlayer(1);
            if (!scoreboard.isGameOver()) {
                if(lifeLost) nextRound();
                else {
                    createBall();
                    powerUps.clear();
                }
            }
        }  
        //if ball goes past right, score on player 1 and damage player 2
        else if (ball.x >= WIDTH - BALL_SIZE) {
            boolean lifeLost = scoreboard.damagePlayer(2);
            if (!scoreboard.isGameOver()) {
                if(lifeLost) nextRound();
                else {
                    createBall();
                    powerUps.clear();
                }
            }
        }
    }

    @Override
    public void run() {
        //target fps
        double fps = 60.0;
        //nanoseconds per game tick / update
        double nsPerTick = 1_000_000_000 / fps;
        double delta = 0; // accumulator for time to determine when to perform an update
        long lastTime = System.nanoTime();

        while (true) {
            long now = System.nanoTime();
            // calculate elapsed time since last loop and add to delta accumulator
            delta += (now - lastTime) / nsPerTick;
            lastTime = now;


            //to check if its time to spawn a new powerup
            if (now - lastPowerUpSpawnTime > POWERUP_SPAWN_INTERVAL) {
                powerUps.add(spawnRandomPowerUp());
                lastPowerUpSpawnTime = now;
            }

            //if enough time has passed, we perform a game update / tick
            if (delta >= 1) {
                //we only updated if the game isnt over
                if (!scoreboard.isGameOver()) {
                    moveAll();
                    checkCollisions();
                    checkPowerUpTimers(now);
                }
                repaint(); //re renders the new screen
                delta--; //decrement delta to consume tick
            }
        }

    }

    private class KeyHandler extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            leftPaddle.keyPressed(e);
            rightPaddle.keyPressed(e);
        }

        @Override
        public void keyReleased(KeyEvent e) {
            leftPaddle.keyReleased(e);
            rightPaddle.keyReleased(e);
        }
    }
}
