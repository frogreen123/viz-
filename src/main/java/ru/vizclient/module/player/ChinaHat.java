package ru.vizclient.module.player;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import ru.vizclient.module.Category;
import ru.vizclient.module.Module;
import ru.vizclient.module.WorldRenderable;
import ru.vizclient.render.WorldRenderUtil;

public class ChinaHat extends Module implements WorldRenderable {
    public ChinaHat() {
        super("ChinaHat", "Неоновая шляпа над головой", Category.PLAYER);
    }

    @Override
    public void renderWorld(WorldRenderContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.getPerspective().isFirstPerson() || context.camera() == null) return;

        Vec3d cam = context.camera().getPos();
        Matrix4f matrix = context.matrixStack().peek().getPositionMatrix();

        double px = mc.player.getX() - cam.x;
        double py = mc.player.getY() - cam.y + mc.player.getHeight() + 0.15;
        double pz = mc.player.getZ() - cam.z;

        float radius = 0.45f;
        float height = 0.5f;
        int segments = 32;
        int layers = 8;
        float phase = (float) (System.currentTimeMillis() / 800.0);

        WorldRenderUtil.beginLines(2.0f);

        for (int l = 0; l < layers; l++) {
            float t = (float) l / (layers - 1);
            float r = radius * (1.0f - t * 0.95f);
            float y = (float) py + t * height;
            int alpha = (int) (200 * (1.0f - t * 0.5f));
            int red = (int) MathHelper.lerp(t, 255, 120);
            int green = (int) MathHelper.lerp(t, 100, 220);
            int blue = (int) MathHelper.lerp(t, 200, 255);

            WorldRenderUtil.drawRing(matrix, px, y, pz, r, phase + t * 2.0f, segments, red, green, blue, alpha);
        }

        // top dot
        WorldRenderUtil.endLines();
    }
}
