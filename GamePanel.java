import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class GamePanel extends JPanel implements ActionListener {

    static final int SCREEN_WIDTH = 600;
    static final int SCREEN_HEIGHT = 600;
    static final int UNIT_SIZE = 25;

    Timer timer;

    int foodX = 300;
    int foodY = 300;

    int score = 0;
    int bodyParts = 1;

    boolean running = true;

    int[] snakeX = new int[100];
    int[] snakeY = new int[100];

    char direction = 'R';

    GamePanel() {

        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        this.setBackground(Color.black);
        this.setFocusable(true);

        snakeX[0] = 100;
        snakeY[0] = 100;

        this.addKeyListener(new MyKeyAdapter());

        timer = new Timer(100, this);
        timer.start();
    }

    public void checkCollision() {

        for (int i = bodyParts; i > 0; i--) {

            if (snakeX[0] == snakeX[i] &&
                    snakeY[0] == snakeY[i]) {

                running = false;
            }
        }

        if (!running) {
            timer.stop();
        }
    }

    public void restartGame() {

        bodyParts = 1;
        score = 0;
        running = true;

        snakeX[0] = 100;
        snakeY[0] = 100;

        direction = 'R';

        foodX = (int) (Math.random() * 24) * 25;
        foodY = (int) (Math.random() * 24) * 25;

        timer.start();

        repaint();
    }

    public void gameOver(Graphics g) {

        g.setColor(Color.red);
        g.setFont(new Font("Arial", Font.BOLD, 50));

        FontMetrics metrics = getFontMetrics(g.getFont());

        g.drawString(
                "GAME OVER",
                (SCREEN_WIDTH - metrics.stringWidth("GAME OVER")) / 2,
                SCREEN_HEIGHT / 2);

        g.setColor(Color.white);
        g.setFont(new Font("Arial", Font.PLAIN, 25));

        FontMetrics metrics2 = getFontMetrics(g.getFont());

        g.drawString(
                "Press R to Play Again",
                (SCREEN_WIDTH - metrics2.stringWidth("Press R to Play Again")) / 2,
                SCREEN_HEIGHT / 2 + 50);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        // Move body
        for (int i = bodyParts; i > 0; i--) {
            snakeX[i] = snakeX[i - 1];
            snakeY[i] = snakeY[i - 1];
        }

        // Move head
        switch (direction) {

            case 'R':
                snakeX[0] += UNIT_SIZE;
                break;

            case 'L':
                snakeX[0] -= UNIT_SIZE;
                break;

            case 'U':
                snakeY[0] -= UNIT_SIZE;
                break;

            case 'D':
                snakeY[0] += UNIT_SIZE;
                break;
        }

        // Screen wrapping
        if (snakeX[0] >= SCREEN_WIDTH)
            snakeX[0] = 0;

        if (snakeX[0] < 0)
            snakeX[0] = SCREEN_WIDTH - UNIT_SIZE;

        if (snakeY[0] >= SCREEN_HEIGHT)
            snakeY[0] = 0;

        if (snakeY[0] < 0)
            snakeY[0] = SCREEN_HEIGHT - UNIT_SIZE;

        // Eat food
        if (snakeX[0] == foodX && snakeY[0] == foodY) {

            score++;
            bodyParts++;

            foodX = (int) (Math.random() * 24) * 25;
            foodY = (int) (Math.random() * 24) * 25;
        }

        checkCollision();

        repaint();
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (running) {

            // Score
            g.setColor(Color.white);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("Score: " + score, 20, 30);

            // Snake
            for (int i = 0; i < bodyParts; i++) {

                if (i == 0)
                    g.setColor(Color.green);
                else
                    g.setColor(new Color(0, 180, 0));

                g.fillRect(
                        snakeX[i],
                        snakeY[i],
                        UNIT_SIZE,
                        UNIT_SIZE);
            }

            // Food
            g.setColor(Color.red);
            g.fillOval(
                    foodX,
                    foodY,
                    UNIT_SIZE,
                    UNIT_SIZE);

        } else {

            gameOver(g);
        }
    }

    public class MyKeyAdapter extends KeyAdapter {

        @Override
        public void keyPressed(KeyEvent e) {

            if (!running && e.getKeyCode() == KeyEvent.VK_R) {
                restartGame();
                return;
            }

            switch (e.getKeyCode()) {

                case KeyEvent.VK_LEFT:
                    if (direction != 'R')
                        direction = 'L';
                    break;

                case KeyEvent.VK_RIGHT:
                    if (direction != 'L')
                        direction = 'R';
                    break;

                case KeyEvent.VK_UP:
                    if (direction != 'D')
                        direction = 'U';
                    break;

                case KeyEvent.VK_DOWN:
                    if (direction != 'U')
                        direction = 'D';
                    break;
            }
        }
    }
}