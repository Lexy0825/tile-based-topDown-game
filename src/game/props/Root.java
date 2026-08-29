package game.props;

import logicalUtils.PropData;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Objects;

public class Root extends PropPlant {

    private static BufferedImage[] stages;
    private static BufferedImage iconStatic;

    static {
        try {
            iconStatic = ImageIO.read(
                    Objects.requireNonNull(
                            Root.class.getResource("/sprites/Icons/rootIcon.png")
                    )
            );

            stages = new BufferedImage[5];
            for (int i = 0; i < stages.length; i++) {
                stages[i] = ImageIO.read(
                        Objects.requireNonNull(
                                Root.class.getResource("/sprites/farmProps/root/rootState" + i + ".png")
                        )
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Root(int tileX, int tileY) {
        super("root", tileX, tileY, 0, 0, 3, 0, false, true, false);
        this.needWather = 1;
        this.seasons[0] = 'S';
        this.seasons[1] = 'A';
        this.icon = iconStatic;

        if (super.checkWaterNearby()) {
            this.waterLevel = 1;
        }

    }

    public Root(PropData data) {
        super("root", data.tileX, data.tileY, data.typeOfTerrian,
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
