import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Ekran menu głównego aplikacji. Rozdziela niezależny Tryb Planisty oraz Tryb Kierowcy.
 */
public class MenuPanel extends JPanel {

    public MenuPanel(MainFrame mainFrame) {
        setLayout(new BorderLayout());
        setBackground(new Color(15, 23, 42));

        // Nagłówek
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(new Color(15, 23, 42));
        headerPanel.setBorder(new EmptyBorder(60, 40, 30, 40));

        JLabel badgeLabel = new JLabel("SERIOUS GAME  |  PRAWO O RUCHU DROGOWYM");
        badgeLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        badgeLabel.setForeground(new Color(56, 189, 248));
        badgeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("Symulator Pierwszeństwa: Mistrz Skrzyżowań");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 34));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setBorder(new EmptyBorder(15, 0, 10, 0));

        JLabel subtitleLabel = new JLabel("Wybierz tryb rozgrywki poniżej");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        subtitleLabel.setForeground(new Color(203, 213, 225));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(badgeLabel);
        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);
        add(headerPanel, BorderLayout.NORTH);

        // Przyciski wyboru trybu
        JPanel buttonsContainer = new JPanel();
        buttonsContainer.setLayout(new BoxLayout(buttonsContainer, BoxLayout.Y_AXIS));
        buttonsContainer.setBackground(new Color(15, 23, 42));
        buttonsContainer.setBorder(new EmptyBorder(20, 260, 60, 260));

        JButton plannerModeBtn = createMenuButton("1. Tryb Planisty (Kolejność przejazdu – 3 poziomy)", new Color(37, 99, 235));
        plannerModeBtn.addActionListener(e -> mainFrame.startGameMode(Scenario.GameMode.PLANNER));

        JButton driverModeBtn = createMenuButton("2. Tryb Kierowcy (Prowadź swój pojazd – 3 poziomy)", new Color(2, 132, 199));
        driverModeBtn.addActionListener(e -> mainFrame.startGameMode(Scenario.GameMode.DRIVER));

        JButton statsBtn = createMenuButton("3. Historia wyników i błędów (Odczyt z pliku)", new Color(51, 65, 85));
        statsBtn.addActionListener(e -> showStatsDialog());

        JButton exitBtn = createMenuButton("4. Zakończ program", new Color(71, 85, 105));
        exitBtn.addActionListener(e -> System.exit(0));

        buttonsContainer.add(plannerModeBtn);
        buttonsContainer.add(Box.createRigidArea(new Dimension(0, 18)));
        buttonsContainer.add(driverModeBtn);
        buttonsContainer.add(Box.createRigidArea(new Dimension(0, 18)));
        buttonsContainer.add(statsBtn);
        buttonsContainer.add(Box.createRigidArea(new Dimension(0, 18)));
        buttonsContainer.add(exitBtn);

        add(buttonsContainer, BorderLayout.CENTER);

        JLabel footerLabel = new JLabel("Politechnika Gdańska • Wydział ETI • Projekt: Języki programowania wysokiego poziomu", SwingConstants.CENTER);
        footerLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        footerLabel.setForeground(new Color(148, 163, 184));
        footerLabel.setBorder(new EmptyBorder(0, 0, 25, 0));
        add(footerLabel, BorderLayout.SOUTH);
    }

    private JButton createMenuButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 18));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bgColor);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(520, 58));
        btn.setPreferredSize(new Dimension(520, 58));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void showStatsDialog() {
        String content = FileManager.readGameResults();
        JTextArea textArea = new JTextArea(content, 14, 48);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 15));
        textArea.setEditable(false);
        textArea.setMargin(new Insets(10, 10, 10, 10));
        JOptionPane.showMessageDialog(this, new JScrollPane(textArea),
                "Zapisane wyniki z pliku historia_wynikow.txt", JOptionPane.INFORMATION_MESSAGE);
    }
}