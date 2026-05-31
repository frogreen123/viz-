package ru.vizclient.module;

import ru.vizclient.module.impl.*;
import ru.vizclient.module.player.*;
import ru.vizclient.render.TargetESP;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ModuleManager {
    private static final Map<String, Module> MODULES = new LinkedHashMap<>();
    private static final EnumMap<Category, List<Module>> BY_CATEGORY = new EnumMap<>(Category.class);

    private ModuleManager() {}

    public static void init() {
        register(new HudModule());

        // RENDER
        register(new FullbrightModule());
        register(new NoHurtCamModule());
        register(new AspectRatioModule());
        register(new ViewModelModule());
        register(new TargetEspModule());
        register(new ProjectileTrailModule());
        register(new BreadcrumbsModule());
        register(new JumpCircleModule());
        register(new WorldAtmosphereModule());

        // MOVEMENT
        register(new AutoSprintModule());

        // PLAYER
        register(new ChinaHat());

        // CLIENT
        register(new RemovalsModule());
    }

    private static void register(Module module) {
        MODULES.put(module.getName(), module);
        BY_CATEGORY.computeIfAbsent(module.getCategory(), c -> new ArrayList<>()).add(module);
    }

    public static Module get(String name) {
        return MODULES.get(name);
    }

    public static List<Module> all() {
        return Collections.unmodifiableList(new ArrayList<>(MODULES.values()));
    }

    public static List<Module> enabled() {
        List<Module> enabled = new ArrayList<>();
        for (Module module : MODULES.values()) {
            if (module.isEnabled()) {
                enabled.add(module);
            }
        }
        return enabled;
    }

    public static void tick() {
        for (Module module : MODULES.values()) {
            if (module.isEnabled()) {
                module.onTick();
            }
        }
    }

    public static List<Module> byCategory(Category category) {
        return Collections.unmodifiableList(BY_CATEGORY.getOrDefault(category, List.of()));
    }
}
