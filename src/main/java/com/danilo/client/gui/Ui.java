package com.danilo.client.gui;

import com.danilo.client.module.Modules;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

public class Ui {
    public static final Identifier BG = new Identifier("danilo", "textures/gui/menu_bg.png");
    public static final int BG_W = 304, BG_H = 298;
    public static final int ORANGE = 0xFFF08A24, GREEN = 0xFF86D12B;

    public static float ease(long start, float ms) {
        float p = Math.min(1f, (System.currentTimeMillis() - start) / ms);
        return 1f - (1f - p) * (1f - p) * (1f - p);
    }

    public static int lerp(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int aa = (a >>> 24) & 255, ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int ba = (b >>> 24) & 255, br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        return ((int) (aa + (ba - aa) * t) << 24) | ((int) (ar + (br - ar) * t) << 16)
                | ((int) (ag + (bg - ag) * t) << 8) | (int) (ab + (bb - ab) * t);
    }

    public static int argb(int alpha, int rgb) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (rgb & 0xFFFFFF);
    }

    /** Opacidade do painel (0-255), conforme "Transparencia do painel" do Fundo do Menu. */
    public static int panelAlpha() {
        return (int) (255 * (1f - Modules.MENUBG.f("vidro") / 100f));
    }

    /** Retangulo com cantos cortados (parece arredondado). */
    public static void rrect(DrawContext c, int x, int y, int w, int h, int color) {
        if (w < 6 || h < 6) { c.fill(x, y, x + w, y + h, color); return; }
        c.fill(x + 2, y, x + w - 2, y + h, color);
        c.fill(x + 1, y + 1, x + 2, y + h - 1, color);
        c.fill(x + w - 2, y + 1, x + w - 1, y + h - 1, color);
        c.fill(x, y + 2, x + 1, y + h - 2, color);
        c.fill(x + w - 1, y + 2, x + w, y + h - 2, color);
    }

    /** Borda fina que combina com o rrect. */
    public static void rborder(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x + 2, y, x + w - 2, y + 1, color);
        c.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
        c.fill(x, y + 2, x + 1, y + h - 2, color);
        c.fill(x + w - 1, y + 2, x + w, y + h - 2, color);
        c.fill(x + 1, y + 1, x + 2, y + 2, color);
        c.fill(x + w - 2, y + 1, x + w - 1, y + 2, color);
        c.fill(x + 1, y + h - 2, x + 2, y + h - 1, color);
        c.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, color);
    }

    private static boolean videoOn() {
        return Modules.MENUBG.enabled && VideoBackground.ready();
    }

    /** Onde o video "em destaque" aparece (lado esquerdo), ou null se nao der/nao estiver ligado. */
    public static int[] featuredRect(int w, int h) {
        if (!videoOn() || Modules.MENUBG.i("estilo") != 0) return null;
        int fh = h - 40;
        int fw = (int) (fh * (double) VideoBackground.w() / VideoBackground.h());
        if (fw > w * 0.38) {
            fw = (int) (w * 0.38);
            fh = (int) (fw * (double) VideoBackground.h() / VideoBackground.w());
        }
        if (w - fw - 44 < 330) return null;
        return new int[]{16, (h - fh) / 2, fw, fh};
    }

    /** Video em destaque com moldura e barrinha de progresso do loop. */
    public static void drawFeatured(DrawContext ctx, int[] r, float ease) {
        if (r == null || VideoBackground.current() == null) return;
        int x = r[0] - (int) ((1f - ease) * 30), y = r[1], w = r[2], h = r[3];
        ctx.fill(x - 4, y - 4, x + w + 4, y + h + 4, 0x66000000);
        ctx.drawTexture(VideoBackground.TEX, x, y, w, h, 0f, 0f,
                VideoBackground.w(), VideoBackground.h(), VideoBackground.w(), VideoBackground.h());
        ctx.fill(x, y + h - 2, x + (int) (w * VideoBackground.progress()), y + h, ORANGE);
        rborder(ctx, x - 1, y - 1, w + 2, h + 2, argb(200, 0xF08A24));
    }

    /** Fundo da tela: video (ou a foto, se o video estiver desligado), com leve movimento do mouse. */
    public static void background(DrawContext ctx, int w, int h, int mx, int my, float open, boolean extraDark) {
        ctx.fill(0, 0, w, h, 0xFF000000);
        if (videoOn() && VideoBackground.current() != null) {
            int vw = VideoBackground.w(), vh = VideoBackground.h();
            double sc = Math.max(w / (double) vw, h / (double) vh) * 1.05;
            int dw = (int) Math.ceil(vw * sc), dh = (int) Math.ceil(vh * sc);
            int x = (int) ((w - dw) / 2.0 + (mx - w / 2.0) / w * -12);
            int y = (int) (-(dh - h) * 0.3 + (my - h / 2.0) / h * -8);
            x = Math.max(w - dw, Math.min(0, x));
            y = Math.max(h - dh, Math.min(0, y));
            ctx.drawTexture(VideoBackground.TEX, x, y, dw, dh, 0f, 0f, vw, vh, vw, vh);
            int base = (int) (255 * Modules.MENUBG.f("escuro") / 100f);
            if (extraDark) base = Math.min(255, base + 70);
            ctx.fillGradient(0, 0, w, h, argb((int) (base * 0.35f), 0), argb((int) (base * 1.1f), 0));
            return;
        }
        // foto de reserva
        double t = System.currentTimeMillis() / 1000.0;
        double zoom = 1.07 + 0.012 * Math.sin(t * 0.5) + (1 - open) * 0.12;
        double sc = Math.max(w / (double) BG_W, h / (double) BG_H) * zoom;
        int dw = (int) Math.ceil(BG_W * sc), dh = (int) Math.ceil(BG_H * sc);
        int x = (int) ((w - dw) / 2.0 + (mx - w / 2.0) / w * -18);
        int y = (int) (-(dh - h) * 0.2 + (my - h / 2.0) / h * -10);
        x = Math.max(w - dw, Math.min(0, x));
        y = Math.max(h - dh, Math.min(0, y));
        ctx.drawTexture(BG, x, y, dw, dh, 0f, 0f, BG_W, BG_H, BG_W, BG_H);
        ctx.fillGradient(0, 0, w, h, 0x10000000, extraDark ? 0xC0000000 : 0x90000000);
    }
}
