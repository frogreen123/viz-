package ru.vizclient.module.setting;

public final class NumberSetting extends Setting<Double> {
    private final double min;
    private final double max;
    private final double step;

    public NumberSetting(String key, String name, double defaultValue, double min, double max, double step) {
        super(key, name, defaultValue);
        this.min = min;
        this.max = max;
        this.step = step;
        value = clamp(defaultValue);
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public double getStep() {
        return step;
    }

    public void add(double delta) {
        value = clamp(value + delta);
    }

    private double clamp(double raw) {
        double clamped = Math.max(min, Math.min(max, raw));
        return Math.round(clamped / step) * step;
    }

    @Override
    public void load(Object raw) {
        if (raw instanceof Number number) {
            value = clamp(number.doubleValue());
        }
    }

    @Override
    public Object save() {
        return value;
    }
}
