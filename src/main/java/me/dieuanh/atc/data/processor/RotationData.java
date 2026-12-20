package me.dieuanh.atc.data.processor;

/**
 * Stores per-packet rotation delta data, extracted from MovementData
 * for use by checks that need quick access to rotation changes.
 *
 * Checks referencing this class: KillAuraB, KillAuraC, AimAssistA, AimAssistB.
 */
public class RotationData {

    private float deltaYaw;
    private float deltaPitch;
    private float lastDeltaYaw;
    private float lastDeltaPitch;

    public RotationData() {}

    /**
     * Update with new rotation deltas. Shifts current → last before applying new.
     */
    public void update(float newDeltaYaw, float newDeltaPitch) {
        this.lastDeltaYaw   = this.deltaYaw;
        this.lastDeltaPitch = this.deltaPitch;
        this.deltaYaw       = newDeltaYaw;
        this.deltaPitch     = newDeltaPitch;
    }

    public float getDeltaYaw()      { return deltaYaw; }
    public float getDeltaPitch()    { return deltaPitch; }
    public float getLastDeltaYaw()  { return lastDeltaYaw; }
    public float getLastDeltaPitch(){ return lastDeltaPitch; }

    /** Combined magnitude of rotation this tick. */
    public double getMagnitude() {
        return Math.sqrt(deltaYaw * (double) deltaYaw + deltaPitch * (double) deltaPitch);
    }

    /** True if the player rotated at all this tick. */
    public boolean hasRotation() {
        return Math.abs(deltaYaw) > 0.001f || Math.abs(deltaPitch) > 0.001f;
    }
}
