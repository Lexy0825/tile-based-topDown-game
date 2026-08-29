package game.props;

import game.TileMap;
import logicalUtils.PropData;

import java.awt.image.BufferedImage;

public abstract class PropPlant {

    // Tipo della pianta
    public String type;

    // Tipo di terreno
    private int typeOfTerrian;

    // Posizione
    public int tileX;
    public int tileY;

    // Crescita
    public int growthStage;
    public int maxGrowthStage;
    public long lastGrowthTime;

    // Acqua
    public int waterLevel;
    public int needWather;

    // Comportamento
    public boolean regrowable;
    public boolean sesonable;
    public char[] seasons = new char[2];
    public boolean isDorm;

    protected BufferedImage icon;


    // ============================
    // COSTRUTTORE BASE
    // ============================
    public PropPlant(String type, int tileX, int tileY,
                     int typeOfTerrian,
                     int growthStage, int maxGrowthStage,
                     int waterLevel,
                     boolean regrowable, boolean sesonable, boolean dorm) {

        this.type = type;
        this.tileX = tileX;
        this.tileY = tileY;
        this.typeOfTerrian = typeOfTerrian;

        this.growthStage = growthStage;
        this.maxGrowthStage = maxGrowthStage;

        this.waterLevel = waterLevel;
        this.regrowable = regrowable;
        this.sesonable = sesonable;
        this.isDorm = dorm;

        this.lastGrowthTime = System.currentTimeMillis();
    }

    // ============================
    // COSTRUTTORE DA PropData
    // ============================
    public PropPlant(PropData data) {
        this.type = data.className; // o data.type se preferisci
        this.tileX = data.tileX;
        this.tileY = data.tileY;

        this.typeOfTerrian = data.typeOfTerrian;

        this.growthStage = data.growthStage;
        this.waterLevel = data.waterLevel;
        this.needWather = data.needWather;

        this.regrowable = data.regrowable;
        this.sesonable = data.sesonable;
        this.seasons = data.seasons;
        this.isDorm = data.isDorm;

        this.lastGrowthTime = System.currentTimeMillis();
    }

    // ============================
    // SERIALIZZAZIONE
    // ============================
    public PropData serialize() {
        return new PropData(this);
    }

    // ============================
    // METODI ASTRATTI
    // ============================
    public abstract void update(long now);
    public abstract void render(java.awt.Graphics2D g, int px, int py);

    // ==============================
    // CONTROLLO IRRIGAZIONE PASSIVA
    // ==============================

    protected boolean checkWaterNearby() {
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                int nx = tileX + dx;
                int ny = tileY + dy;
                // fuori mappa
                if (nx < 0 || ny < 0 || nx >= TileMap.SIZE || ny >= TileMap.SIZE)
                    continue;
                // se il tile è acqua
                if (TileMap.MAP[ny][nx] == TileMap.WATER) {
                    return true;
                }
            }
        }
        return false;
    }


    // Getter
    public int getTileX() { return tileX; }
    public int getTileY() { return tileY; }
    public int getTypeOfTerrian() { return typeOfTerrian; }

    public BufferedImage getIcon() {
        return icon;
    }

    // Setter
    public void setWaterLevel(int waterLevel) {
        this.waterLevel = waterLevel;
    }
}
