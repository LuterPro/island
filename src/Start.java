
import models.island.Island;
import settings.Settings;

public class Start {
    public static void main(String[] args) {
        Settings settings = Settings.getInstance();
        Island island = new Island(
                settings.getIslandWidth(),
                settings.getIslandHeight());

        island.startSimulation();
    }
}