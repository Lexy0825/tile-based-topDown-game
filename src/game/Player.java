package game;

import game.props.Carrot;
import game.props.Corn;
import game.props.PropPlant;
import game.props.Root;
import logicalUtils.AnimatedObject;

import java.awt.*;

public class Player {

    public static AnimatedObject playerLeft;
    public static AnimatedObject playerRight;
    public static AnimatedObject playerUp;
    public static AnimatedObject playerDown;
    public static AnimatedObject playerStand;

    PropPlant[] invBar = new PropPlant[3];
    private int selectedSlot = 0;

    private AnimatedObject currentAnim;

    static {
        try {
            playerStand = new AnimatedObject("player", 4, "/sprites/player/stand/", "png", 150);
            playerLeft  = new AnimatedObject("player", 4, "/sprites/player/left/",  "png", 150);
            playerRight = new AnimatedObject("player", 4, "/sprites/player/right/", "png", 150);
            playerUp    = new AnimatedObject("player", 4, "/sprites/player/up/",    "png", 150);
            playerDown  = new AnimatedObject("player", 4, "/sprites/player/down/",  "png", 150);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    double xT, yT;
    double speed = 3;

    public Player(int tileX, int tileY) {
        setTilePosition(tileX, tileY);
        currentAnim = playerDown;

        invBar[0] = new Carrot(-1, -1);
        invBar[1] = new Root(-1, -1);
        invBar[2] = new Corn(-1, -1);
    }

    public Player() {
        currentAnim = playerStand;

        invBar[0] = new Carrot(-1, -1);
        invBar[1] = new Root(-1, -1);
        invBar[2] = new Corn(-1, -1);
    }

    public void update(Input input) {

        boolean moving = false;

        // Movimento validato asse per asse: se una direzione è bloccata (acqua,
        // oggetto o bordo), l'altra procede comunque → scivolamento lungo gli
        // ostacoli. Le diagonali restano possibili (entrambi gli assi liberi).
        if (input.left || input.right) {
            double newX = xT + (input.right ? speed : -speed);
            if (isPositionWalkable(newX, yT)) {
                xT = newX;
                moving = true;
            }
        }

        if (input.up || input.down) {
            double newY = yT + (input.down ? speed : -speed);
            if (isPositionWalkable(xT, newY)) {
                yT = newY;
                moving = true;
            }
        }

        if (input.up) currentAnim = playerUp;
        else if (input.down) currentAnim = playerDown;
        else if (input.left) currentAnim = playerLeft;
        else if (input.right) currentAnim = playerRight;

        if (input.key1) selectedSlot = 0;
        if (input.key2) selectedSlot = 1;
        if (input.key3) selectedSlot = 2;

        if (input.placePressed) {
            placeProp(invBar[selectedSlot]);
            input.placePressed = false;
        }

        if (moving) currentAnim.update();
        else {
            currentAnim = playerStand;
            currentAnim.update();
        }

        Game.instance.setInvIcon(invBar[selectedSlot].getIcon());
    }

    public void placeProp(PropPlant propPlant) {

        if (this.getCurrentTileType() != propPlant.getTypeOfTerrian())
            return;

        int tx = this.getTileX();
        int ty = this.getTileY();

        if (isPropHere(tx, ty)) return;

        PropPlant newPropPlant;

        if (propPlant instanceof Carrot) newPropPlant = new Carrot(tx, ty);
        else if (propPlant instanceof Root) newPropPlant = new Root(tx, ty);
        else if (propPlant instanceof Corn) newPropPlant = new Corn(tx, ty);
        else return;

        //newProp.setWaterLevel(1);
        TileMap.propPlants.add(newPropPlant);
    }

    public void render(Graphics2D g, double cameraX, double cameraY) {
        g.drawImage(
                currentAnim.getCurrentFrame(),
                (int)(xT - cameraX),
                (int)(yT - cameraY),
                TileMap.TILE_SIZE * 2,
                TileMap.TILE_SIZE * 2,
                null
        );
    }

    /**
     * Convenzione: xT/yT è l'angolo in alto a sinistra dello sprite 2x2.
     * Il tile di riferimento per collisione, piantagione e salvataggio è quello
     * spostato di un tile in basso a destra, cioè il tile sotto il centro del
     * player (punto dei "piedi"). Lo stesso offset è usato da isPositionWalkable,
     * così movimento, piantagione e salvataggio restano coerenti.
     */
    public int getTileX() {
        return (int)(xT + TileMap.TILE_SIZE) / TileMap.TILE_SIZE;
    }

    public int getTileY() {
        return (int)(yT + TileMap.TILE_SIZE) / TileMap.TILE_SIZE;
    }

    public void setTilePosition(int tileX, int tileY) {
        this.xT = tileX * TileMap.TILE_SIZE;
        this.yT = tileY * TileMap.TILE_SIZE;
    }

    public int getCurrentTileType() {
        int cx = getTileX();
        int cy = getTileY();
        if (cx < 0 || cy < 0 || cx >= TileMap.SIZE || cy >= TileMap.SIZE) return -1;
        return TileMap.MAP[cy][cx];
    }

    private boolean isPositionWalkable(double x, double y) {
        int tileX = (int) Math.floor((x + TileMap.TILE_SIZE) / TileMap.TILE_SIZE);
        int tileY = (int) Math.floor((y + TileMap.TILE_SIZE) / TileMap.TILE_SIZE);
        if (tileX < 0 || tileY < 0 || tileX >= TileMap.SIZE || tileY >= TileMap.SIZE) return false;
        return TileMap.MAP[tileY][tileX] != TileMap.WATER && TileMap.OBJECTS[tileY][tileX] == 0;
    }

    private boolean isPropHere(int tx, int ty) {
        for (PropPlant p : TileMap.propPlants) {
            if (p.getTileX() == tx && p.getTileY() == ty) return true;
        }
        return false;
    }
}
