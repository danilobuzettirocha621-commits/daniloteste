package com.danilo.client.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.InputStream;

/** Toca o video do menu: quadros JPEG guardados em um unico arquivo (video.pack). */
public class VideoBackground {
    private static final Identifier PACK = new Identifier("danilo", "video/video.pack");
    public static final Identifier TEX = new Identifier("danilo", "video_frame");

    private static byte[][] frames;
    private static int fps = 30, vw = 530, vh = 796;
    private static boolean failed;
    private static NativeImageBackedTexture tex;
    private static int shown = -1;
    private static long startMs = System.currentTimeMillis();

    public static int w() { return vw; }
    public static int h() { return vh; }

    public static boolean ready() {
        load();
        return frames != null && !failed;
    }

    private static void load() {
        if (frames != null || failed) return;
        try {
            Resource r = MinecraftClient.getInstance().getResourceManager().getResource(PACK).orElseThrow();
            try (InputStream in = r.getInputStream()) {
                DataInputStream d = new DataInputStream(new BufferedInputStream(in, 1 << 16));
                byte[] magic = new byte[4];
                d.readFully(magic);
                fps = d.readInt();
                int n = d.readInt();
                vw = d.readInt();
                vh = d.readInt();
                if (n <= 0 || n > 5000) throw new IllegalStateException("pacote invalido");
                int[] len = new int[n];
                for (int i = 0; i < n; i++) len[i] = d.readInt();
                byte[][] f = new byte[n][];
                for (int i = 0; i < n; i++) {
                    f[i] = new byte[len[i]];
                    d.readFully(f[i]);
                }
                frames = f;
            }
        } catch (Exception e) {
            failed = true;
            System.err.println("[DaniloClient] video do menu nao carregou: " + e);
        }
    }

    public static void restart() { startMs = System.currentTimeMillis(); }

    /** 0..1 dentro do loop. */
    public static float progress() {
        if (!ready()) return 0f;
        long loopMs = frames.length * 1000L / fps;
        return ((System.currentTimeMillis() - startMs) % loopMs) / (float) loopMs;
    }

    /** Atualiza a textura para o quadro de agora e devolve o id dela (ou null). */
    public static Identifier current() {
        if (!ready()) return null;
        int idx = (int) (((System.currentTimeMillis() - startMs) * fps / 1000L) % frames.length);
        if (idx != shown) {
            try {
                NativeImage img = NativeImage.read(NativeImage.Format.RGBA, new ByteArrayInputStream(frames[idx]));
                MinecraftClient mc = MinecraftClient.getInstance();
                if (tex == null) {
                    tex = new NativeImageBackedTexture(img);
                    mc.getTextureManager().registerTexture(TEX, tex);
                    tex.setFilter(true, false);
                } else {
                    tex.setImage(img);
                    tex.upload();
                }
                shown = idx;
            } catch (Exception e) {
                failed = true;
                System.err.println("[DaniloClient] erro no quadro do video: " + e);
                return null;
            }
        }
        return TEX;
    }
}
