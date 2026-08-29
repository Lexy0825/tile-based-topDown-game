package logicalUtils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import game.TileMap;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

/** Gestisce il formato e l'accesso al salvataggio della partita. */
public final class SaveManager {
    public static final int CURRENT_VERSION = 1;

    private final Gson gson;

    public SaveManager() {
        gson = new GsonBuilder().setPrettyPrinting().create();
    }

    /**
     * Restituisce null solo quando il file non esiste. Un file presente ma
     * invalido genera un'eccezione descrittiva, evitando un reset silenzioso.
     */
    public SaveData load(File file) throws IOException {
        if (!file.exists()) {
            return null;
        }
        if (!file.isFile() || !file.canRead()) {
            throw new IOException("Il file di salvataggio non è leggibile: " + file);
        }

        SaveData data;
        try (FileReader reader = new FileReader(file)) {
            data = gson.fromJson(reader, SaveData.class);
        } catch (Exception e) {
            throw new IOException("JSON di salvataggio non valido: " + file, e);
        }

        validate(data);
        return data;
    }

    /** Scrive il save in un file temporaneo e sostituisce quello precedente. */
    public void save(File file, SaveData data) throws IOException {
        validate(data);

        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs() && !parent.isDirectory()) {
            throw new IOException("Impossibile creare la directory del salvataggio: " + parent);
        }

        File temporary = new File(file.getPath() + ".tmp");
        try (FileWriter writer = new FileWriter(temporary)) {
            gson.toJson(data, writer);
        }

        try {
            Files.move(temporary.toPath(), file.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException atomicMoveFailure) {
            Files.move(temporary.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public void validate(SaveData data) throws IOException {
        if (data == null) {
            throw new IOException("Il salvataggio è vuoto.");
        }
        if (data.saveVersion != 0 && data.saveVersion != CURRENT_VERSION) {
            throw new IOException("Versione save non supportata: " + data.saveVersion);
        }
        validateMatrix(data.map, "map", true);
        validateMatrix(data.objects, "objects", false);
        validatePosition(data.playerX, data.playerY, "player");
        validateProps(data.props);
        validateAnimals(data.animals);
    }

    private void validateMatrix(Integer[][] matrix, String name, boolean terrain) throws IOException {
        if (matrix == null || matrix.length != TileMap.SIZE) {
            throw new IOException("Matrice " + name + " con dimensioni non valide.");
        }
        for (int y = 0; y < TileMap.SIZE; y++) {
            if (matrix[y] == null || matrix[y].length != TileMap.SIZE) {
                throw new IOException("Riga " + y + " della matrice " + name + " non valida.");
            }
            for (int x = 0; x < TileMap.SIZE; x++) {
                Integer value = matrix[y][x];
                if (value == null || (terrain && (value < TileMap.GRASS || value > TileMap.WATER))
                        || (!terrain && value < 0)) {
                    throw new IOException("Valore non valido in " + name + "[" + y + "][" + x + "].");
                }
            }
        }
    }

    private void validatePosition(int x, int y, String name) throws IOException {
        if (x < 0 || y < 0 || x >= TileMap.SIZE || y >= TileMap.SIZE) {
            throw new IOException("Posizione " + name + " fuori dalla mappa: (" + x + ", " + y + ").");
        }
    }

    private void validateProps(List<PropData> props) throws IOException {
        if (props == null) {
            throw new IOException("Lista props assente.");
        }
        for (PropData prop : props) {
            if (prop == null || prop.className == null) {
                throw new IOException("Prop non valida nel salvataggio.");
            }
            validatePosition(prop.tileX, prop.tileY, "prop");
        }
    }

    private void validateAnimals(List<AnimalData> animals) throws IOException {
        if (animals == null) {
            throw new IOException("Lista animali assente.");
        }
        for (AnimalData animal : animals) {
            if (animal == null || animal.className == null) {
                throw new IOException("Animale non valido nel salvataggio.");
            }
            if (animal.tileX < 0 || animal.tileY < 0
                    || animal.tileX >= TileMap.SIZE || animal.tileY >= TileMap.SIZE) {
                throw new IOException("Posizione animale fuori dalla mappa.");
            }
        }
    }
}
