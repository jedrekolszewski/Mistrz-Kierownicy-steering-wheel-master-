import java.util.List;

/**
 * Reprezentuje konfigurację jednego poziomu gry (tryb, typ skrzyżowania, pojazdy).
 */
public class Scenario {
    public enum GameMode {
        PLANNER, // Tryb Planisty: klikanie pojazdów w odpowiedniej kolejności
        DRIVER   // Tryb Kierowcy: sterowanie własnym pojazdem
    }

    public enum IntersectionType {
        EQUAL,          // Skrzyżowanie równorzędne
        MAIN_VERTICAL,  // Droga z pierwszeństwem pionowa (Północ-Południe)
        MAIN_HORIZONTAL // Droga z pierwszeństwem pozioma (Wschód-Zachód)
    }

    private final GameMode gameMode;
    private final int levelNumber;
    private final String title;
    private final String taskDescription;
    private final IntersectionType intersectionType;
    private final List<Vehicle> vehicles;

    public Scenario(GameMode gameMode, int levelNumber, String title, String taskDescription,
                    IntersectionType intersectionType, List<Vehicle> vehicles) {
        this.gameMode = gameMode;
        this.levelNumber = levelNumber;
        this.title = title;
        this.taskDescription = taskDescription;
        this.intersectionType = intersectionType;
        this.vehicles = vehicles;
    }

    public GameMode getGameMode() { return gameMode; }
    public int getLevelNumber() { return levelNumber; }
    public String getTitle() { return title; }
    public String getTaskDescription() { return taskDescription; }
    public IntersectionType getIntersectionType() { return intersectionType; }
    public List<Vehicle> getVehicles() { return vehicles; }
}