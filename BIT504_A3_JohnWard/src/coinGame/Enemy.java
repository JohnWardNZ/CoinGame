// BIT504
// John Ward
// 5144192
// Assessment 3

package coinGame;

import java.awt.Color;
import java.util.Random;

public class Enemy extends Sprite {

    private static final int ENEMY_SIZE = 24;
    private static final int ENEMY_SPEED_MIN = 2;
    private static final int ENEMY_SPEED_MAX = 4;

    private Random rand = new Random();

    public Enemy() {
        setWidth(ENEMY_SIZE);
        setHeight(ENEMY_SIZE);
        setColor(new Color(255, 90, 90));
    }

    public void randomiseVelocity() {
        int vx = randSpeed();
        int vy = randSpeed();

        // Ensure not stationary
        if (vx == 0) vx = 2;
        if (vy == 0) vy = -2;

        setXVelocity(vx);
        setYVelocity(vy);
    }

    private int randSpeed() {
        int speed = ENEMY_SPEED_MIN + rand.nextInt(ENEMY_SPEED_MAX - ENEMY_SPEED_MIN + 1);
        if (rand.nextBoolean()) speed *= -1;
        return speed;
    }
}