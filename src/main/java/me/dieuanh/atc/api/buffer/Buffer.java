package me.dieuanh.atc.api.buffer;

public class Buffer {

    private double value;
    private final int maxSize;
    private final double decayAmount;

    public Buffer(int maxSize, double decayAmount) {
        this.maxSize = maxSize;
        this.decayAmount = decayAmount;
        this.value = 0;
    }

    public double increment() {
        return ++value;
    }

    public double increment(double amount) {
        return value += amount;
    }

    public void decay() {
        value = Math.max(0, value - decayAmount);
    }

    public void reset() {
        value = 0;
    }

    public double getValue() {
        return value;
    }

    public int getMaxSize() {
        return maxSize;
    }

    public double getDecayAmount() {
        return decayAmount;
    }
}
