import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.Random;

public class SimpleRacingGame extends JPanel implements ActionListener, KeyListener {
    private Timer timer;
    private int playerX = 180;
    private int playerY = 400;
    private int playerWidth = 40;
    private int playerHeight = 70;
    private int roadWidth = 300;
    private int roadMarkingWidth = 10;
    private int roadMarkingHeight = 30;
    private int roadMarkingGap = 20;
    private int roadMarkingY = -50;

    private ArrayList<Rectangle> obstacles;
    private Random random;
    private int score = 0;
    private int speed = 5;
    private boolean gameRunning = true;

    private Color roadColor = new Color(100, 100, 100);
    private Color grassColor = new Color(0, 150, 0);
    private Color markingColor = Color.WHITE;
    private Color playerColor = Color.RED;
    private Color obstacleColor = Color.BLUE;

    public SimpleRacingGame() {
        setPreferredSize(new Dimension(400, 500));
        setBackground(grassColor);

        random = new Random();
        obstacles = new ArrayList<>();

        timer = new Timer(16, this); // ~60 FPS
        timer.start();

        addKeyListener(this);
        setFocusable(true);
        requestFocusInWindow();

        // Создаем первое препятствие
        spawnObstacle();
    }

    private void spawnObstacle() {
        int obstacleWidth = 40;
        int obstacleHeight = 40;
        int obstacleX = 50 + random.nextInt(roadWidth - obstacleWidth);
        int obstacleY = -obstacleHeight;

        obstacles.add(new Rectangle(obstacleX, obstacleY, obstacleWidth, obstacleHeight));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Рисуем дорогу
        g2d.setColor(roadColor);
        g2d.fillRect(50, 0, roadWidth, getHeight());

        // Рисуем разметку
        g2d.setColor(markingColor);
        int markingX = getWidth() / 2 - roadMarkingWidth / 2;
        for (int y = roadMarkingY; y < getHeight(); y += roadMarkingHeight + roadMarkingGap) {
            g2d.fillRect(markingX, y, roadMarkingWidth, roadMarkingHeight);
        }

        // Рисуем игрока
        g2d.setColor(playerColor);
        g2d.fillRect(playerX, playerY, playerWidth, playerHeight);

        // Рисуем колёса
        g2d.setColor(Color.BLACK);
        g2d.fillRect(playerX - 5, playerY + 10, 10, 20);
        g2d.fillRect(playerX + playerWidth - 5, playerY + 10, 10, 20);
        g2d.fillRect(playerX - 5, playerY + playerHeight - 30, 10, 20);
        g2d.fillRect(playerX + playerWidth - 5, playerY + playerHeight - 30, 10, 20);

        // Рисуем препятствия
        g2d.setColor(obstacleColor);
        for (Rectangle obstacle : obstacles) {
            g2d.fillRect(obstacle.x, obstacle.y, obstacle.width, obstacle.height);
        }

        // Рисуем счёт
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 20));
        g2d.drawString("Счёт: " + score, 10, 30);

        // Если игра окончена
        if (!gameRunning) {
            g2d.setColor(Color.RED);
            g2d.setFont(new Font("Arial", Font.BOLD, 36));
            g2d.drawString("ИГРА ОКОНЧЕНА!", 50, 200);
            g2d.setFont(new Font("Arial", Font.BOLD, 24));
            g2d.drawString("Финальный счёт: " + score, 100, 250);
            g2d.drawString("Нажми R для перезапуска", 70, 300);
        }
    }

    private void updateGame() {
        if (!gameRunning) return;

        // Двигаем разметку
        roadMarkingY += speed;
        if (roadMarkingY > 0) {
            roadMarkingY = -(roadMarkingHeight + roadMarkingGap);
        }

        // Двигаем препятствия
        for (int i = obstacles.size() - 1; i >= 0; i--) {
            Rectangle obstacle = obstacles.get(i);
            obstacle.y += speed;

            // Проверяем столкновение
            if (playerX < obstacle.x + obstacle.width &&
                    playerX + playerWidth > obstacle.x &&
                    playerY < obstacle.y + obstacle.height &&
                    playerY + playerHeight > obstacle.y) {
                gameRunning = false;
                timer.stop();
            }

            // Удаляем препятствия за экраном
            if (obstacle.y > getHeight()) {
                obstacles.remove(i);
                score += 10;

                // Увеличиваем скорость каждые 50 очков
                if (score % 50 == 0) {
                    speed++;
                }
            }
        }

        // Создаем новые препятствия
        if (obstacles.isEmpty() || obstacles.get(obstacles.size() - 1).y > 100) {
            spawnObstacle();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        updateGame();
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (gameRunning) {
            if (key == KeyEvent.VK_LEFT && playerX > 50) {
                playerX -= 10;
            }
            if (key == KeyEvent.VK_RIGHT && playerX < 50 + roadWidth - playerWidth) {
                playerX += 10;
            }
        } else {
            if (key == KeyEvent.VK_R) {
                restartGame();
            }
        }
    }

    private void restartGame() {
        playerX = 180;
        obstacles.clear();
        score = 0;
        speed = 5;
        gameRunning = true;
        timer.start();
        spawnObstacle();
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        JFrame frame = new JFrame("Примитивная Гоночная Игра");
        SimpleRacingGame game = new SimpleRacingGame();

        frame.add(game);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setVisible(true);
    }
}