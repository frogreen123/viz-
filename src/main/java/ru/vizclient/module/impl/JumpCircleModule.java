package ru.vizclient.module.impl;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import ru.vizclient.module.Category;
import ru.vizclient.module.Module;
import ru.vizclient.module.WorldRenderable;
import ru.vizclient.module.setting.NumberSetting;
import ru.vizclient.render.WorldRenderUtil;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class JumpCircleModule extends Module implements WorldRenderable {
    private final NumberSetting radius = registerSetting(new NumberSetting("radius", "Radius", 0.55, 0.2, 1.5, 0.05));
    private final NumberSetting lifetime = registerSetting(new NumberSetting("lifetime", "Lifetime Ticks", 18.0, 5.0, 60.0, 1.0));

    private boolean wasOnGround = true;
    private final List<JumpRing> rings = new ArrayList<>();

    public JumpCircleModule() {
        super("Jump Circle", "Круг при прыжке", Category.RENDER);
    }

    @Override
    public void onTick() {
        if (mc().player == null) {
            return;
        }
        boolean onGround = mc().player.isOnGround();
        if (wasOnGround && !onGround && mc().player.getVelocity().y > 0) {
            rings.add(new JumpRing(mc().player.getPos(), lifetime.get().intValue()));
        }
        wasOnGround = onGround;

        Iterator<JumpRing> it = rings.iterator();
        while (it.hasNext()) {
            JumpRing ring = it.next();
            ring.ticksLeft--;
            if (ring.ticksLeft <= 0) {
                it.remove();
            }
        }
    }

    @Override
    public void onDisable() {
        rings.clear();
    }

    @Override
    public void renderWorld(WorldRenderContext context) {
        if (context.camera() == null || rings.isEmpty()) {
            return;
        }
        Vec3d cam = context.camera().getPos();
        Matrix4f matrix = context.matrixStack().peek().getPositionMatrix();
        int maxLife = Math.max(1, lifetime.get().intValue());

        WorldRenderUtil.beginLines(1.5f);
        for (JumpRing ring : rings) {
            float fade = (float) ring.ticksLeft / maxLife;
            int a = (int) (220 * fade);
            float r = radius.get().floatValue() * (0.7f + 0.3f * (1.0f - fade));
            float phase = (float) (System.currentTimeMillis() / 400.0);
            WorldRenderUtil.drawRing(matrix, ring.pos.x - cam.x, (float) (ring.pos.y - cam.y + 0.02), ring.pos.z - cam.z,
                    r, phase, 56, 157, 108, 255, a);
        }
        WorldRenderUtil.endLines();
    }

    private static final class JumpRing {
        final Vec3d pos;
        int ticksLeft;

        JumpRing(Vec3d pos, int ticksLeft) {
            this.pos = pos;
            this.ticksLeft = ticksLeft;
        }
    }
}
