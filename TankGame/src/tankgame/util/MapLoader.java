package tankgame.util;

import tankgame.game.GameObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.*;

public class MapLoader {
    private static final Map<String, String> maps = new HashMap<>(){{
        put("map1", "maps/map1.csv");
        put("map2", "maps/map2.csv");
        put("map3", "maps/map3.csv");
    }};

    public static List<GameObject> loadObjs(final String map) {
        List<GameObject> objs = new ArrayList<>();
        InputStreamReader in = new InputStreamReader(Objects.requireNonNull(
                ResourceManager.class.getClassLoader().getResourceAsStream(MapLoader.maps.get(map)),
                "could not find " + map));

        try(BufferedReader mapReader = new BufferedReader(in)) {
            int row = 0;
            while(mapReader.ready()) {
                String[] items = mapReader.readLine().trim().split(",");
                for(int col = 0; col < items.length; col++) {
                    String type = items[col];
                    if(!Objects.equals(type, "0")) {
                        objs.add(GameObject.newInstance(type, col * 32, row * 32));
                    }
                }
                row++;
            }
        } catch(IOException e) {
            throw new RuntimeException(e);
        }

        return objs;
    }
}
