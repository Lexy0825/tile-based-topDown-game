package game;

import game.props.PropPlant;
import logicalUtils.AnimatedObject;
import logicalUtils.MatrixManager;
import logicalUtils.PropData;
import logicalUtils.SaveData;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import logicalUtils.SaveManager;

public class TileMap {

    // Dimensioni mappa
    public static final int TILE_SIZE = 32;
    public static final int SIZE = 150;

    // Tipi di terreno
    public static final int GRASS = 0;
    public static final int GRASS_ALT = 1;
    public static final int WATER = 2;

    // Matrici principali
    public static final Integer[][] MAP = new Integer[SIZE][SIZE];
    public static final Integer[][] OBJECTS = new Integer[SIZE][SIZE];

    public static MatrixManager<Integer> gameMap;

    // Varianti grafiche
    public static final int[][] grassVariant = new int[SIZE][SIZE];
    public static BufferedImage[] grassTiles = new BufferedImage[64];
    public static BufferedImage[] objectImages = new BufferedImage[50];

    // Props (coltivazioni ecc.)
    public static List<PropPlant> propPlants = new ArrayList<>();

    // Animazioni
    public static AnimatedObject waterAnim;
    public static BufferedImage fertilizedGrassTile;

    // ============================================================
    // BLOCCO STATICO DI INIZIALIZZAZIONE
    // ============================================================
    static {

        boolean isMapLoaded = false;
        SaveData data = null;

        File file = new File("Saves/save.json");

        // ------------------------------------------------------------
        // CARICO DA JSON SE ESISTE
        // ------------------------------------------------------------
        if (file.exists()) {
            try {
                System.out.println("Carico mappa da save.json...");

                data = new SaveManager().load(file);

                // Carico la mappa
                for (int y = 0; y < SIZE; y++) {
                    for (int x = 0; x < SIZE; x++) {
                        MAP[y][x] = data.map[y][x];
                    }
                }

                // Carico oggetti
                initObj(data, true);

                // Carico props
                propPlants.clear();
                for (PropData pd : data.props) {
                    PropPlant plant = pd.deserialize();
                    if (plant == null) throw new IllegalStateException("Prop deserializzata nulla");
                    propPlants.add(plant);
                }

                initialize();
                resetVariants();
                applyFertilizedGrass();

                isMapLoaded = true;
                System.out.println("Mappa caricata con successo.");

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // ------------------------------------------------------------
        // SE NON ESISTE JSON → GENERO MAPPA NUOVA
        // ------------------------------------------------------------
        if (!isMapLoaded && !file.exists()) {
            try {
                initialize();

                Random r = new Random();

                // Base: tutta terra brulla
                for (int y = 0; y < SIZE; y++) {
                    for (int x = 0; x < SIZE; x++) {
                        MAP[y][x] = GRASS;
                        grassVariant[y][x] = r.nextInt(10, 64);
                    }
                }

                // Cluster erba e laghi
                generateGrassClusters();
                generateLakeClusters();

                resetVariants();
                applyFertilizedGrass();

                // Oggetti generati automaticamente
                initObj(null, false);

            } catch (Exception e) {
                throw new ExceptionInInitializerError(e);
            }
        }

        if (!isMapLoaded && file.exists()) {
            throw new ExceptionInInitializerError("Salvataggio presente ma non caricabile: " + file);
        }

        gameMap = new MatrixManager<>(MAP);
    }

    // ============================================================
    // METODI
    // ============================================================

    /**
     * initObj
     *
     * @param data SaveData se esiste un JSON
     * @param isMapLoaded true se la mappa è caricata da JSON
     *
     * Inizializza la matrice OBJECTS[][]
     * - Se esiste un save → carica gli oggetti dal JSON
     * - Se la mappa è nuova → genera rocce, cespugli e foreste
     */
    public static void initObj(SaveData data, boolean isMapLoaded) {

        // Caricamento da JSON
        if (isMapLoaded && data != null && data.objects != null) {

            for (int y = 0; y < SIZE; y++) {
                for (int x = 0; x < SIZE; x++) {

                    if (y < data.objects.length && x < data.objects[y].length) {
                        OBJECTS[y][x] = data.objects[y][x];
                    } else {
                        OBJECTS[y][x] = 0;
                    }
                }
            }

            System.out.println("Oggetti caricati dal save.");
            return;
        }

        // Mappa nuova → inizializzo a 0
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                OBJECTS[y][x] = 0;
            }
        }

        System.out.println("Oggetti inizializzati (mappa nuova).");

        // Generazione oggetti base
        generateDefaultObjects();
        generateTreeClusters();
    }

    /**
     * generateDefaultObjects
     *
     * Genera rocce e cespugli casuali sulla mappa nuova.
     */
    private static void generateDefaultObjects() {
        Random r = new Random();

        int numRocks = SIZE * 3;
        int numBushes = SIZE * 4;

        // Rocce (id = 1)
        for (int i = 0; i < numRocks; i++) {
            int x = r.nextInt(SIZE);
            int y = r.nextInt(SIZE);

            if (MAP[y][x] != WATER) {
                OBJECTS[y][x] = 1;
            }
        }

        // Cespugli (id = 2)
        for (int i = 0; i < numBushes; i++) {
            int x = r.nextInt(SIZE);
            int y = r.nextInt(SIZE);

            if (MAP[y][x] != WATER && OBJECTS[y][x] == 0) {
                OBJECTS[y][x] = 2;
            }
        }

        System.out.println("Generate rocce e cespugli.");
    }

    /**
     * placeObject2x2
     *
     * @param x tile X
     * @param y tile Y
     * @param id ID dell'oggetto (es: 3 per albero)
     *
     * Piazza un oggetto 2x2 nella matrice OBJECTS se lo spazio è libero.
     */
    private static void placeObject2x2(int x, int y, int id) {

        if (x < 0 || y < 0 || x + 1 >= SIZE || y + 1 >= SIZE)
            return;

        if (OBJECTS[y][x] != 0) return;
        if (OBJECTS[y][x+1] != 0) return;
        if (OBJECTS[y+1][x] != 0) return;
        if (OBJECTS[y+1][x+1] != 0) return;

        if (MAP[y][x] == WATER) return;
        if (MAP[y][x+1] == WATER) return;
        if (MAP[y+1][x] == WATER) return;
        if (MAP[y+1][x+1] == WATER) return;

        OBJECTS[y][x] = id;
        OBJECTS[y][x+1] = id;
        OBJECTS[y+1][x] = id;
        OBJECTS[y+1][x+1] = id;
    }

    /**
     * generateTreeClusters
     *
     * Genera piccoli cluster di alberi 2x2 (foreste).
     * Meno frequenti rispetto a erba e laghi.
     */
    private static void generateTreeClusters() {

        Random r = new Random();

        int clusters = SIZE / 10;      // foreste rare
        double clusterSize = SIZE * 1.3 ;

        for (int c = 0; c < clusters; c++) {

            int x = r.nextInt(SIZE);
            int y = r.nextInt(SIZE);

            for (int i = 0; i < clusterSize; i++) {

                placeObject2x2(x, y, 3); // ID 3 = albero

                switch (r.nextInt(4)) {
                    case 0 -> y = Math.max(0, y - 1);
                    case 1 -> y = Math.min(SIZE - 2, y + 1);
                    case 2 -> x = Math.max(0, x - 1);
                    case 3 -> x = Math.min(SIZE - 2, x + 1);
                }
            }
        }

        System.out.println("Generate foreste (alberi 2x2).");
    }

    /**
     * resetVariants
     *
     * Reimposta le varianti grafiche dei tile in base al tipo di terreno.
     */
    private static void resetVariants() {
        Random r = new Random();

        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {

                if (MAP[y][x] == GRASS) {
                    grassVariant[y][x] = r.nextInt(10, 64);
                }

                if (MAP[y][x] == GRASS_ALT) {
                    grassVariant[y][x] = 1;
                }
            }
        }
    }

    /**
     * isNearWater
     *
     * @param x coordinata X
     * @param y coordinata Y
     * @return true se il tile è vicino all'acqua
     *
     * Controlla i tile adiacenti per verificare la presenza di acqua.
     */
    private static boolean isNearWater(int x, int y) {
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {

                int nx = x + dx;
                int ny = y + dy;

                if (nx < 0 || ny < 0 || nx >= SIZE || ny >= SIZE)
                    continue;

                if (MAP[ny][nx] == WATER)
                    return true;
            }
        }
        return false;
    }

    /**
     * applyFertilizedGrass
     *
     * Applica la variante "fertilized" ai tile GRASS_ALT vicini all'acqua.
     */
    private static void applyFertilizedGrass() {
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {

                if (MAP[y][x] == GRASS_ALT) {

                    if (isNearWater(x, y)) {
                        grassVariant[y][x] = 0;
                    } else {
                        grassVariant[y][x] = 1;
                    }
                }
            }
        }
    }

    /**
     * generateGrassClusters
     *
     * Genera cluster di erba verde proporzionali alla dimensione della mappa.
     */
    private static void generateGrassClusters() {
        Random r = new Random();

        int clusters = SIZE / 3;
        int clusterSize = SIZE * 3;

        for (int c = 0; c < clusters; c++) {

            int x = r.nextInt(SIZE);
            int y = r.nextInt(SIZE);

            for (int i = 0; i < clusterSize; i++) {

                MAP[y][x] = GRASS_ALT;

                switch (r.nextInt(4)) {
                    case 0 -> y = Math.max(0, y - 1);
                    case 1 -> y = Math.min(SIZE - 1, y + 1);
                    case 2 -> x = Math.max(0, x - 1);
                    case 3 -> x = Math.min(SIZE - 1, x + 1);
                }
            }
        }
    }

    /**
     * generateLakeClusters
     *
     * Genera cluster di laghi proporzionali alla dimensione della mappa.
     */
    private static void generateLakeClusters() {
        Random r = new Random();

        int lakes = SIZE / 8;
        int lakeSize = SIZE * 2;

        for (int c = 0; c < lakes; c++) {

            int x = r.nextInt(SIZE);
            int y = r.nextInt(SIZE);

            for (int i = 0; i < lakeSize; i++) {

                MAP[y][x] = WATER;

                switch (r.nextInt(6)) {
                    case 0, 1 -> y = Math.max(0, y - 1);
                    case 2, 3 -> y = Math.min(SIZE - 1, y + 1);
                    case 4 -> x = Math.max(0, x - 1);
                    case 5 -> x = Math.min(SIZE - 1, x + 1);
                }
            }
        }
    }

    /**
     * initialize
     *
     * Carica tutte le risorse grafiche (tile, oggetti, animazioni).
     */
    private static void initialize() throws Exception {

        waterAnim = new AnimatedObject(
                "Wata",
                8,
                "/sprites/obj/water/",
                "png",
                150
        );

        // Varianti terra brulla
        for (int i = 10; i < 64; i++) {
            grassTiles[i] = ImageIO.read(
                    Objects.requireNonNull(
                            TileMap.class.getResource("/sprites/tiles/FieldsTile_" + i + ".png")
                    )
            );
        }

        // Erba verde
        grassTiles[1] = ImageIO.read(
                Objects.requireNonNull(
                        TileMap.class.getResource("/sprites/tiles/grass.png")
                )
        );

        // Fertilized grass
        fertilizedGrassTile = ImageIO.read(
                Objects.requireNonNull(
                        TileMap.class.getResource("/sprites/tiles/fertilizedGrass.png")
                )
        );
        grassTiles[0] = fertilizedGrassTile;

        // Oggetti (1..21)
        for (int i = 1; i < 22; i++) {
            String path = "/sprites/obj/" + i + ".png";
            var url = TileMap.class.getResource(path);

            if (url != null) {
                objectImages[i] = ImageIO.read(url);
            }
        }

        // Albero 2x2 (ID = 3)
        objectImages[3] = ImageIO.read(
                Objects.requireNonNull(
                        TileMap.class.getResource("/sprites/obj/tree.png")
                )
        );
    }

    /**
     * isTopLeftOf2x2
     *
     * @param x tile X
     * @param y tile Y
     * @param id ID dell'oggetto
     *
     * @return true se (x,y) è l'angolo in alto a sinistra di un oggetto 2x2
     */
    public static boolean isTopLeftOf2x2(int x, int y, int id) {

        if (x + 1 >= SIZE || y + 1 >= SIZE)
            return false;

        return OBJECTS[y][x] == id &&
                OBJECTS[y][x+1] == id &&
                OBJECTS[y+1][x] == id &&
                OBJECTS[y+1][x+1] == id;
    }

}
