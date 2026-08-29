package game.animal;

import game.Game;
import game.TileMap;
import logicalUtils.AnimatedObject;

import java.awt.*;
import java.util.Random;

public abstract class Animal {

    protected Random rnd = new Random();

    // Posizione in TILE
    protected double TileX;
    protected double TileY;

    // Direzione di movimento (-1, 0, 1)
    protected int dirX = 0;
    protected int dirY = 0;

    // Stati
    protected boolean haveFear = false;
    protected boolean isResting = false;
    protected boolean canSwim = false;
    protected boolean isMoving = false;

    // Parametri
    protected double movementSpeed = 0.05;   // 0.05 tile per update (lento e realistico)
    protected double fearSpeed = 0.12;       // velocità quando ha paura
    protected int size = TileMap.TILE_SIZE;  // dimensione sprite
    protected long lastMoveChange = 0;
    protected long movementInterval = 1500;
    protected long movementEndTime = 0;

    // Animazione (passata dalla sottoclasse)
    protected AnimatedObject animMovement;

    // Costruttore corretto
    public Animal(int tileX, int tileY, AnimatedObject animMovement) {
        this.TileX = tileX;
        this.TileY = tileY;
        this.animMovement = animMovement;
        chooseNewDirection();
    }

    // ============================================================
    // 1. CONTROLLA SE IL PLAYER È VICINO
    // ============================================================
    protected boolean isPlayerNearby() {

        int radiusTiles = 3;

        int px = Game.instance.player.getTileX();
        int py = Game.instance.player.getTileY();

        return Math.abs(px - TileX) <= radiusTiles &&
                Math.abs(py - TileY) <= radiusTiles;
    }


    // ============================================================
    // 4. LOGICA DI MOVIMENTO COMUNE
    // ============================================================
    private void moveInternal(double speed) {

        double nx = TileX + dirX * speed;
        double ny = TileY + dirY * speed;

        // Controllo di collisione sul footprint reale dello sprite (dimensione
        // size x size), non su un singolo punto arrotondato: ogni tile coperto
        // dal corpo dell'animale deve essere camminabile.
        if (canWalkFootprint(nx, ny)) {
            TileX = nx;
            TileY = ny;
        }

        isMoving = (dirX != 0 || dirY != 0);
    }


    protected void moveNormal() {
        moveInternal(movementSpeed);
    }

    protected void moveFast() {
        moveInternal(fearSpeed);
    }


    // ============================================================
    // 5. CAMBIA DIREZIONE RANDOM
    // ============================================================
    protected void chooseEscapeDirection() {
        int px = Game.instance.player.getTileX();
        int py = Game.instance.player.getTileY();
        dirX = Integer.compare((int) Math.floor(TileX), px);
        dirY = Integer.compare((int) Math.floor(TileY), py);
        if (dirX == 0 && dirY == 0) chooseNewDirection();
    }

    protected void chooseNewDirection() {

        int d = rnd.nextInt(9);

        switch (d) {
            case 0: dirX = 0;  dirY = 0;  break;
            case 1: dirX = 1;  dirY = 0;  break;
            case 2: dirX = -1; dirY = 0;  break;
            case 3: dirX = 0;  dirY = 1;  break;
            case 4: dirX = 0;  dirY = -1; break;
            case 5: dirX = 1;  dirY = 1;  break;
            case 6: dirX = -1; dirY = 1; break;
            case 7: dirX = 1;  dirY = -1; break;
            case 8: dirX = -1; dirY = -1; break;
        }

        movementEndTime = System.currentTimeMillis() + (rnd.nextInt(3000) + 1000);
    }

    // ============================================================
    // 6. PUÒ CAMMINARE SU QUESTO TILE?
    // ============================================================
    protected boolean canWalk(int nx, int ny) {

        if (nx < 0 || ny < 0 || nx >= TileMap.SIZE || ny >= TileMap.SIZE)
            return false;

        int tile = TileMap.MAP[ny][nx];

        if (tile == TileMap.WATER && !canSwim)
            return false;

        if (TileMap.OBJECTS[ny][nx] != 0)
            return false;

        return true;
    }

    /**
     * Verifica che TUTTE le celle coperte dallo sprite dell'animale (larghezza
     * e altezza {@code size}) nella futura posizione pitata (nx, ny in tile)
     * siano camminabili. Impedisce di finire con metà del corpo in acqua o su
     * un ostacolo. nx/ny sono il riferimento in alto a sinistra dello sprite.
     */
    protected boolean canWalkFootprint(double nx, double ny) {

        int pixelX = (int) (nx * TileMap.TILE_SIZE);
        int pixelY = (int) (ny * TileMap.TILE_SIZE);

        int xMin = pixelX / TileMap.TILE_SIZE;
        int yMin = pixelY / TileMap.TILE_SIZE;
        int xMax = (pixelX + size - 1) / TileMap.TILE_SIZE;
        int yMax = (pixelY + size - 1) / TileMap.TILE_SIZE;

        for (int y = yMin; y <= yMax; y++) {
            for (int x = xMin; x <= xMax; x++) {
                if (!canWalk(x, y)) {
                    return false;
                }
            }
        }
        return true;
    }

    // ============================================================
    // 7. UPDATE COMPLETO
    // ============================================================

    public void update() {

        long now = System.currentTimeMillis();

        // 1) Aggiorna animazione
        if (animMovement != null)
            animMovement.update();

        // 2) Paura del player
        haveFear = isPlayerNearby();
        if (haveFear) {
            chooseEscapeDirection();
        } else if (now - lastMoveChange > movementInterval || now > movementEndTime) {
            lastMoveChange = now;
            chooseNewDirection();
        }

        // 3) Movimento
        if (haveFear) moveFast();
        else moveNormal();
    }

    public void setSize(int size) {
        this.size = size;
    }

    public void setTilePosition(double tileX, double tileY) {
        this.TileX = tileX;
        this.TileY = tileY;
    }

    public void setMovementSpeed(double movementSpeed) {
        this.movementSpeed = movementSpeed;
    }

    public void setFearSpeed(double fearSpeed) {
        this.fearSpeed = fearSpeed;
    }

    public void setCanSwim(boolean canSwim) {
        this.canSwim = canSwim;
    }

    public void setHaveFear(boolean haveFear) {
        this.haveFear = haveFear;
    }

    public void setResting(boolean resting) {
        this.isResting = resting;
    }

    public void setMoving(boolean moving) {
        this.isMoving = moving;
    }


    public void render(Graphics2D g, double cameraX, double cameraY) {

        int px = (int)(TileX * TileMap.TILE_SIZE - cameraX);
        int py = (int)(TileY * TileMap.TILE_SIZE - cameraY);

        g.drawImage(
                animMovement.getCurrentFrame(),
                px,
                py,
                size,
                size,
                null
        );
    }

    // Getter
    public double getTileX() {
        return TileX;
    }

    public double getTileY() {
        return TileY;
    }

    public boolean isHaveFear() {
        return haveFear;
    }

    public boolean isResting() {
        return isResting;
    }

    public boolean isCanSwim() {
        return canSwim;
    }

    public boolean isMoving() {
        return isMoving;
    }

    public double getMovementSpeed() {
        return movementSpeed;
    }

    public double getFearSpeed() {
        return fearSpeed;
    }

    public int getSize() {
        return size;
    }
}
