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

    // Millisecondi tra uno stadio di crescita e il successivo
    protected long growthInterval = 2000;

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
    // METODI ASTRATTI / COMUNI
    // ============================
    public abstract void render(java.awt.Graphics2D g, int px, int py);

    /**
     * Ciclo di crescita centralizzato, condiviso da tutte le coltivazioni.
     *
     * La crescita viene messa in pausa (senza distruggere la pianta) quando:
     *  - la pianta è dormiente;
     *  - la pianta richiede acqua ma waterLevel è esaurito;
     *  - la stagione corrente non è tra quelle consentite.
     *
     * Appena le condizioni tornano valide, la crescita riprende.
     */
    public void update(long now) {

        if (isDorm) {
            return;
        }

        if (needWather > 0 && waterLevel <= 0) {
            // Pianta senza acqua: in pausa, non perde stadi.
            return;
        }

        if (sesonable && !isSeasonValid()) {
            // Stagione sbagliata: in pausa, non perde stadi.
            return;
        }

        if (growthStage >= maxGrowthStage) {
            // Pianta già matura.
            return;
        }

        if (now - lastGrowthTime < growthInterval) {
            return;
        }

        growthStage++;
        lastGrowthTime = now;
        onGrown();
    }

    protected boolean isSeasonValid() {
        char current = game.Game.currentSeason;
        for (char season : seasons) {
            if (season == current) {
                return true;
            }
        }
        return false;
    }

    /** Hook opzionale eseguito dopo ogni avanzamento di stadio. */
    protected void onGrown() {}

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

    /** Intervallo (ms) tra uno stadio di crescita e il successivo. */
    public void setGrowthInterval(long growthInterval) {
        if (growthInterval < 0) {
            throw new IllegalArgumentException("Intervallo di crescita non valido: " + growthInterval);
        }
        this.growthInterval = growthInterval;
    }
}
