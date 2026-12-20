package me.dieuanh.atc.data;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class ClickData {
    private final LinkedList<Long> clickTimes = new LinkedList<>();
    private static final int MAX_CLICKS = 100;

    /**
     * Record a click at the given timestamp.
     *
     * @param timestamp the click timestamp in milliseconds
     */
    public void addClick(long timestamp) {
        clickTimes.addLast(timestamp);
        while (clickTimes.size() > MAX_CLICKS) {
            clickTimes.removeFirst();
        }
    }

    /**
     * Get clicks per second over the given time window.
     *
     * @param seconds the time window in seconds
     * @return the CPS within that window
     */
    public double getCPS(int seconds) {
        if (clickTimes.isEmpty()) return 0;
        long now = System.currentTimeMillis();
        long windowStart = now - (seconds * 1000L);
        int count = 0;
        for (long t : clickTimes) {
            if (t >= windowStart) {
                count++;
            }
        }
        return (double) count / seconds;
    }

    /**
     * Get the intervals between consecutive clicks in milliseconds.
     *
     * @return list of click intervals
     */
    public List<Long> getClickIntervals() {
        List<Long> intervals = new ArrayList<>();
        Long prev = null;
        for (long t : clickTimes) {
            if (prev != null) {
                intervals.add(t - prev);
            }
            prev = t;
        }
        return intervals;
    }

    /**
     * Get the standard deviation of click intervals.
     *
     * @return standard deviation, or -1 if insufficient data
     */
    public double getStandardDeviation() {
        List<Long> intervals = getClickIntervals();
        if (intervals.size() < 2) return -1;

        double mean = 0;
        for (long interval : intervals) {
            mean += interval;
        }
        mean /= intervals.size();

        double sumSquares = 0;
        for (long interval : intervals) {
            double diff = interval - mean;
            sumSquares += diff * diff;
        }
        return Math.sqrt(sumSquares / intervals.size());
    }

    /**
     * Get the kurtosis of click intervals.
     * High kurtosis may indicate autoclicker patterns.
     *
     * @return kurtosis value, or -1 if insufficient data
     */
    public double getKurtosis() {
        List<Long> intervals = getClickIntervals();
        if (intervals.size() < 4) return -1;

        double n = intervals.size();
        double mean = 0;
        for (long interval : intervals) {
            mean += interval;
        }
        mean /= n;

        double m2 = 0;
        double m4 = 0;
        for (long interval : intervals) {
            double diff = interval - mean;
            m2 += diff * diff;
            m4 += diff * diff * diff * diff;
        }
        m2 /= n;
        m4 /= n;

        if (m2 == 0) return -1;

        return (m4 / (m2 * m2)) - 3.0;
    }

    /**
     * Get the skewness of click intervals.
     * Unusual skewness may indicate non-human click patterns.
     *
     * @return skewness value, or -1 if insufficient data
     */
    public double getSkewness() {
        List<Long> intervals = getClickIntervals();
        if (intervals.size() < 3) return -1;

        double n = intervals.size();
        double mean = 0;
        for (long interval : intervals) {
            mean += interval;
        }
        mean /= n;

        double m2 = 0;
        double m3 = 0;
        for (long interval : intervals) {
            double diff = interval - mean;
            m2 += diff * diff;
            m3 += diff * diff * diff;
        }
        m2 /= n;
        m3 /= n;

        double stdDev = Math.sqrt(m2);
        if (stdDev == 0) return -1;

        return m3 / (stdDev * stdDev * stdDev);
    }

    /**
     * Get the number of recorded clicks.
     *
     * @return click count
     */
    public int getClickCount() {
        return clickTimes.size();
    }

    /**
     * Get the raw click timestamps.
     *
     * @return the linked list of click timestamps
     */
    public LinkedList<Long> getClickTimes() {
        return clickTimes;
    }
}
