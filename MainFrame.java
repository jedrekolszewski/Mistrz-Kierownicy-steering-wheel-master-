import javax.swing.*;
import java.awt.*;

/**
 * Główne okno aplikacji (1024x768) przełączające widoki pomiędzy
 * Menu Głównym a Planszą Rozgrywki za pomocą CardLayout.
 */
public class MainFrame extends JFrame {
    private static final String MENU_VIEW = "MENU";
    private static final String GAME_VIEW = "GAME";

    private final CardLayout cardLayout;
    private final JPanel mainContainer;
    private final GamePanel gamePanel;

    public MainFrame() {
        setTitle("Symulator Pierwszeństwa: Mistrz Skrzyżowań (Serious Game)");
        setSize(1024, 768);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);

        MenuPanel menuPanel = new MenuPanel(this);
        gamePanel = new GamePanel(this);

        mainContainer.add(menuPanel, MENU_VIEW);
        mainContainer.add(gamePanel, GAME_VIEW);

        add(mainContainer);
        showMenu();
    }

    public void showMenu() {
        cardLayout.show(mainContainer, MENU_VIEW);
    }

    public void startGameMode(Scenario.GameMode mode) {
        cardLayout.show(mainContainer, GAME_VIEW);
        gamePanel.startMode(mode);
    }
}