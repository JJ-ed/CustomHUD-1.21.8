package net.vailoces.customHUD;

import net.minecraft.client.DeltaTracker;

public final class XpTrail {

    private static final float CATCHUP_PER_T = 0.02f; //~2.5s
    private static float displayProgress = -1f;
    private static int prevLevel = Integer.MIN_VALUE;
    private XpTrail() {}

    public static float update(int currentLevel, float currentProgress, DeltaTracker deltaTracker) {
        float dt = Math.min(4f, deltaTracker.getGameTimeDeltaTicks());

        // First frame - snap to current so nothing animates from zero.
        if (displayProgress < 0f) {
            displayProgress = currentProgress;
            prevLevel = currentLevel;
            return displayProgress;
        }
        // Level changed - snap so we don't animate across the level boundary.
        if (currentLevel != prevLevel) {
            displayProgress = currentProgress;
            prevLevel = currentLevel;
            return displayProgress;
        }
        // Loss (anvil/enchant): snap down immediately - no reverse animation.
        if (currentProgress < displayProgress) {
            displayProgress = currentProgress;
            return displayProgress;
        }
        // Gain: ease toward the new value at a constant rate.
        if (displayProgress < currentProgress) {
            displayProgress = Math.min(currentProgress, displayProgress + CATCHUP_PER_T * dt);
        }
        return displayProgress;
    }
    public static void reset() {
        displayProgress = -1f;
        prevLevel = Integer.MIN_VALUE;
    }
}