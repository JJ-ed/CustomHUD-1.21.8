package net.vailoces.customHUD;

import java.util.Map;

public final class ClientDataStore {
    private ClientDataStore() {}

    private static volatile Map<String, Integer> currentScore = Map.of();

    public static void set(Map<String, Integer> scoreboard_obj) {
        currentScore = Map.copyOf(scoreboard_obj);
    }

    public static int get(String name) {
        Integer v = currentScore.get(name);
        return v == null ? Integer.MAX_VALUE : v;
    }

}
