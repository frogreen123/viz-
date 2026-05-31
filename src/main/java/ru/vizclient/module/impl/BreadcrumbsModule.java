package ru.vizclient.module.impl;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import ru.vizclient.module.Category;
import ru.vizclient.module.Module;
import ru.vizclient.module.WorldRenderable;
import ru.vizclient.module.setting.NumberSetting;

import java.util.ArrayDeque;
import java.util.Deque;

public class BreadcrumbsModule extends Module implements WorldRenderable {
    private final NumberSetting maxPoints = registerSetting(new NumberSetting("maxPoints", "Max Points", 80.0, 20.0, 240.0, 5.0));
    private final Deque<Vec3d> trail = new ArrayDeque<>();

    public BreadcrumbsModule() {
        super("Breadcrumbs", "След движения игрока", Category.RENDER);
    }

    @Override
    public void onTick() {
        if (mc().player == null) {
            return;
        }
        trail.addLast(mc().player.getPos());
        int max = maxPoints.get().intValue();
        while (trail.size() > max) {
            trail.removeFirst();
        }
    }

    @Override
    public void onDisable() {
        trail.clear();
    }

    @Override
    public void renderWorld(WorldRenderContext context) {
        if (trail.size() < 2 || context.camera() == null) {
            return;
        }
        Vec3d cam = context.camera().getPos();
        Matrix4f matrix = context.matrixStack().peek().getPositionMatrix();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.lineWidth(1.4f);

        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);
        int i = 0;
        int size = trail.size();
        for (Vec3d p : trail) {
            float t = (float) i / (float) Math.max(1, size - 1);
            int a = (int) (40 + 180 * t);
            int red = 130;
            int green = (int) MathHelper.lerp(t, 120, 220);
            int blue = 255;
            buffer.vertex(matrix, (float) (p.x - cam.x), (float) (p.y - cam.y + 0.04), (float) (p.z - cam.z)).color(red, green, blue, a);
            i++;
        }
        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.disableBlend();
        RenderSystem.lineWidth(1.0f);
    }
}

