package com.danilo.client.gui;

import com.danilo.client.module.Config;
import com.danilo.client.module.Module;
import com.danilo.client.module.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class SettingsScreen extends Screen {
    private static final int ROW = 26, PW = 340;

    private final Screen parent;
    private final Module mod;
    private final long openTime = System.currentTimeMillis();
    private Setting dragging;
    private double scroll = 0;

    public SettingsScreen(Screen parent, Module mod) {
        super(Text.literal(mod.name));
        this.parent = parent;
        this.mod = mod;
    }

    private int px() { return (width - PW) / 2; }
    private int top() { return 48; }
    private int bottom() { return height - 40; }
    private int rowY(int i) { return top() + 6 + i * ROW - (int) scroll; }
    private int sliderX() { return px() + 150; }
    private int sliderW() { return 120; }
    private int maxScroll() { return Math.max(0, (mod.settings.size() + 1) * ROW + 12 - (bottom() - top())); }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        float ease = Ui.ease(openTime, 250f);
        Ui.background(ctx, width, height, mx, my, 1f, true);
        int pa = Math.max(Ui.panelAlpha(), 60);
        int top = 12 + (int) ((1f - ease) * 14);
        Ui.rrect(ctx, px() - 10, top, PW + 20, height - 12 - top, Ui.argb(pa, 0x0A0C10));
        Ui.rborder(ctx, px() - 10, top, PW + 20, height - 12 - top, 0x33FFFFFF);
        ctx.fill(px() - 8, top, px() + PW + 8, top + 2, Ui.ORANGE);
        ctx.drawCenteredTextWithShadow(textRenderer, mod.name, width / 2, top + 14, 0xFFF08A24);

        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        ctx.enableScissor(px() - 10, top(), px() + PW + 10, bottom());

        int y0 = rowY(0);
        boolean h0 = in(mx, my, px(), y0, PW, ROW - 2) && my >= top() && my <= bottom();
        if (h0) ctx.fill(px(), y0, px() + PW, y0 + ROW - 2, 0x14FFFFFF);
        ctx.drawText(textRenderer, "Ativado", px() + 10, y0 + 7, 0xFFFFFFFF, true);
        drawToggle(ctx, px() + PW - 70, y0, mod.enabled);

        for (int i = 0; i < mod.settings.size(); i++) {
            Setting s = mod.settings.get(i);
            int y = rowY(i + 1);
            boolean hov = in(mx, my, px(), y, PW, ROW - 2) && my >= top() && my <= bottom();
            if (hov) ctx.fill(px(), y, px() + PW, y + ROW - 2, 0x14FFFFFF);
            ctx.drawText(textRenderer, s.name, px() + 10, y + 7, 0xFFD6D9DE, true);
            if (s.bool) {
                drawToggle(ctx, px() + PW - 70, y, s.b());
            } else {
                int sx = sliderX(), sw = sliderW();
                ctx.fill(sx, y + 9, sx + sw, y + 13, 0x66000000);
                double frac = (s.value - s.min) / (s.max - s.min);
                int fx = (int) (sx + sw * frac);
                ctx.fill(sx, y + 9, fx, y + 13, Ui.ORANGE);
                Ui.rrect(ctx, fx - 3, y + 5, 6, 12, dragging == s ? 0xFFFFC27A : 0xFFFFFFFF);
                ctx.drawText(textRenderer, s.display(), sx + sw + 10, y + 7, 0xFFFFFFFF, true);
            }
        }
        ctx.disableScissor();

        int bx = width / 2 - 40, by = height - 32;
        boolean hov = in(mx, my, bx, by, 80, 20);
        Ui.rrect(ctx, bx, by, 80, 20, hov ? 0xFFF08A24 : Ui.argb(Math.min(255, pa + 80), 0x262A31));
        ctx.drawCenteredTextWithShadow(textRenderer, "Voltar", width / 2, by + 6, 0xFFFFFFFF);
    }

    private void drawToggle(DrawContext ctx, int x, int y, boolean on) {
        Ui.rrect(ctx, x, y + 2, 60, 18, on ? 0xE086D12B : 0x99262A31);
        ctx.drawCenteredTextWithShadow(textRenderer, on ? "ON" : "OFF", x + 30, y + 7, on ? 0xFFFFFFFF : 0xFF9AA0A9);
    }

    private void applySlider(Setting s, double mx) {
        double frac = (mx - sliderX()) / sliderW();
        frac = Math.max(0, Math.min(1, frac));
        s.set(s.min + frac * (s.max - s.min));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (in(mx, my, width / 2 - 40, height - 32, 80, 20)) { close(); return true; }
        if (my < top() || my > bottom()) return super.mouseClicked(mx, my, button);

        if (in(mx, my, px() + PW - 70, rowY(0), 60, 20)) { mod.enabled = !mod.enabled; return true; }

        for (int i = 0; i < mod.settings.size(); i++) {
            Setting s = mod.settings.get(i);
            int y = rowY(i + 1);
            if (s.bool) {
                if (in(mx, my, px() + PW - 70, y, 60, 22)) { s.set(s.b() ? 0 : 1); return true; }
            } else if (in(mx, my, sliderX() - 4, y, sliderW() + 8, 22)) {
                dragging = s;
                applySlider(s, mx);
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != null) { applySlider(dragging, mx); return true; }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        scroll = Math.max(0, Math.min(scroll - amount * 20, maxScroll()));
        return true;
    }

    @Override
    public void close() { client.setScreen(parent); }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
