package ru.vizclient.core;

import net.minecraft.entity.Entity;

import java.util.UUID;

public final class CombatTracker {
    private static UUID lastTargetId;
    private static String lastTargetName = "";
    private static long lastHitAtMs;
    private static float lastReach;
    private static int combo;

    private CombatTracker() {
    }

    public static void recordHit(Entity target, float reach) {
        long now = System.currentTimeMillis();
        UUID next = target.getUuid();
        if (lastTargetId != null && lastTargetId.equals(next) && now - lastHitAtMs <= 1800L) {
            combo++;
        } else {
            combo = 1;
        }
        lastTargetId = next;
        lastTargetName = target.getName().getString();
        lastHitAtMs = now;
        lastReach = reach;
    }

    public static int getCombo() {
        if (System.currentTimeMillis() - lastHitAtMs > 1800L) {
            return 0;
        }
        return combo;
    }

    public static float getLastReach() {
        if (System.currentTimeMillis() - lastHitAtMs > 2500L) {
            return 0.0f;
        }
        return lastReach;
    }

    public static String getLastTargetName() {
        if (System.currentTimeMillis() - lastHitAtMs > 2500L) {
            return "";
        }
        return lastTargetName;
    }
}

