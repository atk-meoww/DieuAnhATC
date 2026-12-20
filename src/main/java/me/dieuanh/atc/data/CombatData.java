package me.dieuanh.atc.data;

import org.bukkit.entity.Entity;

import java.util.LinkedList;
import java.util.UUID;

public class CombatData {
    private long lastAttackTime;

    private Entity lastAttackedEntity;
    private UUID lastTargetUuid;

    private float attackYaw;
    private float attackPitch;
    private float lastAttackYaw;
    private float lastAttackPitch;

    private int targetSwitchCount;
    private long lastTargetSwitchTime;

    private int attackCount;
    private final LinkedList<Long> attackIntervals = new LinkedList<>();
    private static final int MAX_INTERVALS = 20;

    private double lastReach;

    /**
     * Record an attack event. Updates all combat tracking fields.
     *
     * @param target the entity attacked
     * @param yaw    the player's yaw at attack time
     * @param pitch  the player's pitch at attack time
     */
    public void recordAttack(Entity target, float yaw, float pitch) {
        long now = System.currentTimeMillis();

        if (lastAttackTime > 0) {
            long interval = now - lastAttackTime;
            attackIntervals.addLast(interval);
            if (attackIntervals.size() > MAX_INTERVALS) {
                attackIntervals.removeFirst();
            }
        }

        UUID targetUuid = target.getUniqueId();
        if (lastTargetUuid != null && !lastTargetUuid.equals(targetUuid)) {
            targetSwitchCount++;
            lastTargetSwitchTime = now;
        }

        lastAttackYaw = attackYaw;
        lastAttackPitch = attackPitch;
        attackYaw = yaw;
        attackPitch = pitch;

        lastAttackedEntity = target;
        lastTargetUuid = targetUuid;
        lastAttackTime = now;
        attackCount++;
    }

    /**
     * Get the average attack interval in milliseconds.
     *
     * @return average interval, or -1 if insufficient data
     */
    public double getAverageInterval() {
        if (attackIntervals.isEmpty()) return -1;
        double sum = 0;
        for (long interval : attackIntervals) {
            sum += interval;
        }
        return sum / attackIntervals.size();
    }

    /**
     * Get the standard deviation of attack intervals.
     *
     * @return standard deviation, or -1 if insufficient data
     */
    public double getIntervalDeviation() {
        if (attackIntervals.size() < 2) return -1;
        double mean = getAverageInterval();
        double sumSquares = 0;
        for (long interval : attackIntervals) {
            double diff = interval - mean;
            sumSquares += diff * diff;
        }
        return Math.sqrt(sumSquares / attackIntervals.size());
    }

    /**
     * Get the delta yaw between the last two attacks.
     *
     * @return yaw difference in degrees
     */
    public float getAttackYawDelta() {
        return Math.abs(attackYaw - lastAttackYaw);
    }

    /**
     * Get the delta pitch between the last two attacks.
     *
     * @return pitch difference in degrees
     */
    public float getAttackPitchDelta() {
        return Math.abs(attackPitch - lastAttackPitch);
    }

    /**
     * Reset target switch counter. Call periodically (e.g. every second).
     */
    public void resetTargetSwitchCount() {
        targetSwitchCount = 0;
    }

    public long getLastAttackTime() { return lastAttackTime; }
    public Entity getLastAttackedEntity() { return lastAttackedEntity; }
    public UUID getLastTargetUuid() { return lastTargetUuid; }
    public float getAttackYaw() { return attackYaw; }
    public float getAttackPitch() { return attackPitch; }
    public float getLastAttackYaw() { return lastAttackYaw; }
    public float getLastAttackPitch() { return lastAttackPitch; }
    public int getTargetSwitchCount() { return targetSwitchCount; }
    public long getLastTargetSwitchTime() { return lastTargetSwitchTime; }
    public int getAttackCount() { return attackCount; }
    public LinkedList<Long> getAttackIntervals() { return attackIntervals; }
    public double getLastReach() { return lastReach; }
    public void setLastReach(double reach) { this.lastReach = reach; }

    private long lastTotemPopTime;
    public long getLastTotemPopTime() { return lastTotemPopTime; }
    public void setLastTotemPopTime(long time) { this.lastTotemPopTime = time; }

    private long lastCrystalPlaceTime;
    private long lastCrystalBreakTime;
    public long getLastCrystalPlaceTime() { return lastCrystalPlaceTime; }
    public void setLastCrystalPlaceTime(long time) { this.lastCrystalPlaceTime = time; }
    public long getLastCrystalBreakTime() { return lastCrystalBreakTime; }
    public void setLastCrystalBreakTime(long time) { this.lastCrystalBreakTime = time; }
}
