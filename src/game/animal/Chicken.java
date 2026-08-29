package game.animal;

import logicalUtils.AnimatedObject;

public class Chicken extends Animal {

    public Chicken(int tileX, int tileY) throws Exception {
        super(tileX, tileY,
                new AnimatedObject(
                        "chiken",
                        4,
                        "/sprites/Animals/",
                        "png",
                        100
                )
        );

        this.size = 48;
        this.movementSpeed = 0.03;
        this.fearSpeed = 0.06;
    }

}
