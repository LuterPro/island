
import models.island.Island;
import models.island.Location;
import settings.Settings;

public class Start {
    public static void main(String[] args) {
        Settings settings = Settings.getInstance();
        Island island = new Island(
                settings.getIslandWidth(),
                settings.getIslandHeight());

        initializeAnimals(island, settings);
        island.startSimulation();
    }

    private static void initializeAnimals(Island island, Settings settings) {
        Location[][] locations = island.getLocations();
    }
}