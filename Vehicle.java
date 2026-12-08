import java.awt.Color;

/**
 * Reprezentuje pojedynczy pojazd na skrzyżowaniu wraz z jego kierunkiem,
 * priorytetem oraz regułą pierwszeństwa.
 */
public class Vehicle {
    public enum Direction { NORTH, SOUTH, EAST, WEST }
    public enum Turn { STRAIGHT, LEFT, RIGHT }

    private final String id;
    private final String name;
    private final Color color;
    private final Direction startDir;
    private final Turn turn;
    private final int correctOrder;
    private final boolean emergency;
    private final boolean playerControlled;
    private final String violationMessage;

    private double x;
    private double y;
    private double angleDeg;
    private boolean moving;
    private boolean cleared;
    private boolean turned;

    public Vehicle(String id, String name, Color color, Direction startDir, Turn turn,
                   int correctOrder, boolean emergency, boolean playerControlled, String violationMessage) {
        this.id = id;
        this.name = name;
        this.color = color;
        this.startDir = startDir;
        this.turn = turn;
        this.correctOrder = correctOrder;
        this.emergency = emergency;
        this.playerControlled = playerControlled;
        this.violationMessage = violationMessage;
        resetPosition();
    }

    /**
     * Ustawia pojazd na pozycji startowej odpowiedniego pasa ruchu (ruch prawostronny).
     */
    public void resetPosition() {
        this.moving = false;
        this.cleared = false;
        this.turned = false;

        switch (startDir) {
            case NORTH: // Z góry w dół (prawy pas to x = 472)
                this.x = 472;
                this.y = 210;
                this.angleDeg = 180;
                break;
            case SOUTH: // Z dołu w górę (prawy pas to x = 552)
                this.x = 552;
                this.y = 560;
                this.angleDeg = 0;
                break;
            case WEST: // Z lewej w prawo (prawy pas to y = 424)
                this.x = 320;
                this.y = 424;
                this.angleDeg = 90;
                break;
            case EAST: // Z prawej w lewo (prawy pas to y = 344)
                this.x = 704;
                this.y = 344;
                this.angleDeg = 270;
                break;
        }
    }

    /**
     * Aktualizuje animację przejazdu pojazdu przez skrzyżowanie.
     */
    public void updateAnimation() {
        if (!moving || cleared) return;

        double speed = 5.0;
        switch (startDir) {
            case NORTH:
                if (!turned && turn == Turn.RIGHT && y >= 344) {
                    y = 344;
                    turned = true;
                    angleDeg = 270;
                } else if (!turned && turn == Turn.LEFT && y >= 424) {
                    y = 424;
                    turned = true;
                    angleDeg = 90;
                }
                if (!turned) y += speed;
                else if (turn == Turn.RIGHT) x -= speed;
                else x += speed;
                break;

            case SOUTH:
                if (!turned && turn == Turn.RIGHT && y <= 424) {
                    y = 424;
                    turned = true;
                    angleDeg = 90;
                } else if (!turned && turn == Turn.LEFT && y <= 344) {
                    y = 344;
                    turned = true;
                    angleDeg = 270;
                }
                if (!turned) y -= speed;
                else if (turn == Turn.RIGHT) x += speed;
                else x -= speed;
                break;

            case WEST:
                if (!turned && turn == Turn.RIGHT && x >= 472) {
                    x = 472;
                    turned = true;
                    angleDeg = 180;
                } else if (!turned && turn == Turn.LEFT && x >= 552) {
                    x = 552;
                    turned = true;
                    angleDeg = 0;
                }
                if (!turned) x += speed;
                else if (turn == Turn.RIGHT) y += speed;
                else y -= speed;
                break;

            case EAST:
                if (!turned && turn == Turn.RIGHT && x <= 552) {
                    x = 552;
                    turned = true;
                    angleDeg = 0;
                } else if (!turned && turn == Turn.LEFT && x <= 472) {
                    x = 472;
                    turned = true;
                    angleDeg = 180;
                }
                if (!turned) x -= speed;
                else if (turn == Turn.RIGHT) y -= speed;
                else y += speed;
                break;
        }

        if (x < -70 || x > 1094 || y < -70 || y > 838) {
            cleared = true;
            moving = false;
        }
    }

    public boolean containsPoint(int px, int py) {
        return Math.abs(px - x) <= 34 && Math.abs(py - y) <= 34;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Color getColor() { return color; }
    public Direction getStartDir() { return startDir; }
    public Turn getTurn() { return turn; }
    public int getCorrectOrder() { return correctOrder; }
    public boolean isEmergency() { return emergency; }
    public boolean isPlayerControlled() { return playerControlled; }
    public String getViolationMessage() { return violationMessage; }
    public double getX() { return x; }
    public double getY() { return y; }
    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }
    public double getAngleDeg() { return angleDeg; }
    public boolean isMoving() { return moving; }
    public void setMoving(boolean moving) { this.moving = moving; }
    public boolean isCleared() { return cleared; }
    public void setCleared(boolean cleared) { this.cleared = cleared; }
}