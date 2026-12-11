//raw basic dino game
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import javax.swing.AbstractAction;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class DinoGame {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            System.out.println("Dino game starting!");
            JFrame window = new JFrame("Dino Game");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            GamePanel game = new GamePanel();
            window.add(game);
            window.addWindowFocusListener(new WindowAdapter() {
                @Override
                public void windowLostFocus(WindowEvent event) {
                    game.setDuckHeld(false);
                }
            });
            window.setSize(800, 300);
            window.setLocationRelativeTo(null);
            window.setVisible(true);
        });
    }
}

class GamePanel extends JPanel {
    private static final int GROUND_Y = 200;
    private static final int DINO_X = 60;
    private static final int SCROLL_SPEED = 5;

    // Each # is one solid pixel in the design. The dots are transparent.
    private static final Sprite DINO = new Sprite(3,
        ".........#####..",
        "........#######.",
        "........##.####.",
        "........########",
        "........###.....",
        "........######..",
        "#......####.....",
        "##....#####.....",
        "###..#######....",
        ".#########.#....",
        "..########......",
        "...######.......",
        "....####........",
        "....##.##.......",
        "....#...#.......",
        "....##..##......");

    private static final Sprite DUCKING_DINO = new Sprite(3,
        "............#####..",
        "...........##.####.",
        "##...##############",
        ".############......",
        "..#########.######.",
        "....######.........",
        ".....##.##.........",
        ".....##..##........");

    private static final String[] CACTUS_PIXELS = {
        "....##...",
        "...####..",
        "...####..",
        "#..####..",
        "##.####.#",
        "##.####.#",
        ".######.#",
        "..#######",
        "...#####.",
        "...####..",
        "...####..",
        "...####.."
    };
    private static final Sprite TALL_CACTUS = new Sprite(3, CACTUS_PIXELS);
    private static final Sprite SHORT_CACTUS = new Sprite(2, CACTUS_PIXELS);

    private static final Sprite BIRD_WING_UP = new Sprite(3,
        ".......##......",
        ".......###.....",
        ".......####....",
        "...###..####...",
        "..#.###.####...",
        "############..#",
        ".....#########.",
        "......#######..",
        ".........##....");
    private static final Sprite BIRD_WING_DOWN = new Sprite(3,
        "...............",
        "...............",
        "...............",
        "...###.........",
        "..#.###........",
        "############..#",
        ".....#########.",
        "......#######..",
        ".......####....",
        "........###....",
        ".........##....");

    private final Timer timer;
    private final ArrayList<Obstacle> obstacles = new ArrayList<>();
    private int nextObstacleX = 510;
    private int nextFormation = 0;
    private int wingTick = 0;
    private int score = 0;
    private int jumpHeight = 0;
    private int upwardSpeed = 0;
    private boolean jumping = false;
    private boolean duckHeld = false;
    private boolean gameOver = false;

    GamePanel() {
        setBackground(Color.WHITE);

        bindKey("released SPACE", "jump", this::requestJump);
        bindKey("pressed DOWN", "duck", () -> setDuckHeld(true));
        bindKey("released DOWN", "stand", () -> setDuckHeld(false));
        bindKey("released R", "restart", this::restartGame);

        timer = new Timer(16, event -> updateGame());
        timer.start();
    }

    private void bindKey(String key, String name, Runnable action) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), name);
        getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                action.run();
            }
        });
    }

    void setDuckHeld(boolean held) {
        if (!gameOver) {
            duckHeld = held;
            repaint();
        }
    }

    private void requestJump() {
        if (!jumping && !duckHeld && !gameOver) {
            jumping = true;
            upwardSpeed = 13;
        }
    }

    private void updateJump() {
        if (!jumping) {
            return;
        }

        jumpHeight += upwardSpeed;
        upwardSpeed -= 1;
        if (jumpHeight <= 0) {
            jumpHeight = 0;
            upwardSpeed = 0;
            jumping = false;
        }
    }

    // Cycle through a single cactus, a low bird, and a pair of cacti.
    private void addObstaclesAhead() {
        while (nextObstacleX <= getWidth()) {
            switch (nextFormation) {
                case 0 -> obstacles.add(new Obstacle(TALL_CACTUS, nextObstacleX,
                                                     GROUND_Y - TALL_CACTUS.height));
                case 1 -> {
                    // Leave four pixels above a crouched dino even at the lowest wing position.
                    int birdY = GROUND_Y - DUCKING_DINO.height - 4 - BIRD_WING_DOWN.height;
                    obstacles.add(new Obstacle(BIRD_WING_UP, nextObstacleX, birdY));
                }
                case 2 -> {
                    obstacles.add(new Obstacle(SHORT_CACTUS, nextObstacleX,
                                               GROUND_Y - SHORT_CACTUS.height));
                    obstacles.add(new Obstacle(TALL_CACTUS, nextObstacleX + SHORT_CACTUS.width + 5,
                                               GROUND_Y - TALL_CACTUS.height));
                }
            }
            nextFormation = (nextFormation + 1) % 3;
            nextObstacleX += 270;
        }
    }

    private Sprite visibleSprite(Obstacle obstacle) {
        if (obstacle.sprite == BIRD_WING_UP && wingTick >= 8) {
            return BIRD_WING_DOWN;
        }
        return obstacle.sprite;
    }

    private Sprite currentDino() {
        return duckHeld && !jumping ? DUCKING_DINO : DINO;
    }

    private int dinoTop(Sprite dino) {
        return GROUND_Y - dino.height - jumpHeight;
    }

    private void updateGame() {
        updateJump();
        wingTick = (wingTick + 1) % 16;
        addObstaclesAhead();
        nextObstacleX -= SCROLL_SPEED;

        for (Obstacle obstacle : obstacles) {
            obstacle.x -= SCROLL_SPEED;
        }

        Sprite dino = currentDino();
        for (Obstacle obstacle : obstacles) {
            Sprite sprite = visibleSprite(obstacle);
            if (dino.touches(DINO_X, dinoTop(dino), sprite, obstacle.x, obstacle.y)) {
                gameOver = true;
                timer.stop();
                break;
            }

            int right = obstacle.x + sprite.width;
            if (right <= DINO_X && right + SCROLL_SPEED > DINO_X) {
                score++;
            }
        }
        obstacles.removeIf(obstacle -> obstacle.x + obstacle.sprite.width <= 0);
        repaint();
    }

    private void restartGame() {
        if (!gameOver) {
            return;
        }

        jumpHeight = 0;
        upwardSpeed = 0;
        jumping = false;
        duckHeld = false;
        obstacles.clear();
        nextObstacleX = 510;
        nextFormation = 0;
        wingTick = 0;
        score = 0;
        gameOver = false;
        timer.restart();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.BLACK);

        g.drawLine(0, GROUND_Y, getWidth() - 1, GROUND_Y);
        Sprite dino = currentDino();
        dino.draw(g, DINO_X, dinoTop(dino));
        for (Obstacle obstacle : obstacles) {
            visibleSprite(obstacle).draw(g, obstacle.x, obstacle.y);
        }

        g.drawString("Score: " + score, 20, 55);
        //g.drawString("Space to jump    Hold Down Arrow to duck", 20, GROUND_Y + 30);
        if (gameOver) {
            g.drawString("Game over! Press R to restart.", 20, 30);
        }
    }
}

// Obstacles move to the left. Their y position is the top of the sprite.
class Obstacle {
    final Sprite sprite;
    int x;
    final int y;

    Obstacle(Sprite sprite, int x, int y) {
        this.sprite = sprite;
        this.x = x;
        this.y = y;
    }
}

// Draw and check collisions with the same strips, so empty corners are safe.
class Sprite {
    final int width;
    final int height;
    private final ArrayList<Rectangle> strips = new ArrayList<>();

    Sprite(int scale, String... rows) {
        width = rows[0].length() * scale;
        height = rows.length * scale;
        for (int y = 0; y < rows.length; y++) {
            String row = rows[y];
            int x = 0;
            while (x < row.length()) {
                if (row.charAt(x) == '#') {
                    int start = x;
                    while (x < row.length() && row.charAt(x) == '#') {
                        x++;
                    }
                    strips.add(new Rectangle(start * scale, y * scale,
                                             (x - start) * scale, scale));
                } else {
                    x++;
                }
            }
        }
    }

    void draw(Graphics g, int x, int y) {
        for (Rectangle strip : strips) {
            g.fillRect(x + strip.x, y + strip.y, strip.width, strip.height);
        }
    }

    boolean touches(int x, int y, Sprite other, int otherX, int otherY) {
        int dx = otherX - x;
        int dy = otherY - y;
        if (dx >= width || dx + other.width <= 0 || dy >= height || dy + other.height <= 0) {
            return false;
        }
        for (Rectangle strip : strips) {
            for (Rectangle part : other.strips) {
                if (strip.intersects(dx + part.x, dy + part.y, part.width, part.height)) {
                    return true;
                }
            }
        }
        return false;
    }
}
