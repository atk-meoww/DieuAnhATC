package me.dieuanh.atc.data;

import org.bukkit.Location;

public class MovementData {
    private double x, y, z;
    private double lastX, lastY, lastZ;

    private float yaw, pitch;
    private float lastYaw, lastPitch;

    private double deltaX, deltaY, deltaZ;
    private double lastDeltaX, lastDeltaY, lastDeltaZ;

    private float deltaYaw, deltaPitch;
    private float lastDeltaYaw, lastDeltaPitch;

    private boolean onGround;
    private boolean lastOnGround;
    private boolean serverOnGround;

    private int airTicks;
    private int groundTicks;

    private long lastPacketTime;
    private int packetCount;
    private long packetWindowStart;

    private double velocityX, velocityY, velocityZ;
    private int velocityTicks;

    private Location lastBlockPlace;
    private long lastBlockPlaceTime;

    private boolean inventoryOpen;

    private int lastSlot;

    /**
     * Full position + rotation + ground update.
     * Shifts current values to "last" fields and applies new values.
     */
    public void update(double newX, double newY, double newZ, float newYaw, float newPitch, boolean newOnGround) {
        lastDeltaX = deltaX;
        lastDeltaY = deltaY;
        lastDeltaZ = deltaZ;

        lastDeltaYaw = deltaYaw;
        lastDeltaPitch = deltaPitch;

        lastX = x;
        lastY = y;
        lastZ = z;

        x = newX;
        y = newY;
        z = newZ;

        deltaX = x - lastX;
        deltaY = y - lastY;
        deltaZ = z - lastZ;

        lastYaw = yaw;
        lastPitch = pitch;

        yaw = newYaw;
        pitch = newPitch;

        deltaYaw = yaw - lastYaw;
        deltaPitch = pitch - lastPitch;

        lastOnGround = onGround;
        onGround = newOnGround;

        if (onGround) {
            groundTicks++;
            airTicks = 0;
        } else {
            airTicks++;
            groundTicks = 0;
        }

        if (velocityTicks >= 0) {
            velocityTicks++;
        }
    }

    /**
     * Rotation-only update (no position change).
     */
    public void updateRotation(float newYaw, float newPitch) {
        lastDeltaYaw = deltaYaw;
        lastDeltaPitch = deltaPitch;

        lastYaw = yaw;
        lastPitch = pitch;

        yaw = newYaw;
        pitch = newPitch;

        deltaYaw = yaw - lastYaw;
        deltaPitch = pitch - lastPitch;
    }

    /**
     * Record an incoming movement/flying packet for timer analysis.
     */
    public void recordPacket() {
        long now = System.currentTimeMillis();

        if (packetWindowStart == 0) {
            packetWindowStart = now;
        }

        packetCount++;
        lastPacketTime = now;

        if (now - packetWindowStart >= 1000) {
            packetCount = 1;
            packetWindowStart = now;
        }
    }

    /**
     * Set expected velocity from knockback/velocity packet.
     */
    public void setVelocity(double vx, double vy, double vz) {
        this.velocityX = vx;
        this.velocityY = vy;
        this.velocityZ = vz;
        this.velocityTicks = 0;
    }

    /**
     * Get horizontal speed (XZ plane).
     */
    public double getHorizontalSpeed() {
        return Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
    }

    /**
     * Get last horizontal speed.
     */
    public double getLastHorizontalSpeed() {
        return Math.sqrt(lastDeltaX * lastDeltaX + lastDeltaZ * lastDeltaZ);
    }

    /**
     * Get horizontal distance moved.
     */
    public double getHorizontalDistance() {
        return Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
    }

    /**
     * Get 3D distance moved.
     */
    public double getDistance3D() {
        return Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }
    public double getLastX() { return lastX; }
    public double getLastY() { return lastY; }
    public double getLastZ() { return lastZ; }
    public float getYaw() { return yaw; }
    public float getPitch() { return pitch; }
    public float getLastYaw() { return lastYaw; }
    public float getLastPitch() { return lastPitch; }
    public double getDeltaX() { return deltaX; }
    public double getDeltaY() { return deltaY; }
    public double getDeltaZ() { return deltaZ; }
    public double getLastDeltaX() { return lastDeltaX; }
    public double getLastDeltaY() { return lastDeltaY; }
    public double getLastDeltaZ() { return lastDeltaZ; }
    public float getDeltaYaw() { return deltaYaw; }
    public float getDeltaPitch() { return deltaPitch; }
    public float getLastDeltaYaw() { return lastDeltaYaw; }
    public float getLastDeltaPitch() { return lastDeltaPitch; }
    public boolean isOnGround() { return onGround; }
    public boolean isLastOnGround() { return lastOnGround; }
    public boolean isServerOnGround() { return serverOnGround; }
    public void setServerOnGround(boolean serverOnGround) { this.serverOnGround = serverOnGround; }
    public int getAirTicks() { return airTicks; }
    public int getGroundTicks() { return groundTicks; }
    public long getLastPacketTime() { return lastPacketTime; }
    public int getPacketCount() { return packetCount; }
    public double getVelocityX() { return velocityX; }
    public double getVelocityY() { return velocityY; }
    public double getVelocityZ() { return velocityZ; }
    public int getVelocityTicks() { return velocityTicks; }
    public Location getLastBlockPlace() { return lastBlockPlace; }
    public void setLastBlockPlace(Location loc) { this.lastBlockPlace = loc; }
    public long getLastBlockPlaceTime() { return lastBlockPlaceTime; }
    public void setLastBlockPlaceTime(long t) { this.lastBlockPlaceTime = t; }
    public boolean isInventoryOpen() { return inventoryOpen; }
    public void setInventoryOpen(boolean open) { this.inventoryOpen = open; }
    public int getLastSlot() { return lastSlot; }
    public void setLastSlot(int slot) { this.lastSlot = slot; }
}
