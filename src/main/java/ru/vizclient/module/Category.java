package ru.vizclient.module;

public enum Category {
    HUD("HUD", "Информация на экране"),
    RENDER("Render", "Визуальные эффекты"),
    MOVEMENT("Movement", "Легит улучшения передвижения"),
    PLAYER("Player", "Локальные помощники игрока"),
    CLIENT("Client", "Настройки клиента");

    private final String displayName;
    private final String description;

    Category(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}
