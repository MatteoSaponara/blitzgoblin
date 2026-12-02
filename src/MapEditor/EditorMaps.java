package MapEditor;

import Level.Map;
import Maps.BossRoom;
import Maps.GamblingRoom;
import Maps.MatteosTestMap;
import Maps.TestMap;
import Maps.TestMapBackup;
import Maps.TitleScreenMap;
import Maps.TitleScreenMapNewVersion;
import Maps.level1;
import Maps.level2;
import Maps.level3;
import Maps.level4;
import Maps.level5;
import Maps.level7;
import java.util.ArrayList;

public class EditorMaps {
    public static ArrayList<String> getMapNames() {
        return new ArrayList<String>() {{
            add("TestMap");
            add("TitleScreen");
//            add("MatteosTestMap");
            add("TestMapBackup");
            add("TitleScreenMapNewVersion");
            add("level1");
            add("level2");
            add("level3");
            add("level4");
            add("level5");
            add("level7");
            add("GamblingRoom");
            add("BossRoom");
        }};
    }

    public static Map getMapByName(String mapName) {
        switch(mapName) {
            case "TestMap":
                return (new TestMap());
            case "TitleScreen":
                return new TitleScreenMap();
            /*case "MatteosTestMap":
                return new MatteosTestMap();*/
            case "TestMapBackup":
                return new TestMapBackup();
            case "TitleScreenMapNewVersion":
                return new TitleScreenMapNewVersion();
            case "level1":
                return new level1();
            case "level2":
                return new level2();
            case "level3":
                return new level3();
            case "level4":
                return new level4();
            case "level5":
                return new level5();
            case "level7":
                return new level7();
            case "GamblingRoom":
                return new GamblingRoom();
            case "BossRoom":
                return new BossRoom();
                
            default:
                throw new RuntimeException("Unrecognized map name");
        }
    }
}
