package logicalUtils;

import game.animal.Animal;

public class AnimalData {

    // Nome completo della classe (es: "game.animal.Chicken")
    public String className;

    // Posizione
    public double tileX;
    public double tileY;

    // Stati
    public boolean haveFear;
    public boolean isResting;
    public boolean canSwim;
    public boolean isMoving;

    // Parametri
    public double movementSpeed;
    public double fearSpeed;
    public int size;

    public AnimalData() {}

    // Costruttore automatico da qualsiasi Animal
    public AnimalData(Animal a) {
        this.className = a.getClass().getName();

        this.tileX = a.getTileX();
        this.tileY = a.getTileY();

        this.haveFear = a.isHaveFear();
        this.isResting = a.isResting();
        this.canSwim = a.isCanSwim();
        this.isMoving = a.isMoving();

        this.movementSpeed = a.getMovementSpeed();
        this.fearSpeed = a.getFearSpeed();
        this.size = a.getSize();
    }

    // Ricostruisce l'Animal corretto ripristinando TUTTI i campi salvati,
    // così paura, velocità, dimensione e stati non vengono più persi al reload.
    public Animal deserialize() throws Exception {
        Animal animal = switch (className) {
            case "game.animal.Chicken" -> new game.animal.Chicken((int) tileX, (int) tileY);
            case "game.animal.Cow" -> new game.animal.Cow((int) tileX, (int) tileY);
            default -> throw new IllegalArgumentException("Tipo animale non supportato: " + className);
        };

        animal.setTilePosition(tileX, tileY);
        animal.setHaveFear(haveFear);
        animal.setResting(isResting);
        animal.setCanSwim(canSwim);
        animal.setMoving(isMoving);
        animal.setMovementSpeed(movementSpeed);
        animal.setFearSpeed(fearSpeed);
        animal.setSize(size);
        return animal;
    }
}
