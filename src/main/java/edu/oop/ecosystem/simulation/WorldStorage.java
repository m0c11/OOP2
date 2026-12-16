package edu.oop.ecosystem.simulation;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import edu.oop.ecosystem.model.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Сохранение и загрузка полного состояния симуляции в JSON. */
public class WorldStorage {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void save(Simulation simulation, Path file) throws IOException {
        World world = simulation.getWorld();
        SaveData data = new SaveData();
        data.width = world.getWidth();
        data.height = world.getHeight();
        data.generation = world.getGeneration();
        data.grass = world.getGrassCopy();
        data.randomState = simulation.getRandomState();
        data.animals = new ArrayList<>();

        for (Animal animal : world.getAnimals()) {
            AnimalData saved = new AnimalData();
            saved.type = animal instanceof Herbivore ? "herbivore" : "predator";
            saved.row = animal.getPosition().getRow();
            saved.column = animal.getPosition().getColumn();
            saved.energy = animal.getEnergy();
            saved.age = animal.getAge();
            data.animals.add(saved);
        }

        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(file, GSON.toJson(data));
    }

    public static Simulation load(Path file) throws IOException {
        SaveData data;
        try {
            data = GSON.fromJson(Files.readString(file), SaveData.class);
        } catch (JsonParseException e) {
            throw new IOException("Файл сохранения содержит некорректный JSON.", e);
        }
        if (data == null || data.width <= 0 || data.height <= 0
                || data.grass == null || data.animals == null) {
            throw new IOException("Файл сохранения повреждён или имеет неверный формат.");
        }

        List<Animal> animals = new ArrayList<>();
        for (AnimalData saved : data.animals) {
            Position position = new Position(saved.row, saved.column);
            if ("herbivore".equals(saved.type)) {
                animals.add(new Herbivore(position, saved.energy, saved.age));
            } else if ("predator".equals(saved.type)) {
                animals.add(new Predator(position, saved.energy, saved.age));
            } else {
                throw new IOException("Неизвестный тип животного в файле.");
            }
        }

        try {
            World world = new World(data.width, data.height, data.grass, animals, data.generation);
            return new Simulation(world, data.randomState, true);
        } catch (RuntimeException e) {
            throw new IOException("Не удалось восстановить мир из файла.", e);
        }
    }

    private static class SaveData {
        int width;
        int height;
        int generation;
        int[][] grass;
        long randomState;
        List<AnimalData> animals;
    }

    private static class AnimalData {
        String type;
        int row;
        int column;
        int energy;
        int age;
    }
}