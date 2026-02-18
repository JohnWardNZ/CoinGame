// BIT504
// John Ward
// 5144192
// Assessment 3

package coinGame;

import java.awt.Color;
import java.awt.Rectangle;

public class Sprite {

    private int xPosition;
    private int yPosition;
    private int xVelocity;
    private int yVelocity;
    private int width;
    private int height;

    private int initialXPosition;
    private int initialYPosition;

    private Color color;

    public Rectangle getRectangle() {
        return new Rectangle(xPosition, yPosition, width, height);
    }

    public void setInitialPosition(int x, int y) {
        initialXPosition = x;
        initialYPosition = y;
    }

    public void resetToInitialPosition() {
        xPosition = initialXPosition;
        yPosition = initialYPosition;
    }

    // Bounds limiting methods
    public void setXPosition(int x, int screenWidth) {
        if (x < 0) x = 0;
        if (x + width > screenWidth) x = screenWidth - width;
        this.xPosition = x;
    }

    public void setYPosition(int y, int screenHeight) {
        if (y < 0) y = 0;
        if (y + height > screenHeight) y = screenHeight - height;
        this.yPosition = y;
    }

    // Standard getters/setters
    public int getXPosition() { return xPosition; }
    public void setXPosition(int xPosition) { this.xPosition = xPosition; }

    public int getYPosition() { return yPosition; }
    public void setYPosition(int yPosition) { this.yPosition = yPosition; }

    public int getXVelocity() { return xVelocity; }
    public void setXVelocity(int xVelocity) { this.xVelocity = xVelocity; }

    public int getYVelocity() { return yVelocity; }
    public void setYVelocity(int yVelocity) { this.yVelocity = yVelocity; }

    public int getWidth() { return width; }
    public void setWidth(int width) { this.width = width; }

    public int getHeight() { return height; }
    public void setHeight(int height) { this.height = height; }

    public int getInitialXPosition() { return initialXPosition; }
    public void setInitialXPosition(int initialXPosition) { this.initialXPosition = initialXPosition; }

    public int getInitialYPosition() { return initialYPosition; }
    public void setInitialYPosition(int initialYPosition) { this.initialYPosition = initialYPosition; }

    public Color getColor() { return color; }
    public void setColor(Color color) { this.color = color; }
}