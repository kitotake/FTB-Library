package dev.ftb.mods.ftblibrary.util;

/**
 * Remplace Mth.clamp, supprime en 26.4. Math.clamp leve une exception si min &gt; max,
 * ce qui arrive sur les petites fenetres : on garde donc l'ancien comportement.
 */
public final class ClampUtil {
    private ClampUtil() {}

    public static int clamp(int value, int min, int max) { return value < min ? min : Math.min(value, max); }

    public static long clamp(long value, long min, long max) { return value < min ? min : Math.min(value, max); }

    public static float clamp(float value, float min, float max) { return value < min ? min : Math.min(value, max); }

    public static double clamp(double value, double min, double max) { return value < min ? min : Math.min(value, max); }
}
