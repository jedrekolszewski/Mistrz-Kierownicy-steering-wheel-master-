import java.awt.Color;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Odpowiada za operacje na plikach tekstowych:
 * 1. Generowanie i wczytywanie scenariuszy z pliku 'scenariusze_gry.txt'.
 * 2. Zapisywanie oraz odczyt statystyk i błędów gracza w pliku 'historia_wynikow.txt'.
 */
public class FileManager {
    private static final String SCENARIOS_FILE = "scenariusze_gry.txt";
    private static final String STATS_FILE = "historia_wynikow.txt";
    private static final String FILE_VERSION_HEADER = "# VERSION 2";

    /**
     * Wczytuje scenariusze dla wybranego trybu gry z pliku tekstowego.
     */
    public static List<Scenario> loadScenariosByMode(Scenario.GameMode targetMode) {
        File file = new File(SCENARIOS_FILE);
        if (!file.exists() || isOutdatedScenariosFile(file)) {
            createDefaultScenariosFile(file);
        }

        List<Scenario> scenarios = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {

            String line;
            Scenario.GameMode mode = Scenario.GameMode.PLANNER;
            int levelNum = 0;
            String title = "";
            String taskDesc = "";
            Scenario.IntersectionType type = Scenario.IntersectionType.EQUAL;
            List<Vehicle> currentVehicles = null;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                if (line.startsWith("SCENARIO|")) {
                    if (currentVehicles != null && mode == targetMode) {
                        scenarios.add(new Scenario(mode, levelNum, title, taskDesc, type, currentVehicles));
                    }
                    String[] parts = line.split("\\|");
                    mode = Scenario.GameMode.valueOf(parts[1]);
                    levelNum = Integer.parseInt(parts[2]);
                    title = parts[3];
                    taskDesc = parts[4];
                    type = Scenario.IntersectionType.valueOf(parts[5]);
                    currentVehicles = new ArrayList<>();
                } else if (line.startsWith("VEHICLE|") && currentVehicles != null) {
                    String[] p = line.split("\\|");
                    String id = p[1];
                    String name = p[2];
                    Color color = parseColor(p[3]);
                    Vehicle.Direction dir = Vehicle.Direction.valueOf(p[4]);
                    Vehicle.Turn turn = Vehicle.Turn.valueOf(p[5]);
                    int order = Integer.parseInt(p[6]);
                    boolean emergency = Boolean.parseBoolean(p[7]);
                    boolean player = Boolean.parseBoolean(p[8]);
                    String ruleMsg = p[9];
                    currentVehicles.add(new Vehicle(id, name, color, dir, turn, order, emergency, player, ruleMsg));
                }
            }
            if (currentVehicles != null && mode == targetMode) {
                scenarios.add(new Scenario(mode, levelNum, title, taskDesc, type, currentVehicles));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return scenarios;
    }

    private static boolean isOutdatedScenariosFile(File file) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String firstLine = reader.readLine();
            return firstLine == null || !firstLine.trim().equals(FILE_VERSION_HEADER);
        } catch (IOException e) {
            return true;
        }
    }

    /**
     * Tworzy plik konfiguracyjny z osobnymi poziomami dla Trybu Planisty oraz Trybu Kierowcy.
     */
    private static void createDefaultScenariosFile(File file) {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.write(FILE_VERSION_HEADER + "\n");

            // --- TRYB PLANISTY (3 POZIOMY) ---
            writer.write("SCENARIO|PLANNER|1|Tryb Planisty – Poziom 1/3|Wskaż prawidłową kolejność przejazdu pojazdów przez skrzyżowanie.|EQUAL\n");
            writer.write("VEHICLE|A|Niebieski|BLUE|NORTH|STRAIGHT|1|false|false|Poprawnie! Pojazd Niebieski ma wolną prawą stronę.\n");
            writer.write("VEHICLE|B|Żółty|YELLOW|EAST|STRAIGHT|2|false|false|Złamano zasadę prawej ręki (Art. 25 ust. 1 PoRD): Żółty ma po swojej prawej stronie pojazd Niebieski (z góry). Najpierw musi przejechać Niebieski!\n");
            writer.write("VEHICLE|C|Fioletowy|PURPLE|SOUTH|STRAIGHT|3|false|false|Złamano zasadę prawej ręki (Art. 25 ust. 1 PoRD): Fioletowy ma po swojej prawej stronie pojazd Żółty. Kolejność od prawej to: Niebieski -> Żółty -> Fioletowy.\n");

            writer.write("SCENARIO|PLANNER|2|Tryb Planisty – Poziom 2/3|Wskaż prawidłową kolejność przejazdu pojazdów przez skrzyżowanie.|MAIN_VERTICAL\n");
            writer.write("VEHICLE|A|Niebieski|BLUE|SOUTH|STRAIGHT|1|false|false|Poprawnie! Jedzie drogą z pierwszeństwem na wprost.\n");
            writer.write("VEHICLE|B|Pomarańczowy|ORANGE|NORTH|LEFT|2|false|false|Złamano Art. 25 ust. 1 PoRD: Pomarańczowy jest na drodze z pierwszeństwem, ale skręca w lewo, więc musi ustąpić pojazdowi Niebieskiemu jadącemu z naprzeciwka prosto!\n");
            writer.write("VEHICLE|C|Błękitny|CYAN|EAST|STRAIGHT|3|false|false|Złamano znak A-7 (Ustąp pierwszeństwa): Błękitny pojazd znajduje się na drodze podporządkowanej i musi przepuścić oba pojazdy z drogi z pierwszeństwem.\n");

            writer.write("SCENARIO|PLANNER|3|Tryb Planisty – Poziom 3/3|Wskaż prawidłową kolejność przejazdu pojazdów przez skrzyżowanie.|MAIN_HORIZONTAL\n");
            writer.write("VEHICLE|K|Karetka|WHITE|NORTH|STRAIGHT|1|true|false|Poprawnie! Pojazd uprzywilejowany ma bezwzględne pierwszeństwo.\n");
            writer.write("VEHICLE|A|Żółty|YELLOW|WEST|RIGHT|2|false|false|Złamano Art. 9 PoRD: Karetka to pojazd uprzywilejowany na sygnałach. Ma pierwszeństwo przed wszystkimi pojazdami mimo znaku A-7!\n");
            writer.write("VEHICLE|B|Fioletowy|PURPLE|EAST|LEFT|3|false|false|Złamano Art. 9 oraz Art. 25 PoRD: Najpierw przejeżdża uprzywilejowana Karetka, potem Żółty skręcający w prawo, a dopiero na końcu Fioletowy skręcający w lewo.\n");

            // --- TRYB KIEROWCY (3 POZIOMY) ---
            writer.write("SCENARIO|DRIVER|1|Tryb Kierowcy – Poziom 1/3|Obserwuj znaki i ruch na skrzyżowaniu, a następnie przejedź bezpiecznie na wprost.|MAIN_HORIZONTAL\n");
            writer.write("VEHICLE|TY|Twój Pojazd|CYAN|SOUTH|STRAIGHT|1|false|true|Złamano znak A-7 (Ustąp pierwszeństwa): Wjechałeś na skrzyżowanie przed pojazdami jadącymi drogą z pierwszeństwem!\n");

            writer.write("SCENARIO|DRIVER|2|Tryb Kierowcy – Poziom 2/3|Zamierzasz skręcić w lewo. Oceń sytuację na skrzyżowaniu i wykonaj manewr.|MAIN_VERTICAL\n");
            writer.write("VEHICLE|TY|Twój Pojazd|CYAN|SOUTH|LEFT|1|false|true|Złamano Art. 25 ust. 1 PoRD: Skręcając w lewo na drodze z pierwszeństwem (D-1), musisz ustąpić pierwszeństwa pojazdowi jadącemu z kierunku przeciwnego na wprost!\n");

            writer.write("SCENARIO|DRIVER|3|Tryb Kierowcy – Poziom 3/3|Obserwuj sytuację na drodze podporządkowanej i bezpiecznie przejedź skrzyżowanie.|MAIN_HORIZONTAL\n");
            writer.write("VEHICLE|TY|Twój Pojazd|CYAN|SOUTH|STRAIGHT|1|false|true|Złamano Art. 9 oraz znak A-7 PoRD: Musisz przepuścić zarówno uprzywilejowaną karetkę na sygnałach, jak i pojazd jadący drogą z pierwszeństwem!\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Dopisuje wynik rozgrywki oraz podsumowanie błędów do pliku tekstowego.
     */
    public static void saveGameResult(String modeName, int score, int mistakes) {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(STATS_FILE, true), StandardCharsets.UTF_8))) {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            writer.write(String.format("[%s] %s | Wynik: %d pkt | Błędy: %d%n",
                    timestamp, modeName, score, mistakes));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Odczytuje historię wyników z pliku tekstowego.
     */
    public static String readGameResults() {
        File file = new File(STATS_FILE);
        if (!file.exists()) {
            return "Brak zapisanych wyników w pliku '" + STATS_FILE + "'.\nUkończ wybrany tryb gry, aby zapisać statystyki!";
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        } catch (IOException e) {
            return "Błąd podczas odczytu pliku statystyk: " + e.getMessage();
        }
        return sb.length() == 0 ? "Plik statystyk jest pusty." : sb.toString();
    }

    private static Color parseColor(String name) {
        switch (name.toUpperCase()) {
            case "BLUE": return new Color(37, 99, 235);
            case "YELLOW": return new Color(234, 179, 8);
            case "PURPLE": return new Color(147, 51, 234);
            case "ORANGE": return new Color(234, 88, 12);
            case "CYAN": return new Color(6, 182, 212);
            case "WHITE": return new Color(248, 250, 252);
            default: return Color.LIGHT_GRAY;
        }
    }
}