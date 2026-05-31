package ru.vizclient.module.impl;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import ru.vizclient.module.Category;
import ru.vizclient.module.Module;
import ru.vizclient.module.WorldRenderable;
import ru.vizclient.module.setting.NumberSetting;
import ru.vizclient.render.WorldRenderUtil;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ProjectileTrailModule extends Module implements WorldRenderable {
    private final NumberSetting maxPoints = registerSetting(new NumberSetting("maxPoints", "Trail Length", 24.0, 6.0, 64.0, 1.0));
    private final Map<UUID, LinkedList<Vec3d>> trails = new HashMap<>();

    public ProjectileTrailModule() {
        super("Projectile Trail", "След за снарядами", Category.RENDER);
    }

    @Override
    public void onTick() {
        if (mc().world == null) {
            return;
        }
        int max = maxPoints.get().intValue();
        for (Entity e : mc().world.getEntities()) {
            if (!(e instanceof ProjectileEntity)) {
                continue;
            }
            UUID id = e.getUuid();
            trails.computeIfAbsent(id, k -> new LinkedList<>()).addLast(e.getPos());
            LinkedList<Vec3d> list = trails.get(id);
            while (list.size() > max) {
                list.removeFirst();
            }
        }
        Iterator<Map.Entry<UUID, LinkedList<Vec3d>>> it = trails.entrySet().iterator();
        while (it.hasNext()) {
            UUID id = it.next().getKey();
            boolean found = false;
            for (Entity e : mc().world.getEntities()) {
                if (e.getUuid().equals(id)) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                it.remove();
            }
        }
    }

    @Override
    public void onDisable() {
        trails.clear();
    }

    @Override
    public void renderWorld(WorldRenderContext context) {
        if (context.camera() == null) {
            return;
        }
        Vec3d cam = context.camera().getPos();
        Matrix4f matrix = context.matrixStack().peek().getPositionMatrix();

        WorldRenderUtil.beginLines(1.2f);
        for (Map.Entry<UUID, LinkedList<Vec3d>> entry : trails.entrySet()) {
            List<Vec3d> pts = entry.getValue();
            if (pts.size() < 2) {
                continue;
            }
            int r = 200, g = 220, b = 255;
            Entity ent = findEntity(entry.getKey());
            if (ent instanceof EnderPearlEntity) {
                r = 120;
                g = 200;
                b = 255;
            }
            Vec3d prev = null;
            int i = 0;
            for (Vec3d p : pts) {
                if (prev != null) {
                    float t = (float) i / pts.size();
                    int a = (int) (80 + 175 * t);
                    WorldRenderUtil.drawLine(matrix,
                            (float) (prev.x - cam.x), (float) (prev.y - cam.y), (float) (prev.z - cam.z),
                            (float) (p.x - cam.x), (float) (p.y - cam.y), (float) (p.z - cam.z),
                            r, g, b, a);
                }
                prev = p;
                i++;
            }
        }
        WorldRenderUtil.endLines();
    }

    private Entity findEntity(UUID id) {
        if (mc().world == null) {
            return null;
        }
        for (Entity e : mc().world.getEntities()) {
            if (e.getUuid().equals(id)) {
                return e;
            }
        }
        return null;
    }
}
