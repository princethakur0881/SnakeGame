import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class GamePanel extends JPanel implements ActionListener {

    private final int BOX_SIZE = 30;
    private final int WIDTH = 35 * BOX_SIZE;
    private final int HEIGHT = 35 * BOX_SIZE;

    private final LinkedList<Point> snake = new LinkedList<>();
    private Point food;
    private char direction = 'R'; // U, D, L, R
    private boolean running = false;
    private Timer timer;
    private int score = 0;

    private JButton restartButton;

    public GamePanel() {
        this.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        this.setBackground(Color.white);
        this.setFocusable(true);
        this.setLayout(null);  // Needed for absolute positioning of restart button
        this.addKeyListener(new MyKeyAdapter());
        setupRestartButton();
        startGame();
    }

    private void setupRestartButton() {
        restartButton = new JButton("Restart");
        restartButton.setBounds(WIDTH / 2 - 60, HEIGHT / 2 + 60, 120, 40);
        restartButton.setFocusable(false);
        restartButton.setVisible(false);
        restartButton.addActionListener(e -> startGame());
        this.add(restartButton);
    }

    public void startGame() {
        snake.clear();
        snake.add(new Point(5, 5));
        direction = 'R';
        spawnFood();
        running = true;
        score = 0;
        restartButton.setVisible(false);
        if (timer != null) {
            timer.stop();
        }
        timer = new Timer(150, this);
        timer.start();
        requestFocusInWindow(); // So key events work after restart
    }

    public void spawnFood() {
        Random rand = new Random();
        food = new Point(rand.nextInt(WIDTH / BOX_SIZE), rand.nextInt(HEIGHT / BOX_SIZE));
        while (snake.contains(food)) {
            food = new Point(rand.nextInt(WIDTH / BOX_SIZE), rand.nextInt(HEIGHT / BOX_SIZE));
        }
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        if (running) {
            // Draw food
            g.setColor(Color.red);
            g.fillOval(food.x * BOX_SIZE, food.y * BOX_SIZE, BOX_SIZE, BOX_SIZE);

            // Draw snake
            for (int i = 0; i < snake.size(); i++) {
                if (i == 0) {
                    g.setColor(Color.black);
                } else {
                    g.setColor(Color.black);
                }
                Point p = snake.get(i);
                g.fillRect(p.x * BOX_SIZE, p.y * BOX_SIZE, BOX_SIZE, BOX_SIZE);
            }

            // Draw score
            g.setColor(Color.green);
            g.drawString("Score: " + score, 10, 20);
        } else {
            gameOver(g);
        }
    }

    public void move() {
        Point head = new Point(snake.getFirst());
        switch (direction) {
            case 'U': head.y--; break;
            case 'D': head.y++; break;
            case 'L': head.x--; break;
            case 'R': head.x++; break;
        }

        // Check collisions
        if (head.x < 0 || head.x >= WIDTH / BOX_SIZE || head.y < 0 || head.y >= HEIGHT / BOX_SIZE || snake.contains(head)) {
            running = false;
            timer.stop();
            restartButton.setVisible(true);
            return;
        }

        // Move snake
        snake.addFirst(head);

        if (head.equals(food)) {
            score++;
            spawnFood();
        } else {
            snake.removeLast();
        }
    }

    public void gameOver(Graphics g) {
        g.setColor(Color.red);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        g.drawString("Game Over", WIDTH / 3, HEIGHT / 2);
        g.setFont(new Font("Arial", Font.PLAIN, 20));
        g.drawString("Final Score: " + score, WIDTH / 3 + 30, HEIGHT / 2 + 40);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            move();
        }
        repaint();
    }

    private class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT:
                    if (direction != 'R') direction = 'L';
                    break;
                case KeyEvent.VK_RIGHT:
                    if (direction != 'L') direction = 'R';
                    break;
                case KeyEvent.VK_UP:
                    if (direction != 'D') direction = 'U';
                    break;
                case KeyEvent.VK_DOWN:
                    if (direction != 'U') direction = 'D';
                    break;
            }
        }
    }
}
