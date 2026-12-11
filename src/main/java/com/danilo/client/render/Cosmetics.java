package com.danilo.client.render;

import com.danilo.client.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

import java.util.concurrent.ThreadLocalRandom;

public class Cosmetics {
    private static final ParticleEffect[] TRAIL = {
            ParticleTypes.FLAME, ParticleTypes.END_ROD, ParticleTypes.HEART, ParticleTypes.SOUL_FIRE_FLAME};
    private static final ParticleEffect[] SPARK = {
            ParticleTypes.END_ROD, ParticleTypes.HAPPY_VILLAGER, ParticleTypes.ENCHANT, ParticleTypes.GLOW};

    public static void tick(MinecraftClient mc) {
        if (mc.world == null || mc.player == null) return;
        ClientPlayerEntity p = mc.player;
        ThreadLocalRandom rnd = ThreadLocalRandom.current();

        if (Modules.TRAIL.enabled) {
            double dx = p.getX() - p.prevX, dz = p.getZ() - p.prevZ;
            if (dx * dx + dz * dz > 0.0004) {
                int type = Math.max(0, Math.min(3, Modules.TRAIL.i("tipo")));
                for (int i = 0; i < Modules.TRAIL.i("qtd"); i++) {
                    mc.world.addParticle(TRAIL[type],
                            p.getX() + (rnd.nextDouble() - 0.5) * 0.3, p.getY() + 0.1, p.getZ() + (rnd.nextDouble() - 0.5) * 0.3,
                            0, 0.01, 0);
                }
            }
        }

        if (Modules.SPARKLES.enabled) {
            int type = Math.max(0, Math.min(3, Modules.SPARKLES.i("tipo")));
            for (int i = 0; i < Modules.SPARKLES.i("qtd"); i++) {
                if (rnd.nextInt(4) != 0) continue;
                mc.world.addParticle(SPARK[type],
                        p.getX() + (rnd.nextDouble() - 0.5) * 1.2, p.getY() + rnd.nextDouble() * 1.9, p.getZ() + (rnd.nextDouble() - 0.5) * 1.2,
                        0, 0.02, 0);
            }
        }
    }
}
