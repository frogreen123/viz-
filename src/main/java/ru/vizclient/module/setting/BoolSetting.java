package ru.vizclient.module.setting;

public final class BoolSetting extends Setting<Boolean> {
    public BoolSetting(String key, String name, boolean defaultValue) {
        super(key, name, defaultValue);
    }

    public void toggle() {
        value = !value;
    }

    @Override
    public void load(Object raw) {
        if (raw instanceof Boolean b) {
            value = b;
        }
    }

    @Override
    public Object save() {
        return value;
    }
    public void setValue(boolean value) {
    this.value = value;
}
}
