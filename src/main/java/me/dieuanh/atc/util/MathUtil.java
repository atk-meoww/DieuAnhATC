package me.dieuanh.atc.util;

import java.util.List;

public final class MathUtil {
    private MathUtil() {}

    public static double distanceXZ(double x1, double z1, double x2, double z2) {
        double dx = x2 - x1;
        double dz = z2 - z1;
        return Math.sqrt(dx * dx + dz * dz);
    }

    public static double distance3D(double x1, double y1, double z1, double x2, double y2, double z2) {
        double dx = x2 - x1, dy = y2 - y1, dz = z2 - z1;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    public static float wrapAngle180(float angle) {
        angle %= 360.0f;
        if (angle >= 180.0f) angle -= 360.0f;
        if (angle < -180.0f) angle += 360.0f;
        return angle;
    }

    public static double angleBetween(double yaw1, double pitch1, double yaw2, double pitch2) {
        double y1 = Math.toRadians(yaw1), p1 = Math.toRadians(pitch1);
        double y2 = Math.toRadians(yaw2), p2 = Math.toRadians(pitch2);
        double x1 = Math.cos(p1) * Math.cos(y1), z1p = Math.cos(p1) * Math.sin(y1), yy1 = Math.sin(p1);
        double x2 = Math.cos(p2) * Math.cos(y2), z2p = Math.cos(p2) * Math.sin(y2), yy2 = Math.sin(p2);
        double dot = x1 * x2 + yy1 * yy2 + z1p * z2p;
        return Math.toDegrees(Math.acos(Math.min(1.0, Math.max(-1.0, dot))));
    }

    public static double mean(double[] values) {
        if (values.length == 0) return 0;
        double sum = 0;
        for (double v : values) sum += v;
        return sum / values.length;
    }

    public static double mean(List<? extends Number> values) {
        if (values.isEmpty()) return 0;
        double sum = 0;
        for (Number v : values) sum += v.doubleValue();
        return sum / values.size();
    }

    public static double standardDeviation(double[] values) {
        if (values.length < 2) return 0;
        double m = mean(values);
        double sum = 0;
        for (double v : values) sum += (v - m) * (v - m);
        return Math.sqrt(sum / (values.length - 1));
    }

    public static double standardDeviation(List<? extends Number> values) {
        return standardDeviation(values.stream().mapToDouble(Number::doubleValue).toArray());
    }

    public static double kurtosis(double[] values) {
        if (values.length < 4) return 0;
        double m = mean(values);
        double sd = standardDeviation(values);
        if (sd == 0) return 0;
        double sum = 0;
        for (double v : values) {
            double d = (v - m) / sd;
            sum += d * d * d * d;
        }
        return (sum / values.length) - 3.0;
    }

    public static double skewness(double[] values) {
        if (values.length < 3) return 0;
        double m = mean(values);
        double sd = standardDeviation(values);
        if (sd == 0) return 0;
        double sum = 0;
        for (double v : values) {
            double d = (v - m) / sd;
            sum += d * d * d;
        }
        return sum / values.length;
    }

    /**
     * Greatest Common Divisor for floating point rotation analysis.
     * Used in AimAssist detection — real mouse input has a GCD based on sensitivity.
     */
    public static double getGCD(double a, double b) {
        a = Math.abs(a);
        b = Math.abs(b);
        if (a < 1e-7) return b;
        if (b < 1e-7) return a;
        for (int i = 0; i < 50; i++) {
            if (a > b) a %= b;
            else b %= a;
            if (a < 1e-7 || b < 1e-7) break;
        }
        return Math.max(a, b);
    }
}
