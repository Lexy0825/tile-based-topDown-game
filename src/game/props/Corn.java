package game.props;

import logicalUtils.PropData;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Objects;

public class Corn extends PropPlant {

    private static BufferedImage[] stages;
    private static BufferedImage iconStatic;

    static {
        try {
            iconStatic = ImageIO.read(
                    Objects.requireNonNull(
                            Corn.class.getResource("/sprites/Icons/cornIcon.png")
                    )
            );

            stages = new BufferedImage[4];
            for (int i = 0; i < 4; i++) {
                stages[i] = ImageIO.read(
                        Objects.requireNonNull(
                                Corn.class.getResource("/sprites/farmProps/corn/cornState" + i + ".png")
                        )
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Corn(int tileX, int tileY) {
        super("corn", tileX, tileY, 1, 0, 3, 0, false, true, false);
        this.needWather = 1;
        this.seasons[0] = 'S';
        this.seasons[1] = 'A';
        this.icon = iconStatic;

        if (super.checkWaterNearby()) {
            this.waterLevel = 1;
        }

    }

    public Corn(PropData data) {
        super("corn", data.tileX, data.tileY, data.typeOfTerrian,
                data.growthStage, 3, data.waterLevel,
                data.regrowable, data.sesonable, data.isDorm);

        this.needWather = data.needWather;
        this.seasons = data.seasons;
        this.icon = iconStatic;

        if (super.checkWaterNearby()) {
            this.waterLevel = 1;
        }

    }

    @Override
    public void render(Graphics2D g, int px, int py) {
        int stage = Math.min(growthStage, stages.length - 1);
        g.drawImage(stages[stage], px, py, 32, 32, null);
    }
}
