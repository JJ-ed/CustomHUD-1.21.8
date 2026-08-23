package net.vailoces.customHUD;
import net.minecraft.client.DeltaTracker;

public final class dmgTrail {
    private static final float HOLD_TICKS  = 20f;   // 0.5s
    private static final float DRAIN_PER_T = 1f;  // ~2 hearts/sec

    // -1 = not yet initialised (first frame).
    private static float trailHp   = -1f;
    private static float prevHp    = -1f;
    private static float holdTimer = 0f;
    private dmgTrail() {}

    public static float update(float currentHp, DeltaTracker deltaTracker) {
        float dt = Math.min(4f, deltaTracker.getGameTimeDeltaTicks());

        // First run - snap to current, no animation.
        if (trailHp < 0f) {
            trailHp = currentHp;
            prevHp  = currentHp;
            return trailHp;
        }
        // Damage detected: hold the trail where it is for a moment.
        if (currentHp < prevHp) {
            holdTimer = HOLD_TICKS;
        }
        // Heal: snap trail up so we never show a "heal trail".
        if (currentHp > trailHp) {
            trailHp = currentHp;
        }
        prevHp = currentHp;
        // Drain trail toward current HP after the hold expires.
        if (holdTimer > 0f) {
            holdTimer -= dt;
        } else if (trailHp > currentHp) {
            trailHp = Math.max(currentHp, trailHp - DRAIN_PER_T * dt);
        }
        return trailHp;
    }

    public static void reset() {
        trailHp   = -1f;
        prevHp    = -1f;
        holdTimer = 0f;
    }
}