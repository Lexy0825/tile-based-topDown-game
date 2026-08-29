package game;


import java.awt.*;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import game.animal.*;
import game.props.PropPlant;
import logicalUtils.AnimalData;
import logicalUtils.PropData;
import logicalUtils.SaveData;
import logicalUtils.Window;
import logicalUtils.SaveManager;

import javax.imageio.ImageIO;

public class Game extends Canvas implements Runnable {

    private boolean running = false;
    private Thread thread;

    public static Game instance;

    public static final int WIDTH = 1000, HEIGHT = 1000;

    public Player player;
    private BufferedImage invIcon;
    public Input input;

    private double cameraX = 0;
    private double cameraY = 0;

    // ============================
    // STAGIONI
    // ============================
    private long lastSeasonChange = System.currentTimeMillis();
    private long seasonDuration = 30000; // 30 secondi

    private static final char[] possibleSeason = {'P', 'S', 'A', 'W'};
    private int seasonIndex = 1; // Summer
    public static char currentSeason = 'S';

    //lista Animal
    private ArrayList<Animal> animals = new ArrayList<>();


    public Game() throws Exception {

        instance = this;

        input = new Input();
        addKeyListener(input);

        SaveData data = null;
        SaveManager saveManager = new SaveManager();

        // ============================
        // CARICAMENTO SAVE
        // ============================
        try {
            File json = new File("Saves/save.json");
            data = saveManager.load(json);
            if (data != null) {
                player = new Player(data.playerX, data.playerY);
                System.out.println("Player caricato dal JSON");
            } else {
                player = new Player(3, 3);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Impossibile caricare il salvataggio.", e);
        }

        // CARICAMENTO ANIMALI
        animals = new ArrayList<>();

        if (data != null && data.animals != null) {
            for (AnimalData ad : data.animals) {
                Animal a = ad.deserialize();
                if (a == null) throw new IllegalStateException("Animale deserializzato nullo");
                animals.add(a);
            }
        }

        // Se non ci sono animali salvati → crea animali iniziali
        if (animals.isEmpty()) {
            int MAP_W = TileMap.SIZE;
            int MAP_H = TileMap.SIZE;

            Random random = new Random();
            int attempts = 0;
            while (animals.size() < 50 && attempts++ < 5000) {
                int tx = random.nextInt(MAP_W);
                int ty = random.nextInt(MAP_H);
                if (!isAnimalSpawnValid(tx, ty)) continue;
                if (iEven(animals.size())) animals.add(new Chicken(tx, ty));
                else animals.add(new Cow(tx, ty));
            }
        }


        private boolean isAnimalSpawnValid(int x, int y) {
        if (TileMap.MAP[y][x] == TileMap.WATER || TileMap.OBJECTS[y][x] != 0) return false;
        for (Animal animal : animals) {
            if (Math.abs(animal.getTileX() - x) < 1 && Math.abs(animal.getTileY() - y) < 1) return false;
        }
        return true;
    }

    private boolean iEven(int value) {
        return value % 2 == 0;
    }

    // ============================
    // CREAZIONE FINESTRA
        // ============================
        new Window("Game", this);

        // Icona HUD
        try {
            invIcon = ImageIO.read(
                    Objects.requireNonNull(getClass().getResource("/sprites/player/down/player2.png"))
            );
        } catch (Exception e) {
            e.printStackTrace();
        }

        // ============================
        // SALVATAGGIO AUTOMATICO
        // ============================
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {

            SaveData saveData = new SaveData();

            if (player == null) return;

            saveData.playerX = player.getTileX();
            saveData.playerY = player.getTileY();

            saveData.map = TileMap.MAP;
            saveData.objects = TileMap.OBJECTS;

            // Props
            List<PropData> list = new ArrayList<>();
            for (PropPlant p : TileMap.propPlants) {
                list.add(p.serialize());
            }
            saveData.props = list;

            // Animals
            saveData.animals = new ArrayList<>();
            for (Animal a : animals) {
                saveData.animals.add(new AnimalData(a));
            }

            saveData.saveVersion = SaveManager.CURRENT_VERSION;
            try {
                saveManager.save(new File("Saves/save.json"), saveData);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }));
    }

    // ============================
    // AVVIO THREAD
    // ============================
    public synchronized void start() {
        running = true;
        thread = new Thread(this);
        thread.start();
    }

    // ============================
    // UPDATE LOGICO
    // ============================
    private void update() {

        long now = System.currentTimeMillis();

        player.update(input);
        TileMap.waterAnim.update();

        cameraX = player.xT - WIDTH / 2.0;
        cameraY = player.yT - HEIGHT / 2.0;

        cameraX = Math.max(0, Math.min(cameraX, TileMap.SIZE * TileMap.TILE_SIZE - WIDTH));
        cameraY = Math.max(0, Math.min(cameraY, TileMap.SIZE * TileMap.TILE_SIZE - HEIGHT));

        // ANIMALI
        for (Animal a : animals) {
            a.update();
        }

        // PROP
        for (PropPlant p : TileMap.propPlants) {
            p.update(now);
        }

        updateSeason();
    }


    // ============================
    // GAME LOOP
    // ============================
    @Override
    public void run() {

        requestFocus();

        double fps = 60.0;
        double nsPerFrame = 1_000_000_000 / fps;

        long lastTime = System.nanoTime();
        double delta = 0;

        while (running) {

            long now = System.nanoTime();
            delta += (now - lastTime) / nsPerFrame;
            lastTime = now;

            while (delta >= 1) {
                update();
                delta--;
            }

            render();
        }
    }

    // ============================
    // STAGIONI
    // ============================
    private void updateSeason() {
        long now = System.currentTimeMillis();

        if (now - lastSeasonChange > seasonDuration) {

            seasonIndex = (seasonIndex + 1) % 4;
            currentSeason = possibleSeason[seasonIndex];

            System.out.println(">>> Season changed to: " + currentSeason);

            lastSeasonChange = now;
        }
    }

    // ============================
    //  Setter icona inventario
    // ============================
    public void setInvIcon(BufferedImage img) {
        this.invIcon = img;
    }

    // ============================
    // RENDER
    // ============================
    private void render() {

        BufferStrategy bs = getBufferStrategy();

        if (bs == null) {
            createBufferStrategy(2);
            return;
        }

        Graphics2D g = (Graphics2D) bs.getDrawGraphics();

        g.setColor(Color.BLACK);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        int tilesX = WIDTH / TileMap.TILE_SIZE + 2;
        int tilesY = HEIGHT / TileMap.TILE_SIZE + 2;

        int startX = (int) (cameraX / TileMap.TILE_SIZE);
        int startY = (int) (cameraY / TileMap.TILE_SIZE);

        int endX = Math.min(startX + tilesX, TileMap.SIZE);
        int endY = Math.min(startY + tilesY, TileMap.SIZE);

        // MAPPA
        for (int y = startY; y < endY; y++) {
            for (int x = startX; x < endX; x++) {

                Integer tile = TileMap.MAP[y][x];

                int px = x * TileMap.TILE_SIZE;
                int py = y * TileMap.TILE_SIZE;

                if (tile == TileMap.GRASS) {
                    int variant = TileMap.grassVariant[y][x];
                    g.drawImage(TileMap.grassTiles[variant],
                            px - (int) cameraX,
                            py - (int) cameraY,
                            TileMap.TILE_SIZE,
                            TileMap.TILE_SIZE,
                            null);

                } else if (tile == TileMap.GRASS_ALT) {
                    int variant = TileMap.grassVariant[y][x];
                    g.drawImage(TileMap.grassTiles[variant],
                            px - (int) cameraX,
                            py - (int) cameraY,
                            TileMap.TILE_SIZE,
                            TileMap.TILE_SIZE,
                            null);

                } else if (tile == TileMap.WATER) {
                    g.drawImage(TileMap.waterAnim.getCurrentFrame(),
                            px - (int) cameraX,
                            py - (int) cameraY,
                            TileMap.TILE_SIZE,
                            TileMap.TILE_SIZE,
                            null);
                }
            }
        }

        // OGGETTI SOTTO IL PLAYER
        for (int y = startY; y < endY; y++) {
            for (int x = startX; x < endX; x++) {

                int obj = TileMap.OBJECTS[y][x];

                if (obj != 0 && obj != 3) { // tutto tranne alberi
                    int px = x * TileMap.TILE_SIZE - (int) cameraX;
                    int py = y * TileMap.TILE_SIZE - (int) cameraY;

                    g.drawImage(
                            TileMap.objectImages[obj],
                            px,
                            py,
                            TileMap.TILE_SIZE,
                            TileMap.TILE_SIZE,
                            null
                    );
                }
            }
        }


        // PROP
        for (PropPlant p : TileMap.propPlants) {
            int px = (int) (p.getTileX() * TileMap.TILE_SIZE - cameraX);
            int py = (int) (p.getTileY() * TileMap.TILE_SIZE - cameraY);
            p.render(g, px, py);
        }

        for (Animal a : animals) {
            a.render(g, cameraX, cameraY);
        }


        // PLAYER
        player.render(g, cameraX, cameraY);

        // ALBERI SOPRA IL PLAYER
        for (int y = Math.max(0, startY - 1); y < Math.min(TileMap.SIZE, endY + 1); y++) {
            for (int x = Math.max(0, startX - 1); x < Math.min(TileMap.SIZE, endX + 1); x++) {

                int obj = TileMap.OBJECTS[y][x];

                if (obj == 3 && TileMap.isTopLeftOf2x2(x, y, 3)) {

                    int px = x * TileMap.TILE_SIZE - (int) cameraX;
                    int py = y * TileMap.TILE_SIZE - (int) cameraY;

                    g.drawImage(
                            TileMap.objectImages[3],
                            px,
                            py,
                            TileMap.TILE_SIZE * 2,
                            TileMap.TILE_SIZE * 2,
                            null
                    );
                }
            }
        }


        // INV ICONA IN ALTO A DESTRA
        int screenW = getWidth();
        int screenH = getHeight();

        int iconSize = 48;
        int margin = 20;

        int iconX = screenW - iconSize - margin;
        int iconY = margin;

        if (invIcon != null) {
            g.drawImage(invIcon, iconX, iconY, iconSize, iconSize, null);
        }



        g.dispose();
        bs.show();
    }
}
