package game;

import java.awt.*;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

import game.animal.*;
import game.props.PropPlant;
import logicalUtils.AnimalData;
import logicalUtils.PropData;
import logicalUtils.SaveData;
import logicalUtils.SaveManager;
import logicalUtils.Window;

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
    private long lastSeasonChange = System.currentTimeMillis();
    private long seasonDuration = 30000;
    private static final char[] possibleSeason = {'P', 'S', 'A', 'W'};
    private int seasonIndex = 1;
    public static char currentSeason = 'S';
    private ArrayList<Animal> animals = new ArrayList<>();

    public Game() throws Exception {
        instance = this;
        input = new Input();
        addKeyListener(input);
        SaveManager saveManager = new SaveManager();
        SaveData data;
        try {
            data = saveManager.load(new File("Saves/save.json"));
            // Lo stesso SaveData validato alimenta anche la mappa: mappa,
            // oggetti e props sono caricati qui (non ri-letto in TileMap).
            TileMap.loadOrGenerate(data);
            if (data != null) {
                player = new Player(data.playerX, data.playerY);
                System.out.println("Player caricato dal JSON");
            } else {
                player = new Player(3, 3);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Impossibile caricare il salvataggio.", e);
        }

        if (data != null && data.animals != null) {
            for (AnimalData ad : data.animals) {
                Animal animal = ad.deserialize();
                if (animal == null) throw new IllegalStateException("Animale deserializzato nullo");
                animals.add(animal);
            }
        }
        if (animals.isEmpty()) spawnInitialAnimals();

        new Window("Game", this);
        try {
            invIcon = ImageIO.read(Objects.requireNonNull(
                    getClass().getResource("/sprites/player/down/player2.png")));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (player == null) return;
            SaveData saveData = new SaveData();
            saveData.saveVersion = SaveManager.CURRENT_VERSION;
            saveData.playerX = player.getTileX();
            saveData.playerY = player.getTileY();
            saveData.map = TileMap.MAP;
            saveData.objects = TileMap.OBJECTS;
            List<PropData> props = new ArrayList<>();
            for (PropPlant prop : TileMap.propPlants) props.add(prop.serialize());
            saveData.props = props;
            saveData.animals = new ArrayList<>();
            for (Animal animal : animals) saveData.animals.add(new AnimalData(animal));
            try {
                saveManager.save(new File("Saves/save.json"), saveData);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }));
    }

    private void spawnInitialAnimals() throws Exception {
        Random random = new Random();
        int attempts = 0;
        while (animals.size() < 50 && attempts++ < 5000) {
            int x = random.nextInt(TileMap.SIZE);
            int y = random.nextInt(TileMap.SIZE);
            if (!isAnimalSpawnValid(x, y)) continue;
            if (animals.size() % 2 == 0) animals.add(new Chicken(x, y));
            else animals.add(new Cow(x, y));
        }
    }

    private boolean isAnimalSpawnValid(int x, int y) {
        if (TileMap.MAP[y][x] == TileMap.WATER || TileMap.OBJECTS[y][x] != 0) return false;
        for (Animal animal : animals) {
            if (Math.abs(animal.getTileX() - x) < 1 && Math.abs(animal.getTileY() - y) < 1) return false;
        }
        return true;
    }

    public synchronized void start() {
        if (running) return;
        running = true;
        thread = new Thread(this, "game-loop");
        thread.start();
    }

    public synchronized void stop() {
        running = false;
        if (thread != null) thread.interrupt();
    }

    private void update() {
        long now = System.currentTimeMillis();
        player.update(input);
        TileMap.waterAnim.update();
        cameraX = Math.max(0, Math.min(player.xT - WIDTH / 2.0, TileMap.SIZE * TileMap.TILE_SIZE - WIDTH));
        cameraY = Math.max(0, Math.min(player.yT - HEIGHT / 2.0, TileMap.SIZE * TileMap.TILE_SIZE - HEIGHT));
        for (Animal animal : animals) animal.update();
        for (PropPlant prop : TileMap.propPlants) prop.update(now);
        updateSeason();
    }

    @Override
    public void run() {
        requestFocus();
        double nsPerFrame = 1_000_000_000 / 60.0;
        long lastTime = System.nanoTime();
        double delta = 0;
        while (running) {
            long now = System.nanoTime();
            delta += (now - lastTime) / nsPerFrame;
            lastTime = now;
            while (delta >= 1) { update(); delta--; }
            render();
        }
    }

    private void updateSeason() {
        long now = System.currentTimeMillis();
        if (now - lastSeasonChange > seasonDuration) {
            seasonIndex = (seasonIndex + 1) % 4;
            currentSeason = possibleSeason[seasonIndex];
            lastSeasonChange = now;
        }
    }

    public void setInvIcon(BufferedImage img) { this.invIcon = img; }

    private void render() {
        BufferStrategy bs = getBufferStrategy();
        if (bs == null) {
            createBufferStrategy(2);
            return;
        }
        Graphics2D g = (Graphics2D) bs.getDrawGraphics();
        try {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, WIDTH, HEIGHT);
            int tilesX = WIDTH / TileMap.TILE_SIZE + 2;
            int tilesY = HEIGHT / TileMap.TILE_SIZE + 2;
            int startX = Math.max(0, (int) (cameraX / TileMap.TILE_SIZE));
            int startY = Math.max(0, (int) (cameraY / TileMap.TILE_SIZE));
            int endX = Math.min(startX + tilesX, TileMap.SIZE);
            int endY = Math.min(startY + tilesY, TileMap.SIZE);
            for (int y = startY; y < endY; y++) for (int x = startX; x < endX; x++) {
                Integer tile = TileMap.MAP[y][x];
                int px = x * TileMap.TILE_SIZE - (int) cameraX;
                int py = y * TileMap.TILE_SIZE - (int) cameraY;
                if (tile == TileMap.WATER) g.drawImage(TileMap.waterAnim.getCurrentFrame(), px, py, TileMap.TILE_SIZE, TileMap.TILE_SIZE, null);
                else if (tile == TileMap.GRASS || tile == TileMap.GRASS_ALT) {
                    int variant = TileMap.grassVariant[y][x];
                    if (variant >= 0 && variant < TileMap.grassTiles.length) g.drawImage(TileMap.grassTiles[variant], px, py, TileMap.TILE_SIZE, TileMap.TILE_SIZE, null);
                }
            }
            for (int y = startY; y < endY; y++) for (int x = startX; x < endX; x++) {
                int obj = TileMap.OBJECTS[y][x];
                if (obj != 0 && obj != 3 && obj < TileMap.objectImages.length && TileMap.objectImages[obj] != null)
                    g.drawImage(TileMap.objectImages[obj], x * TileMap.TILE_SIZE - (int) cameraX, y * TileMap.TILE_SIZE - (int) cameraY, TileMap.TILE_SIZE, TileMap.TILE_SIZE, null);
            }
            for (PropPlant prop : TileMap.propPlants) prop.render(g, (int) (prop.getTileX() * TileMap.TILE_SIZE - cameraX), (int) (prop.getTileY() * TileMap.TILE_SIZE - cameraY));
            for (Animal animal : animals) animal.render(g, cameraX, cameraY);
            player.render(g, cameraX, cameraY);
            for (int y = Math.max(0, startY - 1); y < Math.min(TileMap.SIZE, endY + 1); y++) for (int x = Math.max(0, startX - 1); x < Math.min(TileMap.SIZE, endX + 1); x++) {
                if (TileMap.OBJECTS[y][x] == 3 && TileMap.isTopLeftOf2x2(x, y, 3))
                    g.drawImage(TileMap.objectImages[3], x * TileMap.TILE_SIZE - (int) cameraX, y * TileMap.TILE_SIZE - (int) cameraY, TileMap.TILE_SIZE * 2, TileMap.TILE_SIZE * 2, null);
            }
            if (invIcon != null) g.drawImage(invIcon, getWidth() - 68, 20, 48, 48, null);
        } finally {
            g.dispose();
        }
        bs.show();
    }
}
