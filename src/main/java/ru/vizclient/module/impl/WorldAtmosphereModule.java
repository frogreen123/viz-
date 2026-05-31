package ru.vizclient.module.impl;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import ru.vizclient.module.Category;
import ru.vizclient.module.Module;
import ru.vizclient.module.WorldRenderable;
import ru.vizclient.module.setting.BoolSetting;
import ru.vizclient.module.setting.NumberSetting;
import ru.vizclient.render.WorldRenderUtil;

public class WorldAtmosphereModule extends Module implements WorldRenderable {
    private final BoolSetting fogRings = registerSetting(new BoolSetting("fogRings", "Fog Rings", true));
    private final BoolSetting ambientParticles = registerSetting(new BoolSetting("ambientParticles", "Ambient Particles", true));
    private final BoolSetting entityParticles = registerSetting(new BoolSetting("entityParticles", "Entity Particles", true));
    private final NumberSetting radius = registerSetting(new NumberSetting("radius", "Fog Radius", 3.4, 1.0, 9.0, 0.1));
    private final NumberSetting rings = registerSetting(new NumberSetting("rings", "Fog Layers", 6.0, 1.0, 14.0, 1.0));
    private final NumberSetting density = registerSetting(new NumberSetting("density", "Particle Density", 5.0, 1.0, 20.0, 1.0));
    private final NumberSetting alpha = registerSetting(new NumberSetting("alpha", "Fog Alpha", 0.3, 0.05, 1.0, 0.05));

    public WorldAtmosphereModule() {
        super("World Atmosphere", "Туман и дополнительные частицы в мире", Category.RENDER);
    }

    @Override
    public void onTick() {
        if (mc().world == null || mc().player == null) {
            return;
        }
        if (ambientParticles.get()) {
            spawnAmbientParticles();
        }
        if (entityParticles.get()) {
            spawnEntityParticles();
        }
    }

    @Override
    public void renderWorld(WorldRenderContext context) {
        if (!fogRings.get() || mc().player == null || context.camera() == null) {
            return;
        }
        Vec3d cam = context.camera().getPos();
        Matrix4f matrix = context.matrixStack().peek().getPositionMatrix();
        Vec3d p = mc().player.getPos();
        double ex = p.x - cam.x;
        double ey = p.y - cam.y + 0.1;
        double ez = p.z - cam.z;

        int layerCount = rings.get().intValue();
        float baseR = radius.get().floatValue();
        float phase = (float) (System.currentTimeMillis() / 1000.0);
        int baseAlpha = (int) (alpha.get() * 255.0);

        WorldRenderUtil.beginLines(1.1f);
        for (int i = 0; i < layerCount; i++) {
            float t = (float) i / Math.max(1.0f, layerCount - 1.0f);
            float ringR = baseR * (0.68f + t * 0.55f);
            float y = (float) ey + t * 1.2f;
            int a = (int) (baseAlpha * (1.0f - t * 0.7f));
            int red = 120;
            int green = (int) MathHelper.lerp(t, 160.0f, 220.0f);
            int blue = 255;
            WorldRenderUtil.drawRing(matrix, ex, y, ez, ringR, phase * 0.4f + t, 54, red, green, blue, Math.max(18, a));
        }
        WorldRenderUtil.endLines();
    }

    private void spawnAmbientParticles() {
        int amount = density.get().intValue();
        for (int i = 0; i < amount; i++) {
            double ox = (mc().world.random.nextDouble() - 0.5) * radius.get() * 2.0;
            double oy = mc().world.random.nextDouble() * 1.8;
            double oz = (mc().world.random.nextDouble() - 0.5) * radius.get() * 2.0;
            mc().world.addParticle(
                    ParticleTypes.END_ROD,
                    mc().player.getX() + ox,
                    mc().player.getY() + oy,
                    mc().player.getZ() + oz,
                    0.0,
                    0.002 + mc().world.random.nextDouble() * 0.006,
                    0.0
            );
        }
    }

    private void spawnEntityParticles() {
        double maxSq = radius.get() * radius.get() * 1.8;
        for (Entity entity : mc().world.getEntities()) {
            if (!(entity instanceof LivingEntity) || entity == mc().player || entity.isRemoved()) {
                continue;
            }
            if (mc().player.squaredDistanceTo(entity) > maxSq || mc().world.random.nextFloat() > 0.2f) {
                continue;
            }
            mc().world.addParticle(
                    ParticleTypes.ENCHANT,
                    entity.getX(),
                    entity.getY() + entity.getHeight() * 0.65,
                    entity.getZ(),
                    (mc().world.random.nextDouble() - 0.5) * 0.02,
                    0.01,
                    (mc().world.random.nextDouble() - 0.5) * 0.02
            );
        }
    }
}
