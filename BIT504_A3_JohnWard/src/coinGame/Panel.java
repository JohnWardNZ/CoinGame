package coinGame;

import javax.swing.JPanel;
import javax.swing.Timer;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class Panel extends JPanel implements ActionListener, KeyListener {

    private static final long serialVersionUID = 1L;

    // Screen constants
    private static final int SCREEN_WIDTH = 800;
    private static final int SCREEN_HEIGHT = 600;

    // Game tuning constants
    private static final int TIMER_DELAY_MS = 16; // ~60 FPS
    private static final int NUM_ENEMIES = 10;
    private static final int NUM_COINS = 10;

    private static final int PLAYER_START_HEALTH = 3;

    private static final int SAFE_SPAWN_DISTANCE_FROM_PLAYER = 120;
    private static final int SAFE_SPAWN_DISTANCE_FROM_EDGE = 30;

    private static final int INVULNERABLE_TIME_MS = 3000;

    // State machine
    public enum GameState {
        INITIALISING,
        PLAYING,
        GAME_WON,
        GAME_OVER
    }

    private GameState gameState = GameState.INITIALISING;

    // Game objects
    private Player player;
    private ArrayList<Enemy> enemies;
    private ArrayList<Coin> coins;

    // UI / score
    private int score = 0;
    private int health = PLAYER_START_HEALTH;

    // Input flags (allows diagonal movement)
    private boolean leftPressed, rightPressed, upPressed, downPressed;

    // Damage cooldown
    private long lastDamageTimeMs = -999999;

    // Timer loop
    private Timer timer;

    // Random
    private Random rand = new Random();

    public Panel() {
        setBackground(new Color(20, 20, 25));
        setFocusable(true);
        addKeyListener(this);

        timer = new Timer(TIMER_DELAY_MS, this);
        timer.start();
    }

    // ----------------------------
    // Game setup/reset
    // ----------------------------
    private void initialiseGame() {
        // Reset core values
        score = 0;
        health = PLAYER_START_HEALTH;
        lastDamageTimeMs = -999999;

        // Create player near centre
        player = new Player();
        player.setInitialPosition(SCREEN_WIDTH / 2 - player.getWidth() / 2,
                                  SCREEN_HEIGHT / 2 - player.getHeight() / 2);
        player.resetToInitialPosition();

        // Create enemies
        enemies = new ArrayList<>();
        for (int i = 0; i < NUM_ENEMIES; i++) {
            Enemy e = new Enemy();

            int[] pos = randomSpawnPositionAwayFromPlayer(e.getWidth(), e.getHeight());
            e.setXPosition(pos[0]);
            e.setYPosition(pos[1]);

            e.randomiseVelocity();

            enemies.add(e);
        }

        // Create coins
        coins = new ArrayList<>();
        for (int i = 0; i < NUM_COINS; i++) {
            Coin c = new Coin();

            int[] pos = randomSpawnPositionAwayFromPlayer(c.getWidth(), c.getHeight());
            c.setXPosition(pos[0]);
            c.setYPosition(pos[1]);

            coins.add(c);
        }

        // Clear key flags
        leftPressed = rightPressed = upPressed = downPressed = false;
    }

    private int[] randomSpawnPositionAwayFromPlayer(int w, int h) {
        // Spawn not too close to edges and not too close to player start.
        int px = SCREEN_WIDTH / 2;
        int py = SCREEN_HEIGHT / 2;

        int x, y;
        int attempts = 0;

        do {
            x = SAFE_SPAWN_DISTANCE_FROM_EDGE + rand.nextInt(SCREEN_WIDTH - w - SAFE_SPAWN_DISTANCE_FROM_EDGE * 2);
            y = SAFE_SPAWN_DISTANCE_FROM_EDGE + rand.nextInt(SCREEN_HEIGHT - h - SAFE_SPAWN_DISTANCE_FROM_EDGE * 2);

            attempts++;
            if (attempts > 200) break; // fallback safety
        } while (distance(x, y, px, py) < SAFE_SPAWN_DISTANCE_FROM_PLAYER);

        return new int[] { x, y };
    }

    private double distance(int x1, int y1, int x2, int y2) {
        int dx = x2 - x1;
        int dy = y2 - y1;
        return Math.sqrt(dx * dx + dy * dy);
    }

    // ----------------------------
    // Update loop
    // ----------------------------
    private void update() {
        if (gameState != GameState.PLAYING) {
            return;
        }

        // 1) Player movement based on key flags
        player.setXVelocity(0);
        player.setYVelocity(0);

        // "Opposite direction overrides previous" behaviour:
        // if both left+right pressed, last pressed wins is complex;
        // this version prioritises right over left, down over up.
        if (leftPressed && !rightPressed) player.setXVelocity(-player.getSpeed());
        if (rightPressed) player.setXVelocity(player.getSpeed());
        if (upPressed && !downPressed) player.setYVelocity(-player.getSpeed());
        if (downPressed) player.setYVelocity(player.getSpeed());

        player.setXPosition(player.getXPosition() + player.getXVelocity(), SCREEN_WIDTH);
        player.setYPosition(player.getYPosition() + player.getYVelocity(), SCREEN_HEIGHT);

        // 2) Enemies move + bounce
        for (Enemy e : enemies) {
            e.setXPosition(e.getXPosition() + e.getXVelocity());
            e.setYPosition(e.getYPosition() + e.getYVelocity());

            // Bounce off edges (screen bounds)
            if (e.getXPosition() <= 0) {
                e.setXPosition(0);
                e.setXVelocity(Math.abs(e.getXVelocity()));
            } else if (e.getXPosition() + e.getWidth() >= SCREEN_WIDTH) {
                e.setXPosition(SCREEN_WIDTH - e.getWidth());
                e.setXVelocity(-Math.abs(e.getXVelocity()));
            }

            if (e.getYPosition() <= 0) {
                e.setYPosition(0);
                e.setYVelocity(Math.abs(e.getYVelocity()));
            } else if (e.getYPosition() + e.getHeight() >= SCREEN_HEIGHT) {
                e.setYPosition(SCREEN_HEIGHT - e.getHeight());
                e.setYVelocity(-Math.abs(e.getYVelocity()));
            }
        }

        // 3) Coin collection
        Iterator<Coin> coinIter = coins.iterator();
        while (coinIter.hasNext()) {
            Coin c = coinIter.next();
            if (!c.isCollected() && player.getRectangle().intersects(c.getRectangle())) {
                c.setCollected(true);
                score++;
                // remove from list so no further collision detection
                coinIter.remove();
            }
        }

        // 4) Win condition
        if (coins.isEmpty()) {
            gameState = GameState.GAME_WON;
            return;
        }

        // 5) Enemy damage + invulnerability
        long now = System.currentTimeMillis();
        boolean invulnerable = (now - lastDamageTimeMs) < INVULNERABLE_TIME_MS;

        player.setInvulnerable(invulnerable);

        if (!invulnerable) {
            for (Enemy e : enemies) {
                if (player.getRectangle().intersects(e.getRectangle())) {
                    health--;
                    lastDamageTimeMs = now;

                    if (health <= 0) {
                        health = 0;
                        gameState = GameState.GAME_OVER;
                    }
                    break;
                }
            }
        }
    }

    // ----------------------------
    // Rendering
    // ----------------------------
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw based on state
        if (gameState == GameState.INITIALISING) {
            drawCenteredMessage(g2, "Coin Game", 52, -40);
            drawCenteredMessage(g2, "Press SPACE to begin", 26, 20);
            drawCenteredMessage(g2, "Collect all coins and avoid enemies!", 18, 60);
            return;
        }

        // Draw sprites during gameplay / win / lose screens
        if (player != null) {
            g2.setColor(player.getColor());
            g2.fillRect(player.getXPosition(), player.getYPosition(), player.getWidth(), player.getHeight());
        }

        if (enemies != null) {
            for (Enemy e : enemies) {
                g2.setColor(e.getColor());
                g2.fillRect(e.getXPosition(), e.getYPosition(), e.getWidth(), e.getHeight());
            }
        }

        if (coins != null) {
            for (Coin c : coins) {
                if (!c.isCollected()) {
                    g2.setColor(c.getColor());
                    // Paint coin as a circle
                    g2.fillOval(c.getXPosition(), c.getYPosition(), c.getWidth(), c.getHeight());
                }
            }
        }

        // HUD only after game starts
        drawHUD(g2);

        // End-state overlays
        if (gameState == GameState.GAME_WON) {
            drawCenteredMessage(g2, "You Win!", 48, -20);
            drawCenteredMessage(g2, "Press any key to restart", 22, 30);
        } else if (gameState == GameState.GAME_OVER) {
            drawCenteredMessage(g2, "Game Over", 48, -20);
            drawCenteredMessage(g2, "Press any key to restart", 22, 30);
        }
    }

    private void drawHUD(Graphics2D g2) {
        g2.setFont(new Font("Arial", Font.BOLD, 18));

        // Score
        g2.setColor(Color.WHITE);
        g2.drawString("Coins: " + score + "/" + NUM_COINS, 20, 30);

        // Health hearts
        StringBuilder hearts = new StringBuilder();
        for (int i = 0; i < health; i++) {
            hearts.append("\u2661 ");
        }

        g2.drawString("Health: " + hearts.toString(), 20, 55);

        // Invulnerability indicator text
        if (player != null && player.isInvulnerable()) {
            g2.setColor(new Color(255, 220, 100));
            g2.drawString("Invulnerable!", 20, 80);
        }
    }

    private void drawCenteredMessage(Graphics2D g2, String msg, int fontSize, int yOffset) {
        g2.setFont(new Font("Arial", Font.BOLD, fontSize));
        g2.setColor(Color.WHITE);

        int stringWidth = g2.getFontMetrics().stringWidth(msg);
        int x = (SCREEN_WIDTH - stringWidth) / 2;
        int y = (SCREEN_HEIGHT / 2) + yOffset;

        g2.drawString(msg, x, y);
    }

    // ----------------------------
    // Timer event
    // ----------------------------
    @Override
    public void actionPerformed(ActionEvent e) {
        update();
        repaint();
    }

    // ----------------------------
    // Key input
    // ----------------------------
    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (gameState == GameState.INITIALISING) {
            if (key == KeyEvent.VK_SPACE) {
                initialiseGame();
                gameState = GameState.PLAYING;
            }
            return;
        }

        if (gameState == GameState.GAME_WON || gameState == GameState.GAME_OVER) {
            gameState = GameState.INITIALISING;
            return;
        }

        // Playing state controls
        if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) leftPressed = true;
        if (key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) rightPressed = true;
        if (key == KeyEvent.VK_UP || key == KeyEvent.VK_W) upPressed = true;
        if (key == KeyEvent.VK_DOWN || key == KeyEvent.VK_S) downPressed = true;

        // Debug keys (optional) - comment out when done
        // if (key == KeyEvent.VK_1) gameState = GameState.GAME_WON;
        // if (key == KeyEvent.VK_2) gameState = GameState.GAME_OVER;
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();

        if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) leftPressed = false;
        if (key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) rightPressed = false;
        if (key == KeyEvent.VK_UP || key == KeyEvent.VK_W) upPressed = false;
        if (key == KeyEvent.VK_DOWN || key == KeyEvent.VK_S) downPressed = false;
    }

    @Override
    public void keyTyped(KeyEvent e) {
        // Not used
    }
}