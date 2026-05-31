package ru.vizclient.module.setting;

public abstract class Setting<T> {
    private final String key;
    private final String name;
    protected T value;

    protected Setting(String key, String name, T defaultValue) {
        this.key = key;
        this.name = name;
        this.value = defaultValue;
    }

    public String getKey() {
        return key;
    }

    public String getName() {
        return name;
    }

    public T get() {
        return value;
    }

    public abstract void load(Object raw);

    public abstract Object save();
}
