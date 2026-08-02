package net.vailoces.customHUD.ClientDataStore;

public final class ClientSanityStore {
    private ClientSanityStore() {}

    private static volatile int currentSanity = Integer.MAX_VALUE;

    public static void set(int value) { currentSanity = value; }
    public static int get() { return currentSanity; }
}
