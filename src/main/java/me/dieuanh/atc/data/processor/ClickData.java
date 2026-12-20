package me.dieuanh.atc.data.processor;

/**
 * Re-export shim: AutoClickerA/B/C/D import
 * me.dieuanh.atc.data.processor.ClickData, but the real class lives at
 * me.dieuanh.atc.data.ClickData.  This thin subclass in the processor
 * package delegates everything to the parent so both import paths compile.
 */
public class ClickData extends me.dieuanh.atc.data.ClickData {

    /**
     * getCps() with no args — returns CPS over the last 1 second.
     * AutoClickerA/B call clickData.getCps(); the parent only has getCPS(int seconds).
     */
    public double getCps() {
        return getCPS(1);
    }
}
