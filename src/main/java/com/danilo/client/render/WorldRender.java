package com.danilo.client.render;

import com.danilo.client.module.Module;
import com.danilo.client.module.Modules;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public class WorldRender {

    public static void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;
        MatrixStack ms = ctx.matrixStack();
        if (ms == null) return;
        Vec3d cam = ctx.camera().getPos();
        float td = ctx.tickDelta();

        if (Modules.HITBOX.enabled) drawHitboxes(mc, ms, cam, td);
        if (Modules.HEALTH.enabled) drawHealth(mc, ms, cam, td);
        if (Modules.HALO.enabled && !mc.options.getPerspective().isFirstPerson()) drawHalo(mc, ms, cam, td);
    }

    // ---------- estado de render ----------
    private static void begin3d(boolean depth) {
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        if (depth) RenderSystem.enableDepthTest(); else RenderSystem.disableDepthTest();
    }

    private static void end3d() {
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static double lerp(float td, double prev, double cur) {
        return MathHelper.lerp((double) td, prev, cur);
    }

    // ---------- hitbox ----------
    private static void drawHitboxes(MinecraftClient mc, MatrixStack ms, Vec3d cam, float td) {
        Module m = Modules.HITBOX;
        boolean all = m.b("todos");
        float th = m.f("grossura") * 0.006f;
        int r = (int) m.f("r"), g = (int) m.f("g"), b = (int) m.f("b"), a = (int) m.f("a");

        List<Box> boxes = new ArrayList<>();
        for (Entity e : mc.world.getEntities()) {
            if (e == mc.player || !(e instanceof LivingEntity)) continue;
            if (!all && !(e instanceof PlayerEntity)) continue;
            if (e.squaredDistanceTo(mc.player) > 128 * 128) continue;
            double ox = lerp(td, e.prevX, e.getX()) - e.getX();
            double oy = lerp(td, e.prevY, e.getY()) - e.getY();
            double oz = lerp(td, e.prevZ, e.getZ()) - e.getZ();
            boxes.add(e.getBoundingBox().offset(ox - cam.x, oy - cam.y, oz - cam.z));
        }
        if (boxes.isEmpty()) return;

        Matrix4f mat = ms.peek().getPositionMatrix();
        begin3d(!m.b("paredes"));
        BufferBuilder bb = Tessellator.getInstance().getBuffer();
        bb.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        for (Box box : boxes) box(bb, mat, box, th, r, g, b, a);
        BufferRenderer.drawWithGlobalProgram(bb.end());
        end3d();
    }

    private static void box(BufferBuilder bb, Matrix4f m, Box b, float th, int r, int g, int bl, int a) {
        double[] xs = {b.minX, b.maxX}, ys = {b.minY, b.maxY}, zs = {b.minZ, b.maxZ};
        for (int i = 0; i < 2; i++)
            for (int j = 0; j < 2; j++)
                for (int k = 0; k < 2; k++) {
                    if (i == 0) line(bb, m, xs[0], ys[j], zs[k], xs[1], ys[j], zs[k], th, r, g, bl, a);
                    if (j == 0) line(bb, m, xs[i], ys[0], zs[k], xs[i], ys[1], zs[k], th, r, g, bl, a);
                    if (k == 0) line(bb, m, xs[i], ys[j], zs[0], xs[i], ys[j], zs[1], th, r, g, bl, a);
                }
    }

    /** Linha grossa: um retangulo virado para a camera (as coordenadas ja sao relativas a camera). */
    private static void line(BufferBuilder bb, Matrix4f m, double ax, double ay, double az,
                             double bx, double by, double bz, float th, int r, int g, int bl, int a) {
        double dx = bx - ax, dy = by - ay, dz = bz - az;
        double mx = (ax + bx) / 2, my = (ay + by) / 2, mz = (az + bz) / 2;
        double sx = dy * mz - dz * my, sy = dz * mx - dx * mz, sz = dx * my - dy * mx;
        double len = Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (len < 1e-9) return;
        double k = th / 2.0 / len;
        sx *= k; sy *= k; sz *= k;
        bb.vertex(m, (float) (ax - sx), (float) (ay - sy), (float) (az - sz)).color(r, g, bl, a).next();
        bb.vertex(m, (float) (ax + sx), (float) (ay + sy), (float) (az + sz)).color(r, g, bl, a).next();
        bb.vertex(m, (float) (bx + sx), (float) (by + sy), (float) (bz + sz)).color(r, g, bl, a).next();
        bb.vertex(m, (float) (bx - sx), (float) (by - sy), (float) (bz - sz)).color(r, g, bl, a).next();
    }

    // ---------- aureola ----------
    private static void drawHalo(MinecraftClient mc, MatrixStack ms, Vec3d cam, float td) {
        Module m = Modules.HALO;
        Entity p = mc.player;
        double cx = lerp(td, p.prevX, p.getX()) - cam.x;
        double cy = lerp(td, p.prevY, p.getY()) + p.getHeight() + m.f("altura") - cam.y;
        double cz = lerp(td, p.prevZ, p.getZ()) - cam.z;
        double radius = m.f("raio");
        int r = (int) m.f("r"), g = (int) m.f("g"), b = (int) m.f("b");

        Matrix4f mat = ms.peek().getPositionMatrix();
        begin3d(true);
        BufferBuilder bb = Tessellator.getInstance().getBuffer();
        bb.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        int seg = 32;
        for (int i = 0; i < seg; i++) {
            double a1 = Math.PI * 2 * i / seg, a2 = Math.PI * 2 * (i + 1) / seg;
            line(bb, mat, cx + Math.cos(a1) * radius, cy, cz + Math.sin(a1) * radius,
                    cx + Math.cos(a2) * radius, cy, cz + Math.sin(a2) * radius, 0.03f, r, g, b, 230);
        }
        BufferRenderer.drawWithGlobalProgram(bb.end());
        end3d();
    }

    // ---------- barra de vida ----------
    private static final java.util.Map<java.util.UUID, Float> GHOST = new java.util.HashMap<>();
    private static long lastNs = System.nanoTime();

    private static void drawHealth(MinecraftClient mc, MatrixStack ms, Vec3d cam, float td) {
        Module m = Modules.HEALTH;
        float w = m.f("largura"), h = m.f("altura");
        float scale = m.f("escala");
        int bgAlpha = (int) m.f("fundo");
        double maxDist = m.f("distancia");
        boolean through = m.b("paredes"), number = m.b("numero");
        boolean outline = m.b("contorno"), dyn = m.b("cor_dinamica"), trail = m.b("rastro_dano");
        TextRenderer tr = mc.textRenderer;
        VertexConsumerProvider.Immediate imm = mc.getBufferBuilders().getEntityVertexConsumers();

        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - lastNs) / 1_000_000_000f);
        lastNs = now;
        if (GHOST.size() > 256) GHOST.clear();

        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof PlayerEntity player) || e == mc.player) continue;
            if (player.isInvisible() || e.squaredDistanceTo(mc.player) > maxDist * maxDist) continue;

            float max = Math.max(1f, player.getMaxHealth());
            float pct = MathHelper.clamp(player.getHealth() / max, 0f, 1f);
            float ghost = GHOST.getOrDefault(e.getUuid(), pct);
            ghost = ghost > pct ? Math.max(pct, ghost - dt * 0.5f) : pct;
            GHOST.put(e.getUuid(), ghost);

            double x = lerp(td, e.prevX, e.getX()) - cam.x;
            double y = lerp(td, e.prevY, e.getY()) + e.getHeight() + m.f("offset") - cam.y;
            double z = lerp(td, e.prevZ, e.getZ()) - cam.z;

            ms.push();
            ms.translate(x, y, z);
            ms.multiply(mc.getEntityRenderDispatcher().getRotation());
            float s = 0.025f * scale;
            ms.scale(-s, -s, s);
            Matrix4f mat = ms.peek().getPositionMatrix();

            int topC, botC;
            if (dyn) {
                float hue = pct * 0.33f;
                topC = MathHelper.hsvToRgb(hue, 0.55f, 1.0f);
                botC = MathHelper.hsvToRgb(hue, 0.85f, 0.75f);
            } else {
                topC = 0x6EFF6E;
                botC = 0x28B93C;
            }

            begin3d(!through);
            BufferBuilder bb = Tessellator.getInstance().getBuffer();
            bb.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
            // moldura escura (so as bordas, o meio continua transparente)
            quad(bb, mat, -w / 2 - 1, -h - 1, w / 2 + 1, -h, 0, 0, 0, 190);
            quad(bb, mat, -w / 2 - 1, 0, w / 2 + 1, 1, 0, 0, 0, 190);
            quad(bb, mat, -w / 2 - 1, -h, -w / 2, 0, 0, 0, 0, 190);
            quad(bb, mat, w / 2, -h, w / 2 + 1, 0, 0, 0, 0, 190);
            // fundo (parte sem vida fica transparente)
            quad(bb, mat, -w / 2, -h, w / 2, 0, 15, 15, 15, bgAlpha);
            // rastro de dano (branco, encolhe devagar)
            if (trail && ghost > pct) quad(bb, mat, -w / 2 + w * pct, -h, -w / 2 + w * ghost, 0, 255, 255, 255, 190);
            // vida atual com degrade e brilho
            if (pct > 0) {
                float fx = -w / 2 + w * pct;
                vquad(bb, mat, -w / 2, -h, fx, 0,
                        (topC >> 16) & 255, (topC >> 8) & 255, topC & 255,
                        (botC >> 16) & 255, (botC >> 8) & 255, botC & 255, 235);
                quad(bb, mat, -w / 2, -h, fx, -h + 1, 255, 255, 255, 80);
            }
            BufferRenderer.drawWithGlobalProgram(bb.end());
            end3d();

            if (number) {
                String txt = String.valueOf((int) Math.ceil(player.getHealth()));
                float tx = -tr.getWidth(txt) / 2f, ty = -h + (h - 8) / 2f;
                TextRenderer.TextLayerType layer = through
                        ? TextRenderer.TextLayerType.SEE_THROUGH : TextRenderer.TextLayerType.NORMAL;
                if (outline) {
                    float[][] offs = {{-0.7f, 0}, {0.7f, 0}, {0, -0.7f}, {0, 0.7f}};
                    for (float[] o : offs)
                        tr.draw(txt, tx + o[0], ty + o[1], 0xFFFFFFFF, false, mat, imm, layer, 0, 0xF000F0);
                }
                tr.draw(txt, tx, ty, 0xFF000000, false, mat, imm, layer, 0, 0xF000F0);
                imm.draw();
            }
            ms.pop();
        }
    }

    private static void quad(BufferBuilder bb, Matrix4f m, float x1, float y1, float x2, float y2,
                             int r, int g, int b, int a) {
        bb.vertex(m, x1, y2, 0).color(r, g, b, a).next();
        bb.vertex(m, x2, y2, 0).color(r, g, b, a).next();
        bb.vertex(m, x2, y1, 0).color(r, g, b, a).next();
        bb.vertex(m, x1, y1, 0).color(r, g, b, a).next();
    }

    /** Retangulo com degrade vertical (cima -> baixo). */
    private static void vquad(BufferBuilder bb, Matrix4f m, float x1, float y1, float x2, float y2,
                              int tr, int tg, int tb, int br, int bg, int bbl, int a) {
        bb.vertex(m, x1, y2, 0).color(br, bg, bbl, a).next();
        bb.vertex(m, x2, y2, 0).color(br, bg, bbl, a).next();
        bb.vertex(m, x2, y1, 0).color(tr, tg, tb, a).next();
        bb.vertex(m, x1, y1, 0).color(tr, tg, tb, a).next();
    }
}
