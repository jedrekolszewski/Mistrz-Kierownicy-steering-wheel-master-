import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.util.List;

/**
 * Główny obszar graficzny rozgrywki obsługujący niezależnie Tryb Planisty oraz Tryb Kierowcy.
 */
public class GamePanel extends JPanel {
    private final MainFrame mainFrame;
    private Scenario.GameMode activeMode = Scenario.GameMode.PLANNER;
    private List<Scenario> scenarios;
    private int currentScenarioIndex = 0;
    private int expectedOrder = 1;
    private int score = 0;
    private int mistakes = 0;

    // Stan komunikatu (nakładka na planszy)
    private String overlayTitle = null;
    private String overlayMessage = null;
    private boolean overlayIsError = false;
    private boolean levelCompletedPending = false;
    private boolean gameFinishedPending = false;

    // Zmienne dla Trybu Kierowcy (3 poziomy)
    private double npc1X = 110;
    private double npc2X = 930;
    private double npc3Y = -40; // Auto z naprzeciwka (Poziom 2)
    private boolean playerGoPressed = false;
    private boolean playerTurnedLeft = false;
    private JButton goButton;
    private JButton resetAttemptButton;

    private final Timer gameTimer;
    private int blinkCounter = 0;

    public GamePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(null);
        setBackground(new Color(30, 41, 59));

        setupCanvasControls();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleCanvasClick(e.getX(), e.getY());
            }
        });

        gameTimer = new Timer(25, e -> updateSimulation());
    }

    private void setupCanvasControls() {
        JButton backToMenuBtn = new JButton("Powrót do Menu");
        backToMenuBtn.setFont(new Font("SansSerif", Font.BOLD, 15));
        backToMenuBtn.setBackground(new Color(51, 65, 85));
        backToMenuBtn.setForeground(Color.WHITE);
        backToMenuBtn.setFocusPainted(false);
        backToMenuBtn.setBounds(830, 18, 165, 38);
        backToMenuBtn.addActionListener(e -> {
            gameTimer.stop();
            mainFrame.showMenu();
        });
        add(backToMenuBtn);

        goButton = new JButton("JEDŹ (Wjedź na skrzyżowanie)");
        goButton.setFont(new Font("SansSerif", Font.BOLD, 18));
        goButton.setBackground(new Color(2, 132, 199));
        goButton.setForeground(Color.WHITE);
        goButton.setFocusPainted(false);
        goButton.setBounds(332, 680, 360, 48);
        goButton.setVisible(false);
        goButton.addActionListener(e -> {
            if (overlayTitle == null) {
                playerGoPressed = true;
            }
        });
        add(goButton);

        resetAttemptButton = new JButton("Powtórz najazd");
        resetAttemptButton.setFont(new Font("SansSerif", Font.BOLD, 15));
        resetAttemptButton.setBackground(new Color(71, 85, 105));
        resetAttemptButton.setForeground(Color.WHITE);
        resetAttemptButton.setFocusPainted(false);
        resetAttemptButton.setBounds(710, 680, 160, 48);
        resetAttemptButton.setVisible(false);
        resetAttemptButton.addActionListener(e -> resetDriverAttempt());
        add(resetAttemptButton);
    }

    public void startMode(Scenario.GameMode mode) {
        this.activeMode = mode;
        this.scenarios = FileManager.loadScenariosByMode(mode);
        this.score = 0;
        this.mistakes = 0;
        loadScenario(0);
        gameTimer.start();
    }

    private void loadScenario(int index) {
        this.currentScenarioIndex = index;
        this.expectedOrder = 1;
        this.overlayTitle = null;
        this.overlayMessage = null;
        this.levelCompletedPending = false;
        this.gameFinishedPending = false;

        Scenario sc = getCurrentScenario();
        if (sc == null) return;

        for (Vehicle v : sc.getVehicles()) {
            v.resetPosition();
        }

        boolean isDriver = (sc.getGameMode() == Scenario.GameMode.DRIVER);
        goButton.setVisible(isDriver);
        resetAttemptButton.setVisible(isDriver);
        if (isDriver) {
            resetDriverAttempt();
        }
        repaint();
    }

    private void resetDriverAttempt() {
        playerGoPressed = false;
        playerTurnedLeft = false;
        Scenario sc = getCurrentScenario();
        if (sc == null || sc.getVehicles().isEmpty()) return;

        Vehicle playerCar = sc.getVehicles().get(0);
        playerCar.resetPosition();
        playerCar.setX(552);
        playerCar.setY(630);

        int lvl = sc.getLevelNumber();
        if (lvl == 1) {
            npc1X = 110;
            npc2X = 940;
        } else if (lvl == 2) {
            npc3Y = -30;
        } else {
            npc1X = 140; // Karetka z lewej
            npc2X = -90; // Drugie auto z lewej za karetką
        }
    }

    private Scenario getCurrentScenario() {
        if (scenarios == null || currentScenarioIndex < 0 || currentScenarioIndex >= scenarios.size()) {
            return null;
        }
        return scenarios.get(currentScenarioIndex);
    }

    private void handleCanvasClick(int mx, int my) {
        if (overlayTitle != null) {
            if (mx >= 412 && mx <= 612 && my >= 470 && my <= 520) {
                dismissOverlay();
            }
            return;
        }

        Scenario sc = getCurrentScenario();
        if (sc == null || sc.getGameMode() != Scenario.GameMode.PLANNER) return;

        for (Vehicle v : sc.getVehicles()) {
            if (!v.isCleared() && !v.isMoving() && v.containsPoint(mx, my)) {
                if (v.getCorrectOrder() == expectedOrder) {
                    v.setMoving(true);
                    expectedOrder++;
                    score += 100;
                } else {
                    mistakes++;
                    score = Math.max(0, score - 50);
                    showOverlay("NARUSZONO REGUŁĘ PIERWSZEŃSTWA!", v.getViolationMessage(), true);
                }
                repaint();
                return;
            }
        }
    }

    private void dismissOverlay() {
        boolean wasError = overlayIsError;
        overlayTitle = null;
        overlayMessage = null;

        if (gameFinishedPending) {
            gameTimer.stop();
            mainFrame.showMenu();
            return;
        }

        if (levelCompletedPending) {
            levelCompletedPending = false;
            if (currentScenarioIndex + 1 < scenarios.size()) {
                loadScenario(currentScenarioIndex + 1);
            } else {
                String modeLabel = (activeMode == Scenario.GameMode.PLANNER) ? "Tryb Planisty" : "Tryb Kierowcy";
                FileManager.saveGameResult(modeLabel, score, mistakes);
                gameFinishedPending = true;
                showOverlay("UKOŃCZONO: " + modeLabel.toUpperCase(),
                        "Zdobyte punkty: " + score + " pkt | Liczba błędów: " + mistakes +
                                ". Wynik zapisano w pliku historia_wynikow.txt.", false);
            }
            return;
        }

        Scenario sc = getCurrentScenario();
        if (wasError && sc != null && sc.getGameMode() == Scenario.GameMode.DRIVER) {
            resetDriverAttempt();
        }
        repaint();
    }

    private void showOverlay(String title, String message, boolean isError) {
        this.overlayTitle = title;
        this.overlayMessage = message;
        this.overlayIsError = isError;
        repaint();
    }

    private void updateSimulation() {
        blinkCounter = (blinkCounter + 1) % 30;
        if (overlayTitle != null) {
            repaint();
            return;
        }

        Scenario sc = getCurrentScenario();
        if (sc == null) return;

        if (sc.getGameMode() == Scenario.GameMode.PLANNER) {
            boolean allCleared = true;
            for (Vehicle v : sc.getVehicles()) {
                v.updateAnimation();
                if (!v.isCleared()) {
                    allCleared = false;
                }
            }
            if (allCleared && !levelCompletedPending) {
                levelCompletedPending = true;
                showOverlay("POZIOM UKOŃCZONY POPRAWNIE!",
                        "Wszystkie pojazdy opuściły skrzyżowanie zgodnie z przepisami Prawa o ruchu drogowym.", false);
            }
        } else {
            updateDriverSimulation(sc);
        }
        repaint();
    }

    private void updateDriverSimulation(Scenario sc) {
        int lvl = sc.getLevelNumber();
        Vehicle playerCar = sc.getVehicles().get(0);

        if (lvl == 1) {
            npc1X += 4.2;
            npc2X -= 4.2;
        } else if (lvl == 2) {
            npc3Y += 4.2;
        } else {
            npc1X += 4.6;
            npc2X += 4.2;
        }

        if (!playerGoPressed) {
            if (playerCar.getY() > 495) {
                playerCar.setY(playerCar.getY() - 3.2);
            }
            return;
        }

        // Ruch pojazdu gracza po kliknięciu JEDŹ
        if (playerCar.getTurn() == Vehicle.Turn.LEFT) {
            if (!playerTurnedLeft && playerCar.getY() > 344) {
                playerCar.setY(playerCar.getY() - 5.0);
            } else {
                playerTurnedLeft = true;
                playerCar.setY(344);
                playerCar.setX(playerCar.getX() - 5.0);
            }
        } else {
            playerCar.setY(playerCar.getY() - 5.0);
        }

        // Weryfikacja pierwszeństwa na obszarze skrzyżowania
        boolean inIntersection = (playerCar.getX() >= 420 && playerCar.getX() <= 592 &&
                playerCar.getY() >= 300 && playerCar.getY() <= 475);

        if (inIntersection) {
            boolean violation = false;
            if (lvl == 1) {
                violation = (npc1X >= 360 && npc1X <= 620) || (npc2X >= 400 && npc2X <= 660);
            } else if (lvl == 2) {
                violation = (npc3Y >= 220 && npc3Y <= 480);
            } else {
                violation = (npc1X >= 340 && npc1X <= 630) || (npc2X >= 360 && npc2X <= 630);
            }

            if (violation) {
                mistakes++;
                score = Math.max(0, score - 50);
                showOverlay("NARUSZONO REGUŁĘ PIERWSZEŃSTWA!", playerCar.getViolationMessage(), true);
                return;
            }
        }

        // Poziom zaliczony po opuszczeniu tarczy skrzyżowania
        boolean exited = (playerCar.getTurn() == Vehicle.Turn.LEFT)
                ? (playerCar.getX() < 340)
                : (playerCar.getY() < 230);

        if (exited && !levelCompletedPending) {
            score += 150;
            levelCompletedPending = true;
            showOverlay("BEZPIECZNY PRZEJAZD!",
                    "Prawidłowo zastosowałeś zasady pierwszeństwa i bezpiecznie pokonałeś skrzyżowanie.", false);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Scenario sc = getCurrentScenario();
        if (sc == null) return;

        drawEnvironmentAndRoads(g2);
        drawTrafficSigns(g2, sc.getIntersectionType());

        if (sc.getGameMode() == Scenario.GameMode.PLANNER) {
            for (Vehicle v : sc.getVehicles()) {
                if (!v.isCleared()) {
                    drawVehicle(g2, v, v.getAngleDeg());
                }
            }
        } else {
            drawDriverScene(g2, sc);
        }

        drawTopHud(g2, sc);

        if (overlayTitle != null) {
            drawEducationalOverlay(g2);
        }
    }

    private void drawEnvironmentAndRoads(Graphics2D g2) {
        g2.setColor(new Color(45, 74, 62));
        g2.fillRect(0, 75, 1024, 693);

        g2.setColor(new Color(148, 163, 184));
        g2.fillRect(420, 75, 184, 693);
        g2.fillRect(0, 292, 1024, 184);

        g2.setColor(new Color(51, 65, 85));
        g2.fillRect(432, 75, 160, 693);
        g2.fillRect(0, 304, 1024, 160);

        g2.setColor(Color.WHITE);
        Stroke dashed = new BasicStroke(3, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{16, 16}, 0);
        g2.setStroke(dashed);
        g2.drawLine(512, 85, 512, 290);
        g2.drawLine(512, 480, 512, 755);
        g2.drawLine(10, 384, 415, 384);
        g2.drawLine(610, 384, 1014, 384);

        g2.setStroke(new BasicStroke(4));
        g2.drawLine(434, 298, 510, 298);
        g2.drawLine(514, 470, 590, 470);
        g2.drawLine(426, 386, 426, 462);
        g2.drawLine(598, 306, 598, 382);
    }

    private void drawTrafficSigns(Graphics2D g2, Scenario.IntersectionType type) {
        if (type == Scenario.IntersectionType.EQUAL) {
            drawWarningSign(g2, 615, 495, "X");
            return;
        }

        if (type == Scenario.IntersectionType.MAIN_VERTICAL) {
            drawPrioritySignD1(g2, 615, 495);
            drawPrioritySignD1(g2, 395, 265);
            drawYieldSignA7(g2, 395, 495);
            drawYieldSignA7(g2, 615, 265);
        } else if (type == Scenario.IntersectionType.MAIN_HORIZONTAL) {
            drawPrioritySignD1(g2, 395, 495);
            drawPrioritySignD1(g2, 615, 265);
            drawYieldSignA7(g2, 615, 495);
            drawYieldSignA7(g2, 395, 265);
        }
    }

    private void drawPrioritySignD1(Graphics2D g2, int x, int y) {
        Polygon diamond = new Polygon(
                new int[]{x, x + 18, x, x - 18},
                new int[]{y - 18, y, y + 18, y}, 4);
        g2.setColor(Color.WHITE);
        g2.fillPolygon(diamond);
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2));
        g2.drawPolygon(diamond);

        Polygon inner = new Polygon(
                new int[]{x, x + 12, x, x - 12},
                new int[]{y - 12, y, y + 12, y}, 4);
        g2.setColor(new Color(250, 204, 21));
        g2.fillPolygon(inner);
    }

    private void drawYieldSignA7(Graphics2D g2, int x, int y) {
        Polygon triangle = new Polygon(
                new int[]{x - 18, x + 18, x},
                new int[]{y - 14, y - 14, y + 18}, 3);
        g2.setColor(new Color(250, 204, 21));
        g2.fillPolygon(triangle);
        g2.setColor(new Color(220, 38, 38));
        g2.setStroke(new BasicStroke(4));
        g2.drawPolygon(triangle);
    }

    private void drawWarningSign(Graphics2D g2, int x, int y, String symbol) {
        Polygon triangle = new Polygon(
                new int[]{x, x + 18, x - 18},
                new int[]{y - 18, y + 14, y + 14}, 3);
        g2.setColor(new Color(250, 204, 21));
        g2.fillPolygon(triangle);
        g2.setColor(new Color(220, 38, 38));
        g2.setStroke(new BasicStroke(3));
        g2.drawPolygon(triangle);
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.drawString(symbol, x - 5, y + 9);
    }

    private void drawVehicle(Graphics2D g2, Vehicle v, double angleDeg) {
        AffineTransform old = g2.getTransform();
        g2.translate(v.getX(), v.getY());
        g2.rotate(Math.toRadians(angleDeg));

        g2.setColor(v.getColor());
        g2.fillRoundRect(-20, -32, 40, 64, 12, 12);
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(-20, -32, 40, 64, 12, 12);

        g2.setColor(new Color(30, 41, 59));
        g2.fillRect(-15, -18, 30, 14);

        if (v.isEmergency()) {
            g2.setColor(blinkCounter < 15 ? new Color(37, 99, 235) : Color.WHITE);
            g2.fillRect(-12, -2, 24, 8);
        }

        if (v.getTurn() != Vehicle.Turn.STRAIGHT && blinkCounter < 15) {
            g2.setColor(new Color(251, 191, 36));
            if (v.getTurn() == Vehicle.Turn.LEFT) {
                g2.fillOval(-22, -30, 8, 8);
            } else {
                g2.fillOval(14, -30, 8, 8);
            }
        }

        g2.setTransform(old);

        int lx = (int) v.getX();
        int ly = (int) v.getY();
        String turnArrow = v.getTurn() == Vehicle.Turn.STRAIGHT ? "↑" :
                (v.getTurn() == Vehicle.Turn.LEFT ? "↰" : "↱");
        String tag = v.getName() + " [" + turnArrow + "]";

        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        int textW = g2.getFontMetrics().stringWidth(tag);
        g2.setColor(new Color(15, 23, 42, 220));
        g2.fillRoundRect(lx - textW / 2 - 6, ly + 36, textW + 12, 22, 8, 8);
        g2.setColor(Color.WHITE);
        g2.drawString(tag, lx - textW / 2, ly + 52);
    }

    private void drawDriverScene(Graphics2D g2, Scenario sc) {
        Vehicle playerCar = sc.getVehicles().get(0);
        double playerAngle = playerTurnedLeft ? 270 : 0;
        drawVehicle(g2, playerCar, playerAngle);

        int lvl = sc.getLevelNumber();
        if (lvl == 1) {
            drawNpcCar(g2, npc1X, 424, 90, new Color(234, 179, 8), false);
            drawNpcCar(g2, npc2X, 344, 270, new Color(147, 51, 234), false);
        } else if (lvl == 2) {
            drawNpcCar(g2, 472, npc3Y, 180, new Color(234, 88, 12), false);
        } else {
            drawNpcCar(g2, npc1X, 424, 90, new Color(248, 250, 252), true);
            drawNpcCar(g2, npc2X, 424, 90, new Color(37, 99, 235), false);
        }
    }

    private void drawNpcCar(Graphics2D g2, double x, double y, double angle, Color color, boolean isAmbulance) {
        AffineTransform old = g2.getTransform();
        g2.translate(x, y);
        g2.rotate(Math.toRadians(angle));
        g2.setColor(color);
        g2.fillRoundRect(-20, -32, 40, 64, 12, 12);
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(-20, -32, 40, 64, 12, 12);
        g2.setColor(new Color(30, 41, 59));
        g2.fillRect(-15, -18, 30, 14);

        if (isAmbulance) {
            g2.setColor(blinkCounter < 15 ? new Color(37, 99, 235) : Color.WHITE);
            g2.fillRect(-12, -2, 24, 8);
        }
        g2.setTransform(old);
    }

    private void drawTopHud(Graphics2D g2, Scenario sc) {
        g2.setColor(new Color(15, 23, 42));
        g2.fillRect(0, 0, 1024, 75);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
        g2.drawString(sc.getTitle() + "   |   Punkty: " + score + "   |   Błędy: " + mistakes, 24, 30);

        g2.setColor(new Color(186, 230, 253));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g2.drawString(sc.getTaskDescription(), 24, 58);
    }

    private void drawEducationalOverlay(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 170));
        g2.fillRect(0, 75, 1024, 693);

        int boxX = 182, boxY = 230, boxW = 660, boxH = 310;
        g2.setColor(new Color(15, 23, 42));
        g2.fillRoundRect(boxX, boxY, boxW, boxH, 20, 20);

        g2.setColor(overlayIsError ? new Color(245, 158, 11) : new Color(56, 189, 248));
        g2.setStroke(new BasicStroke(4));
        g2.drawRoundRect(boxX, boxY, boxW, boxH, 20, 20);

        g2.setFont(new Font("SansSerif", Font.BOLD, 24));
        g2.drawString(overlayTitle, boxX + 32, boxY + 52);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 19));
        drawWrappedText(g2, overlayMessage, boxX + 32, boxY + 100, boxW - 64, 28);

        g2.setColor(new Color(37, 99, 235));
        g2.fillRoundRect(412, 470, 200, 50, 12, 12);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 19));
        g2.drawString("Zrozumiałem", 453, 502);
    }

    private void drawWrappedText(Graphics2D g2, String text, int x, int y, int maxWidth, int lineHeight) {
        FontMetrics fm = g2.getFontMetrics();
        String[] words = text.split(" ");
        StringBuilder currentLine = new StringBuilder();
        int curY = y;

        for (String word : words) {
            if (fm.stringWidth(currentLine + word) < maxWidth) {
                currentLine.append(word).append(" ");
            } else {
                g2.drawString(currentLine.toString(), x, curY);
                curY += lineHeight;
                currentLine = new StringBuilder(word).append(" ");
            }
        }
        g2.drawString(currentLine.toString(), x, curY);
    }
}