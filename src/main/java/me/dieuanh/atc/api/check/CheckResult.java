package me.dieuanh.atc.api.check;

public record CheckResult(boolean failed, String debug) {

    public static final CheckResult PASSED = new CheckResult(false, "");

    public static CheckResult fail(String debug) {
        return new CheckResult(true, debug);
    }

    public static CheckResult pass() {
        return PASSED;
    }
}
