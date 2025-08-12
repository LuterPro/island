package settings;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class Settings {
    private static Settings instance;
    private final Map<String, Object> settings;
    private final Map<String, AnimalSettings> animalSettings;

    private Settings() {
        this.settings = new HashMap<>();
        this.animalSettings = new HashMap<>();
        loadSettings();
    }

    public static synchronized Settings getInstance() {
        if (instance == null) {
            instance = new Settings();
        }
        return instance;
    }

    @SuppressWarnings("unchecked")
    private void loadSettings() {
        ObjectMapper mapper = new ObjectMapper();
        try {
            File settingsFile = new File("src/main/resources/settings.json");
            Map<String, Object> loadedSettings = mapper.readValue(settingsFile,
                    new TypeReference<>() {});
            settings.putAll(loadedSettings);

            Map<String, Map<String, Object>> animalsConfig =
                    (Map<String, Map<String, Object>>) settings.get("animals");

            for (Map.Entry<String, Map<String, Object>> entry : animalsConfig.entrySet()) {
                Map<String, Object> animalConfig = entry.getValue();
                animalSettings.put(entry.getKey(), new AnimalSettings(
                        ((Number) animalConfig.get("weight")).doubleValue(),
                        ((Number) animalConfig.get("maxOnCell")).intValue(),
                        ((Number) animalConfig.get("speed")).intValue(),
                        ((Number) animalConfig.get("foodForSatiety")).doubleValue(),
                        ((Number) animalConfig.getOrDefault("initialCount", 0)).intValue()
                ));
            }
        } catch (IOException e) {
            System.err.println("Error loading settings: " + e.getMessage());
            // Установка значений по умолчанию
        }
    }

    public Map<String, AnimalSettings> getAllAnimalSettings() {
        return animalSettings;
    }

    public int getIslandWidth() {
        return (int) settings.getOrDefault("islandWidth", 10);
    }

    public int getIslandHeight() {
        return (int) settings.getOrDefault("islandHeight", 10);
    }

    public double getAnimalEnergyConsumption() {
        return (double) settings.getOrDefault("animalEnergyConsumption", 0.1);
    }

    @SuppressWarnings("unchecked")
    public double getEatingProbability(String predatorType, String preyType) {
        try {
            Map<String, Map<String, Double>> eatingProbes =
                    (Map<String, Map<String, Double>>) settings.get("eatingProbabilities");
            return eatingProbes.get(predatorType).getOrDefault(preyType, 0.0);
        } catch (Exception e) {
            return 0.0; // Если конфигурация не найдена
        }
    }

    public AnimalSettings getAnimalSettings(String animalName) {
        return animalSettings.getOrDefault(animalName,
                new AnimalSettings(0,
                                    0,
                                    0,
                                    0,
                                    0));
    }
}