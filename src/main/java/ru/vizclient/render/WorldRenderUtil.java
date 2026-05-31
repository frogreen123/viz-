package ru.vizclient.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public final class WorldRenderUtil {
    private WorldRenderUtil() {
    }

    public static void beginLines(float width) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.lineWidth(width);
    }

    public static void endLines() {
        RenderSystem.disableBlend();
        RenderSystem.lineWidth(1.0f);
    }

    public static void drawRing(Matrix4f matrix, double cx, float cy, double cz, float radius, float phase, int segments,
                                int r, int g, int b, int a) {
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);
        for (int i = 0; i <= segments; i++) {
            double ang = (Math.PI * 2.0) * ((double) i / segments) + phase;
            float dx = (float) (Math.cos(ang) * radius);
            float dz = (float) (Math.sin(ang) * radius);
            buffer.vertex(matrix, (float) cx + dx, cy, (float) cz + dz).color(r, g, b, a);
        }
        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    public static void drawVerticalRing(Matrix4f matrix, double cx, double cy, double cz, float radius, float phase,
                                        int segments, int r, int g, int b, int a) {
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);
        for (int i = 0; i <= segments; i++) {
            double ang = (Math.PI * 2.0) * ((double) i / segments) + phase;
            float dy = (float) (Math.sin(ang) * radius);
            float dz = (float) (Math.cos(ang) * radius);
            buffer.vertex(matrix, (float) cx, (float) cy + dy, (float) cz + dz).color(r, g, b, a);
        }
        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    public static void drawBox(Matrix4f matrix, Box box, Vec3d cam, int r, int g, int b, int a) {
        float minX = (float) (box.minX - cam.x);
        float minY = (float) (box.minY - cam.y);
        float minZ = (float) (box.minZ - cam.z);
        float maxX = (float) (box.maxX - cam.x);
        float maxY = (float) (box.maxY - cam.y);
        float maxZ = (float) (box.maxZ - cam.z);

        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        line(buffer, matrix, minX, minY, minZ, maxX, minY, minZ, r, g, b, a);
        line(buffer, matrix, maxX, minY, minZ, maxX, minY, maxZ, r, g, b, a);
        line(buffer, matrix, maxX, minY, maxZ, minX, minY, maxZ, r, g, b, a);
        line(buffer, matrix, minX, minY, maxZ, minX, minY, minZ, r, g, b, a);

        line(buffer, matrix, minX, maxY, minZ, maxX, maxY, minZ, r, g, b, a);
        line(buffer, matrix, maxX, maxY, minZ, maxX, maxY, maxZ, r, g, b, a);
        line(buffer, matrix, maxX, maxY, maxZ, minX, maxY, maxZ, r, g, b, a);
        line(buffer, matrix, minX, maxY, maxZ, minX, maxY, minZ, r, g, b, a);

        line(buffer, matrix, minX, minY, minZ, minX, maxY, minZ, r, g, b, a);
        line(buffer, matrix, maxX, minY, minZ, maxX, maxY, minZ, r, g, b, a);
        line(buffer, matrix, maxX, minY, maxZ, maxX, maxY, maxZ, r, g, b, a);
        line(buffer, matrix, minX, minY, maxZ, minX, maxY, maxZ, r, g, b, a);
        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    public static void drawLine(Matrix4f matrix, float x1, float y1, float z1, float x2, float y2, float z2,
                                int r, int g, int b, int a) {
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        buffer.vertex(matrix, x1, y1, z1).color(r, g, b, a);
        buffer.vertex(matrix, x2, y2, z2).color(r, g, b, a);
        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    private static void line(BufferBuilder buffer, Matrix4f matrix, float x1, float y1, float z1,
                             float x2, float y2, float z2, int r, int g, int b, int a) {
        buffer.vertex(matrix, x1, y1, z1).color(r, g, b, a);
        buffer.vertex(matrix, x2, y2, z2).color(r, g, b, a);
    }
}
