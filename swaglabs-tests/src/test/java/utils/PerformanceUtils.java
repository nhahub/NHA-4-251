package utils;


public class PerformanceUtils {

    private long startTime;

    public void start() {
        startTime = System.currentTimeMillis();
    }

    // stops the clock and returns elapsed ms
    public long stop() {
        return System.currentTimeMillis() - startTime;
    }

    // stops the clock, logs the result, and returns elapsed ms so it can still be
    // asserted on directly by the caller
    public long stopAndLog(String label, long thresholdMs) {
        long elapsed = stop();
        String verdict = elapsed <= thresholdMs ? "OK" : "SLOW";
        System.out.printf("[PERF][%s] %s - took %dms (threshold %dms)%n", verdict, label, elapsed, thresholdMs);
        return elapsed;
    }
}