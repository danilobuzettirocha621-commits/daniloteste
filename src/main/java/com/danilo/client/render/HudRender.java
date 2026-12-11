package com.danilo.client.render;

import com.danilo.client.gui.Ui;
import com.danilo.client.module.Module;
import com.danilo.client.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class HudRender {
    private static int frames, fps;
    private static long lastFps = System.currentTimeMillis();
    private static final float[] KEY_ANIM = new float[7];
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public static void render(DrawContext ctx, float tickDelta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;

        long now = System.currentTimeMillis();
        frames++;
        if (now - lastFps >= 1000) { fps = frames; frames = 0; lastFps = now; }

        TextRenderer tr = mc.textRenderer;
        if (Modules.FPS.enabled) text(ctx, tr, Modules.FPS, fps + " FPS");
        if (Modules.CPS.enabled) text(ctx, tr, Modules.CPS, "CPS: " + Cps.left() + " | " + Cps.right());
        if (Modules.PING.enabled) text(ctx, tr, Modules.PING, ping(mc) + " ms");
        if (Modules.COORDS.enabled) {
            String dir = mc.player.getHorizontalFacing().asString();
            text(ctx, tr, Modules.COORDS, "XYZ: " + (int) Math.floor(mc.player.getX()) + " "
                    + (int) Math.floor(mc.player.getY()) + " " + (int) Math.floor(mc.player.getZ()) + " (" + dir + ")");
        }
        if (Modules.CLOCK.enabled) text(ctx, tr, Modules.CLOCK, LocalTime.now().format(TIME_FMT));
        if (Modules.ARMOR.enabled) armor(ctx, tr, mc);
        if (Modules.EFFECTS.enabled) effects(ctx, tr, mc);
        if (Modules.ITEMS.enabled) items(ctx, tr, mc);
        if (Modules.KEYS.enabled) keys(ctx, tr, mc);
        if (Modules.CROSSHAIR.enabled && mc.currentScreen == null
                && mc.options.getPerspective().isFirstPerson()) crosshair(ctx);
    }

    private static int ping(MinecraftClient mc) {
        if (mc.getNetworkHandler() == null) return 0;
        PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        return e == null ? 0 : e.getLatency();
    }

    /** Posiciona e escala o bloco na tela. Empilha a matriz; chame end() depois. */
    private static void begin(DrawContext ctx, Module m, int w, int h) {
        float sc = m.f("escala");
        int sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();
        int x = (int) (m.f("x") / 100f * sw), y = (int) (m.f("y") / 100f * sh);
        x = Math.max(0, Math.min(x, (int) (sw - w * sc)));
        y = Math.max(0, Math.min(y, (int) (sh - h * sc)));
        MatrixStack ms = ctx.getMatrices();
        ms.push();
        ms.translate(x, y, 0);
        ms.scale(sc, sc, 1f);
    }

    private static void end(DrawContext ctx) { ctx.getMatrices().pop(); }

    private static void text(DrawContext ctx, TextRenderer tr, Module m, String s) {
        int w = tr.getWidth(s) + 6, h = 13;
        begin(ctx, m, w, h);
        if (m.b("fundo")) ctx.fill(0, 0, w, h, 0x66000000);
        ctx.drawText(tr, s, 3, 3, 0xFFFFFFFF, true);
        end(ctx);
    }

    private static void armor(DrawContext ctx, TextRenderer tr, MinecraftClient mc) {
        Module m = Modules.ARMOR;
        List<ItemStack> list = new ArrayList<>();
        for (int i = 3; i >= 0; i--) {
            ItemStack st = mc.player.getInventory().getArmorStack(i);
            if (!st.isEmpty()) list.add(st);
        }
        if (list.isEmpty()) return;
        int w = 46, h = list.size() * 18 + 2;
        begin(ctx, m, w, h);
        if (m.b("fundo")) ctx.fill(0, 0, w, h, 0x66000000);
        for (int j = 0; j < list.size(); j++) {
            ItemStack st = list.get(j);
            ctx.drawItem(st, 2, j * 18 + 2);
            if (st.isDamageable()) {
                int left = st.getMaxDamage() - st.getDamage();
                float pct = left / (float) st.getMaxDamage();
                int col = 0xFF000000 | MathHelper.hsvToRgb(pct * 0.33f, 0.8f, 1f);
                ctx.drawText(tr, String.valueOf(left), 22, j * 18 + 6, col, true);
            }
        }
        end(ctx);
    }

    private static void effects(DrawContext ctx, TextRenderer tr, MinecraftClient mc) {
        Module m = Modules.EFFECTS;
        List<String> lines = new ArrayList<>();
        for (StatusEffectInstance e : mc.player.getStatusEffects()) {
            String name = e.getEffectType().getName().getString();
            if (e.getAmplifier() > 0) name += " " + (e.getAmplifier() + 1);
            int sec = e.getDuration() / 20;
            String time = (e.getDuration() < 0 || sec > 3600) ? "**" : String.format("%d:%02d", sec / 60, sec % 60);
            lines.add(name + "  " + time);
        }
        if (lines.isEmpty()) return;
        int w = 0;
        for (String l : lines) w = Math.max(w, tr.getWidth(l));
        w += 8;
        int h = lines.size() * 11 + 4;
        begin(ctx, m, w, h);
        if (m.b("fundo")) ctx.fill(0, 0, w, h, 0x66000000);
        for (int i = 0; i < lines.size(); i++) ctx.drawText(tr, lines.get(i), 4, 3 + i * 11, 0xFFFFFFFF, true);
        end(ctx);
    }

    private static void items(DrawContext ctx, TextRenderer tr, MinecraftClient mc) {
        Module m = Modules.ITEMS;
        Object[][] defs = {
                {"totem", Items.TOTEM_OF_UNDYING}, {"gapple", Items.GOLDEN_APPLE},
                {"perola", Items.ENDER_PEARL}, {"pocao", Items.SPLASH_POTION}, {"cristal", Items.END_CRYSTAL}};
        List<Item> list = new ArrayList<>();
        for (Object[] d : defs) if (m.b((String) d[0])) list.add((Item) d[1]);
        if (list.isEmpty()) return;
        int w = 46, h = list.size() * 18 + 2;
        begin(ctx, m, w, h);
        if (m.b("fundo")) ctx.fill(0, 0, w, h, 0x66000000);
        for (int i = 0; i < list.size(); i++) {
            int n = mc.player.getInventory().count(list.get(i));
            ctx.drawItem(new ItemStack(list.get(i)), 2, i * 18 + 2);
            ctx.drawText(tr, "x" + n, 22, i * 18 + 6, n > 0 ? 0xFFFFFFFF : 0xFF777777, true);
        }
        end(ctx);
    }

    private static void keys(DrawContext ctx, TextRenderer tr, MinecraftClient mc) {
        Module m = Modules.KEYS;
        GameOptions o = mc.options;
        boolean[] down = {o.forwardKey.isPressed(), o.leftKey.isPressed(), o.backKey.isPressed(),
                o.rightKey.isPressed(), o.attackKey.isPressed(), o.useKey.isPressed(), o.jumpKey.isPressed()};
        int[][] box = {{23, 0, 20, 20}, {0, 22, 20, 20}, {23, 22, 20, 20}, {46, 22, 20, 20},
                {0, 44, 32, 24}, {34, 44, 32, 24}, {0, 70, 66, 12}};
        String[] label = {"W", "A", "S", "D", "LMB", "RMB", ""};
        begin(ctx, m, 66, 82);
        for (int i = 0; i < 7; i++) {
            KEY_ANIM[i] += ((down[i] ? 1f : 0f) - KEY_ANIM[i]) * 0.35f;
            float a = KEY_ANIM[i];
            int x = box[i][0], y = box[i][1], w = box[i][2], h = box[i][3];
            ctx.fill(x, y, x + w, y + h, Ui.lerp(0x77000000, 0xCCFFFFFF, a));
            int tc = Ui.lerp(0xFFFFFFFF, 0xFF000000, a);
            if (i < 4) {
                ctx.drawText(tr, label[i], x + (w - tr.getWidth(label[i])) / 2, y + 6, tc, false);
            } else if (i < 6) {
                ctx.drawText(tr, label[i], x + (w - tr.getWidth(label[i])) / 2, y + 3, tc, false);
                String c = String.valueOf(i == 4 ? Cps.left() : Cps.right());
                ctx.drawText(tr, c, x + (w - tr.getWidth(c)) / 2, y + 13, tc, false);
            } else {
                ctx.fill(x + 16, y + 5, x + w - 16, y + 7, tc);
            }
        }
        end(ctx);
    }

    private static void crosshair(DrawContext ctx) {
        Module m = Modules.CROSSHAIR;
        int cx = ctx.getScaledWindowWidth() / 2, cy = ctx.getScaledWindowHeight() / 2;
        int size = m.i("tamanho"), gap = m.i("espaco"), t = m.i("grossura");
        int col = 0xFF000000 | (m.i("r") << 16) | (m.i("g") << 8) | m.i("b");
        boolean outline = m.b("contorno");
        int x0 = cx - t / 2, y0 = cy - t / 2;
        int[][] arms = {
                {x0, y0 - gap - size, x0 + t, y0 - gap},                 // cima
                {x0, y0 + t + gap, x0 + t, y0 + t + gap + size},         // baixo
                {x0 - gap - size, y0, x0 - gap, y0 + t},                 // esquerda
                {x0 + t + gap, y0, x0 + t + gap + size, y0 + t}};        // direita
        if (outline) {
            for (int[] a : arms) ctx.fill(a[0] - 1, a[1] - 1, a[2] + 1, a[3] + 1, 0xFF000000);
            if (m.b("ponto")) ctx.fill(x0 - 1, y0 - 1, x0 + t + 1, y0 + t + 1, 0xFF000000);
        }
        for (int[] a : arms) ctx.fill(a[0], a[1], a[2], a[3], col);
        if (m.b("ponto")) ctx.fill(x0, y0, x0 + t, y0 + t, col);
    }
}
