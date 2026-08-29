package game.props;

import logicalUtils.PropData;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Objects;

public class Carrot extends PropPlant {

    private static BufferedImage[] stages;
    private static BufferedImage iconStatic;

    static {
        try {
            iconStatic = ImageIO.read(
                    Objects.requireNonNull(
                            Carrot.class.getResource("/sprites/Icons/carrotIcon.png")
                    )
            );

            stages = new BufferedImage[5];
            for (int i = 0; i < stages.length; i++) {
                stages[i] = ImageIO.read(
                        Objects.requireNonNull(
                                Carrot.class.getResource("/sprites/farmProps/carrot/carrotState" + i + ".png")
                        )
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Carrot(int tileX, int tileY) {
        super("carrot", tileX, tileY, 0, 0, 3, 0, false, true, false);
        this.needWather = 1;
        this.seasons[0] = 'S';
        this.seasons[1] = 'A';
        this.icon = iconStatic;

        if (super.checkWaterNearby()) {
            this.waterLevel = 1;
        }

    }

    public Carrot(PropData data) {
        super("carrot", data.tileX, data.tileY, data.typeOfTerrian,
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
    public void update(long now) {

        if (isDorm) {
            //System.out.println(type + " dormiente");
            return;
        }

        if (needWather == 1 && waterLevel <= 0) {
            //System.out.println(type + " senza acqua");
            return;
        }

        if (sesonable) {
            char cs = game.Game.currentSeason;
            if (cs != seasons[0] && cs != seasons[1]) {
                //System.out.println(type + " stagione sbagliata: " + cs);
                return;
            }
        }

        if (growthStage >= maxGrowthStage) {
            //System.out.println(type + " già matura");
            return;
        }

        if (now - lastGrowthTime > 2000) {
            growthStage++;
            lastGrowthTime = now;
            //System.out.println(type + " cresce → stage " + growthStage);
        }
    }


    @Override
    public void render(Graphics2D g, int px, int py) {
        int stage = Math.min(growthStage, stages.length - 1);
        g.drawImage(stages[stage], px, py, 32, 32, null);
    }
}
