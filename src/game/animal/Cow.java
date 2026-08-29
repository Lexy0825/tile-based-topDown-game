package game.animal;

import logicalUtils.AnimatedObject;

public class Cow extends Animal {
    public Cow(int tileX, int tileY) throws Exception {
        super(tileX, tileY,
                new AnimatedObject(
                        "cow",
                        4,
                        "/sprites/Animals/",
                        "png",
                        120
                )
        );

        this.size = 64;
        this.movementSpeed = 0.02;
        this.fearSpeed = 0.02;
    }

}
