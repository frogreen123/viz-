package ru.vizclient.module.impl;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import ru.vizclient.module.Category;
import ru.vizclient.module.Module;
import ru.vizclient.module.WorldRenderable;
import ru.vizclient.module.setting.ModeSetting;
import ru.vizclient.module.setting.NumberSetting;
import ru.vizclient.render.WorldRenderUtil;

import java.util.List;

public class TargetEspModule extends Module implements WorldRenderable {
    private final ModeSetting mode = registerSetting(new ModeSetting("mode", "Mode", "Orbit",
            List.of("Orbit", "Ring", "Ghost", "Box", "Souls", "Helix", "Pulse")));
    private final ModeSetting targetSource = registerSetting(new ModeSetting("targetSource", "Target Source", "Hit",
            List.of("Hit", "Crosshair", "Closest")));
    private final NumberSetting range = registerSetting(new NumberSetting("range", "Range", 7.0, 2.0, 18.0, 0.5));
    private final NumberSetting durationTicks = registerSetting(new NumberSetting("durationTicks", "Duration", 12.0, 1.0, 60.0, 1.0));
    private final NumberSetting ringRadius = registerSetting(new NumberSetting("ringRadius", "Radius", 0.4, 0.15, 1.5, 0.01));
    private final NumberSetting rings = registerSetting(new NumberSetting("rings", "Layers", 4.0, 1.0, 8.0, 1.0));
    private final NumberSetting spinSpeed = registerSetting(new NumberSetting("spinSpeed", "Spin", 5.0, 0.5, 15.0, 0.1));
    private final NumberSetting lineWidth = registerSetting(new NumberSetting("lineWidth", "Width", 1.8, 0.5, 4.0, 0.1));
    private final NumberSetting alpha = registerSetting(new NumberSetting("alpha", "Alpha", 0.95, 0.05, 1.0, 0.05));
    private final NumberSetting r = registerSetting(new NumberSetting("r", "R", 0.95, 0.0, 1.0, 0.01));
    private final NumberSetting g = registerSetting(new NumberSetting("g", "G", 0.45, 0.0, 1.0, 0.01));
    private final NumberSetting b = registerSetting(new NumberSetting("b", "B", 0.75, 0.0, 1.0, 0.01));

    private Entity hitEntity;
    private int hitTicksLeft;

    public TargetEspModule() {
        super("Target ESP", "Визуал цели при ударе", Category.RENDER);
        setEnabled(true);
    }

    public void onHit(Entity target) {
        if (target == null) {
            return;
        }
        hitEntity = target;
        hitTicksLeft = (int) Math.round(durationTicks.get().doubleValue());
    }

    public Entity getTarget() {
        return hitTicksLeft > 0 ? hitEntity : null;
    }

    public float getTargetHealthPercent() {
        if (hitEntity instanceof LivingEntity le && le.getMaxHealth() > 0) {
            return le.getHealth() / le.getMaxHealth();
        }
        return 1.0f;
    }

    @Override
    public void onTick() {
        if (mc().player == null || mc().world == null) {
            return;
        }
        refreshTarget();
        if (hitTicksLeft > 0) {
            hitTicksLeft--;
            if (hitEntity == null || hitEntity.isRemoved()) {
                hitEntity = null;
                hitTicksLeft = 0;
            }
        }
    }

    private void refreshTarget() {
        String source = targetSource.get();
        if ("Crosshair".equals(source)) {
            Entity targeted = mc().targetedEntity;
            if (targeted != null && targeted.isAlive()) {
                hitEntity = targeted;
                hitTicksLeft = (int) Math.round(durationTicks.get().doubleValue());
            }
            return;
        }
        if ("Closest".equals(source)) {
            double maxSq = range.get() * range.get();
            Entity closest = null;
            double best = maxSq;
            for (Entity entity : mc().world.getEntities()) {
                if (!(entity instanceof LivingEntity) || entity == mc().player || entity.isRemoved()) {
                    continue;
                }
                double dist = mc().player.squaredDistanceTo(entity);
                if (dist < best) {
                    best = dist;
                    closest = entity;
                }
            }
            if (closest != null) {
                hitEntity = closest;
                hitTicksLeft = (int) Math.round(durationTicks.get().doubleValue());
            }
        }
    }

    @Override
    public void onDisable() {
        hitEntity = null;
        hitTicksLeft = 0;
    }

    @Override
    public void renderWorld(WorldRenderContext context) {
        if (hitTicksLeft <= 0 || hitEntity == null || hitEntity.isRemoved() || context.camera() == null) {
            return;
        }

        float fade = MathHelper.clamp((float) hitTicksLeft / (float) Math.max(1.0, durationTicks.get()), 0.0f, 1.0f);
        int a = (int) (alpha.get().floatValue() * 255.0f * fade);
        if (a <= 0) {
            return;
        }

        int red = (int) (r.get().floatValue() * 255);
        int green = (int) (g.get().floatValue() * 255);
        int blue = (int) (b.get().floatValue() * 255);

        Vec3d cam = context.camera().getPos();
        Matrix4f matrix = context.matrixStack().peek().getPositionMatrix();
        double tickDelta = context.tickCounter().getTickDelta(true);
        double ex = MathHelper.lerp(tickDelta, hitEntity.lastRenderX, hitEntity.getX()) - cam.x;
        double ey = MathHelper.lerp(tickDelta, hitEntity.lastRenderY, hitEntity.getY()) - cam.y;
        double ez = MathHelper.lerp(tickDelta, hitEntity.lastRenderZ, hitEntity.getZ()) - cam.z;

        float baseR = ringRadius.get().floatValue() * (1.0f + (1.0f - fade) * 0.12f);
        float phase = (float) (System.currentTimeMillis() / 1000.0 * spinSpeed.get());
        int layers = rings.get().intValue();
        String m = mode.get();

        WorldRenderUtil.beginLines(lineWidth.get().floatValue());

        if ("Box".equals(m)) {
            Box box = hitEntity.getBoundingBox().expand(0.08);
            WorldRenderUtil.drawBox(matrix, box, cam, red, green, blue, a);
        } else if ("Souls".equals(m)) {
            int ghosts = layers + 3;
            for (int i = 0; i < ghosts; i++) {
                float t = (float) i / ghosts;
                float gy = (float) ey + hitEntity.getHeight() * (0.15f + t * 0.75f);
                float gr = baseR * (0.55f + t * 0.25f);
                int ga = (int) (a * (0.35f + 0.65f * (1.0f - t * 0.5f)));
                WorldRenderUtil.drawVerticalRing(matrix, ex, gy, ez, gr, phase + i * 1.1f, 48, red, green, blue, ga);
            }
            WorldRenderUtil.drawRing(matrix, ex, (float) ey + hitEntity.getHeight() * 0.05f, ez, baseR * 1.1f, -phase, 64,
                    red, green, blue, (int) (a * 0.7f));
        } else if ("Ghost".equals(m)) {
            for (int i = 0; i < layers + 2; i++) {
                float ly = (float) ey + i * 0.14f;
                int ga = (int) (a * Math.max(0.1f, 1.0f - i * 0.12f));
                WorldRenderUtil.drawRing(matrix, ex, ly, ez, baseR * (0.9f + i * 0.04f), phase * 0.5f + i * 0.4f, 64,
                        red, green, blue, ga);
            }
        } else if ("Ring".equals(m)) {
            WorldRenderUtil.drawRing(matrix, ex, (float) ey + hitEntity.getHeight() * 0.9f, ez, baseR, phase, 72,
                    red, green, blue, a);
        } else if ("Helix".equals(m)) {
            float height = hitEntity.getHeight();
            for (int i = 0; i < 22; i++) {
                float t = i / 21.0f;
                float y = (float) ey + height * t;
                float ring = baseR * (0.78f + 0.2f * (float) Math.sin(phase + t * 6.0f));
                float localPhase = phase + t * 10.0f;
                int ha = (int) (a * (0.55f + 0.45f * (1.0f - t)));
                WorldRenderUtil.drawRing(matrix, ex, y, ez, ring, localPhase, 28, red, green, blue, ha);
            }
        } else if ("Pulse".equals(m)) {
            float pulse = 0.5f + 0.5f * (float) Math.sin(phase * 1.6f);
            float radius = baseR * (0.75f + pulse * 0.65f);
            int pa = (int) (a * (0.6f + pulse * 0.4f));
            WorldRenderUtil.drawRing(matrix, ex, (float) ey + hitEntity.getHeight() * 0.5f, ez, radius, phase, 80, red, green, blue, pa);
            WorldRenderUtil.drawVerticalRing(matrix, ex, (float) ey + hitEntity.getHeight() * 0.5f, ez, radius * 0.85f, -phase * 0.9f, 80, red, green, blue, pa);
        } else {
            for (int i = 0; i < layers; i++) {
                float ry = (float) ey + hitEntity.getHeight() * (0.2f + i * 0.18f);
                int ra = (int) (a * (1.0f - i * 0.12f));
                WorldRenderUtil.drawRing(matrix, ex, ry, ez, baseR * (1.0f + i * 0.05f), phase + i * 0.85f, 72,
                        red, green, blue, Math.max(25, ra));
            }
        }

        WorldRenderUtil.endLines();
    }
}
