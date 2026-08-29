package tests;

import game.Game;
import game.TileMap;
import game.animal.Animal;
import game.animal.Chicken;
import game.props.PropPlant;
import logicalUtils.AnimalData;
import logicalUtils.PropData;
import logicalUtils.SaveData;
import logicalUtils.SaveManager;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Runner minimale per la logica deterministica, senza finestra grafica.
 *
 * Eseguire da riga di comando con classpath che include src/sprites (risorse)
 * e la dir compilata. Comprende test per: salvataggio, whitelist e crescita.
 */
public class RunTests {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        testSaveValidation();
        testUnknownPropClassRejected();
        testUnknownAnimalClassRejected();
        testAnimalStateRestore();
        testCropGrowthLifecycle();
        testSharedLoad();
        testAnimalFootprintCollision();
        System.out.println("Risultati: " + passed + " superati, " + failed + " falliti");
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ====================================================================
    // CARICAMENTO CONDIVISO Game/TileMap
    // ====================================================================

    private static void testSharedLoad() {
        // file assente → genera mondo nuovo completo
        TileMap.loadOrGenerate(null);
        boolean mapComplete = true;
        for (int y = 0; y < TileMap.SIZE; y++) {
            for (int x = 0; x < TileMap.SIZE; x++) {
                if (TileMap.MAP[y][x] == null || TileMap.OBJECTS[y][x] == null) {
                    mapComplete = false;
                }
            }
        }
        check(mapComplete, "loadOrGenerate(null) genera una mappa completa");

        // SaveData validato → applica la mappa e le unità provenienti dal save
        SaveData data = validSave();
        data.map[2][3] = TileMap.WATER;
        TileMap.loadOrGenerate(data);
        check(TileMap.MAP[2][3] == TileMap.WATER, "loadOrGenerate(data) applica la mappa dal save");
        check(TileMap.OBJECTS[2][3] != null && TileMap.OBJECTS[2][3] == 0, "loadOrGenerate(data) inizializza gli oggetti");
        check(TileMap.propPlants != null && TileMap.propPlants.isEmpty(), "loadOrGenerate(data) senza props non crea piante fantasma");
    }

    // ====================================================================
    // HELPER
    // ====================================================================

    private static void check(boolean condition, String message) {
        if (condition) {
            passed++;
        } else {
            failed++;
            System.out.println("FALLITO: " + message);
        }
    }

    private static SaveData validSave() {
        SaveData data = new SaveData();
        data.saveVersion = SaveManager.CURRENT_VERSION;
        data.playerX = 0;
        data.playerY = 0;
        data.map = new Integer[TileMap.SIZE][TileMap.SIZE];
        data.objects = new Integer[TileMap.SIZE][TileMap.SIZE];
        for (int y = 0; y < TileMap.SIZE; y++) {
            for (int x = 0; x < TileMap.SIZE; x++) {
                data.map[y][x] = TileMap.GRASS;
                data.objects[y][x] = 0;
            }
        }
        data.props = new ArrayList<>();
        data.animals = new ArrayList<>();
        return data;
    }

    private static boolean rejected(SaveData data) {
        try {
            new SaveManager().validate(data);
        } catch (IOException e) {
            return true;
        }
        return false;
    }

    // ====================================================================
    // SALVATAGGIO
    // ====================================================================

    private static void testSaveValidation() {
        // Valid
        check(!rejected(validSave()), "il save valido passa la validazione");

        // Null
        check(rejected(null), "salvataggio null viene rifiutato");

        // Versione non supportata
        SaveData wrongVersion = validSave();
        wrongVersion.saveVersion = 99;
        check(rejected(wrongVersion), "versione save non supportata viene rifiutata");

        // Matrice troppo corta
        SaveData shortMap = validSave();
        shortMap.map = new Integer[10][10];
        check(rejected(shortMap), "mappa di dimensioni errate viene rifiutata");

        // Riga null
        SaveData nullRow = validSave();
        nullRow.map[5] = null;
        check(rejected(nullRow), "riga mappa null viene rifiutata");

        // Valore terreno non ammesso
        SaveData badValue = validSave();
        badValue.map[1][1] = 99;
        check(rejected(badValue), "valore terreno non ammesso viene rifiutato");

        // Posizione player fuori mappa
        SaveData badPlayer = validSave();
        badPlayer.playerX = TileMap.SIZE;
        check(rejected(badPlayer), "posizione player fuori mappa viene rifiutata");

        // Props null
        SaveData noProps = validSave();
        noProps.props = null;
        check(rejected(noProps), "props null vengono rifiutate");

        // Animals null
        SaveData noAnimals = validSave();
        noAnimals.animals = null;
        check(rejected(noAnimals), "animals null vengono rifiutati");
    }

    // ====================================================================
    // WHITELIST / FACTORY
    // ====================================================================

    private static void testUnknownPropClassRejected() {
        PropData pd = new PropData();
        pd.className = "unknown.Foo";
        boolean thrown = false;
        try {
            pd.deserialize();
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check(thrown, "tipo prop non supportato viene rifiutato");
    }

    private static void testUnknownAnimalClassRejected() {
        AnimalData ad = new AnimalData();
        ad.className = "unknown.Foo";
        boolean thrown = false;
        try {
            ad.deserialize();
        } catch (Exception e) {
            thrown = true;
        }
        check(thrown, "tipo animale non supportato viene rifiutato");
    }

    // ====================================================================
    // FOOTPRINT DI COLLISIONE A PIÙ TILE
    // ====================================================================

    // Sottoclasse che espone la verifica protetta del footprint per il test.
    private static final class TestChicken extends Chicken {
        TestChicken(int x, int y) throws Exception {
            super(x, y);
        }

        boolean footprint(double nx, double ny) {
            return canWalkFootprint(nx, ny);
        }
    }

    private static void testAnimalFootprintCollision() throws Exception {
        // Zona pulita di input attorno ad (48..54); poi metto acqua in basso-destra.
        for (int y = 46; y <= 56; y++) {
            for (int x = 46; x <= 56; x++) {
                TileMap.MAP[y][x] = TileMap.GRASS;
                TileMap.OBJECTS[y][x] = 0;
            }
        }
        TileMap.MAP[51][51] = TileMap.WATER;

        // size = 48 px → copre due tile: [50..51] x [50..51]
        TestChicken chicken = new TestChicken(50, 50);

        // Footprint a (50,50) tocca il tile acqua [51][51] → bloccato.
        check(!chicken.footprint(50, 50), "footprint blocca il corpo su acqua/ostacolo");

        // Footprint a (49,49) copre [49..50] x [49..50]: tutta erba → libero.
        check(chicken.footprint(49, 49), "footprint su erba libera è camminabile");

        // Ripulisco
        TileMap.MAP[51][51] = TileMap.GRASS;
    }

    // ====================================================================
    // RIPRISTINO STATO ANIMALI
    // ====================================================================

    private static void testAnimalStateRestore() throws Exception {
        Chicken original = new Chicken(5, 7);
        original.setHaveFear(true);
        original.setMoving(true);
        original.setCanSwim(true);
        original.setMovementSpeed(9.9);
        original.setFearSpeed(8.8);
        original.setSize(123);

        AnimalData data = new AnimalData(original);
        Animal restored = data.deserialize();

        check(restored instanceof Chicken, "round-trip mantiene la specie");
        check(restored.getTileX() == 5 && restored.getTileY() == 7, "round-trip mantiene la posizione");
        check(restored.isHaveFear() == data.haveFear, "round-trip ripristina haveFear");
        check(restored.isMoving() == data.isMoving, "round-trip ripristina isMoving");
        check(restored.isCanSwim() == data.canSwim, "round-trip ripristina canSwim");
        check(restored.getMovementSpeed() == data.movementSpeed, "round-trip ripristina movementSpeed");
        check(restored.getFearSpeed() == data.fearSpeed, "round-trip ripristina fearSpeed");
        check(restored.getSize() == data.size, "round-trip ripristina size");
    }

    // ====================================================================
    // CICLO DI CRESCITA (usa il ciclo centralizzato in PropPlant)
    // ====================================================================

    private static void testCropGrowthLifecycle() {
        // Sottoclasse minima che non tocca TileMap, così il test resta
        // determinista e senza dipendere da asset o window.
        PropPlant p = new PropPlant("t", -1, -1, 0, 0, 3, 1, false, true, false) {
            @Override
            public void render(java.awt.Graphics2D g, int px, int py) {
            }
        };

        p.needWather = 1;
        p.waterLevel = 1;
        p.seasons = new char[]{'S', 'A'};
        p.setGrowthInterval(1000);
        p.lastGrowthTime = 0; // punto di partenza determinista

        // Stagione valida: cresce
        Game.currentSeason = 'S';
        p.update(1500);
        check(p.growthStage == 1, "crescita con acqua e stagione valida");

        // Senza acqua: in pausa, non cresce
        p.setWaterLevel(0);
        p.update(2500);
        check(p.growthStage == 1, "senza acqua la crescita è in pausa");

        // Ripristino acqua: riprende
        p.setWaterLevel(1);
        p.update(4000);
        check(p.growthStage == 2, "ripristinando l'acqua la crescita riprende");

        // Fuori stagione: in pausa
        Game.currentSeason = 'W';
        p.update(5000);
        check(p.growthStage == 2, "fuori stagione la crescita è in pausa");

        // Stagione valida di nuovo: continua fino al cap
        Game.currentSeason = 'A';
        p.update(6000);
        check(p.growthStage == 3, "cresce alla stagione successiva");
        p.update(7000);
        check(p.growthStage == 3, "crescita bloccata allo stadio massimo");
    }
}