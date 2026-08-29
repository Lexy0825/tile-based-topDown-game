package logicalUtils;

import game.props.PropPlant;

public class PropData {

    // Nome completo della classe (es: "game.props.Corn")
    public String className;

    public int tileX;
    public int tileY;
    public int typeOfTerrian;
    public int growthStage;
    public int waterLevel;
    public boolean regrowable;
    public boolean sesonable;
    public char[] seasons;
    public boolean isDorm;
    public int needWather;

    public PropData() {}

    //  Costruttore automatico da qualsiasi Prop
    public PropData(PropPlant p) {
        this.className = p.getClass().getName();
        this.tileX = p.getTileX();
        this.tileY = p.getTileY();
        this.typeOfTerrian = p.getTypeOfTerrian();
        this.growthStage = p.growthStage;
        this.waterLevel = p.waterLevel;
        this.regrowable = p.regrowable;
        this.sesonable = p.sesonable;
        this.seasons = p.seasons;
        this.isDorm = p.isDorm;
        this.needWather = p.needWather;
    }

    // Ricostruisce automaticamente il Prop corretto
    public PropPlant deserialize() {
        return switch (className) {
            case "game.props.Carrot" -> new game.props.Carrot(this);
            case "game.props.Corn" -> new game.props.Corn(this);
            case "game.props.Root" -> new game.props.Root(this);
            default -> throw new IllegalArgumentException("Tipo prop non supportato: " + className);
        };
    }


}
