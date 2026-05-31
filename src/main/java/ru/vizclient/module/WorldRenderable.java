package ru.vizclient.module;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;

public interface WorldRenderable {
    void renderWorld(WorldRenderContext context);
}

