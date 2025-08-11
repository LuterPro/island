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
            File settingsFile = new File("src/resources/settings.json");
            if (!settingsFile.exists()) {
                throw new IllegalStateException("Settings file not found: " + settingsFile.getAbsolutePath());
            }
            Map<String, Object> loadedSettings = mapper.readValue(settingsFile,
                    new TypeReference<>() {
                    });
            settings.putAll(loadedSettings);

            // Безопасное приведение типов с проверкой
            Object animalsObj = settings.get("animals");
            if (animalsObj instanceof Map) {
                Map<String, Map<String, Object>> animalsConfig = (Map<String, Map<String, Object>>) animalsObj;

                for (Map.Entry<String, Map<String, Object>> entry : animalsConfig.entrySet()) {
                    Map<String, Object> animalConfig = entry.getValue();
                    animalSettings.put(entry.getKey(), new AnimalSettings(
                            ((Number) animalConfig.get("weight")).doubleValue(),
                            ((Number) animalConfig.get("maxOnCell")).intValue(),
                            ((Number) animalConfig.get("speed")).intValue(),
                            ((Number) animalConfig.get("foodForSatiety")).doubleValue()
                    ));
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading settings: " + e.getMessage());
            settings.put("islandWidth", 10);
            settings.put("islandHeight", 10);
            settings.put("animalEnergyConsumption", 0.1);
        }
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

    public AnimalSettings getAnimalSettings(String animalName) {
        return animalSettings.getOrDefault(animalName,
                new AnimalSettings(0, 0, 0, 0));
    }
}