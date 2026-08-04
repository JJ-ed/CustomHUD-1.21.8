package net.vailoces.customHUD;

public final class ClientDataStore {
    private ClientDataStore() {}

    private static volatile int currentSanity, currentShin, currentMang = Integer.MAX_VALUE;

    public static void set(int value) {
        currentSanity = value;
        currentShin = value;
        currentMang = value;
    }
    public static int getCurrentSanity() {
        return currentSanity;
    }

    public static int getCurrentShin() {
        return currentShin;
    }

    public static int getCurrentMang() {
        return currentMang;
    }


}
