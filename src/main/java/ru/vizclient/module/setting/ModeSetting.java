package ru.vizclient.module.setting;

import java.util.List;

public final class ModeSetting extends Setting<String> {
    private final List<String> modes;

    public ModeSetting(String key, String name, String defaultValue, List<String> modes) {
        super(key, name, defaultValue);
        this.modes = modes;
        if (!modes.contains(defaultValue) && !modes.isEmpty()) {
            this.value = modes.getFirst();
        }
    }

    public List<String> getModes() {
        return modes;
    }

    public void next() {
        int idx = modes.indexOf(value);
        value = modes.get((idx + 1) % modes.size());
    }

    @Override
    public void load(Object raw) {
        if (raw instanceof String mode && modes.contains(mode)) {
            value = mode;
        }
    }

    @Override
    public Object save() {
        return value;
    }
}
