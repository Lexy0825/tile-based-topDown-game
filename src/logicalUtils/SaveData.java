package logicalUtils;

import java.util.List;

public class SaveData {
    public int saveVersion = SaveManager.CURRENT_VERSION;
    public int playerX;
    public int playerY;

    public Integer[][] map;
    public Integer[][] objects;

    public List<PropData> props;
    public List<AnimalData> animals;

}


