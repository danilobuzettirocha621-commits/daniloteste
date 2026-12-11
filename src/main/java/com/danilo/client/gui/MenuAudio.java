package com.danilo.client.gui;

import com.danilo.client.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.AbstractSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;

/** Som do video: toca em loop enquanto qualquer tela do Danilo Client estiver aberta. */
public class MenuAudio {
    private static final Identifier ID = new Identifier("danilo", "menu_bg");
    private static Instance playing;

    private static float vol() { return Modules.MENUBG.f("volume") / 100f; }

    /** Chamado todo tick. open = alguma tela do Danilo esta aberta. */
    public static void tick(MinecraftClient mc, boolean open) {
        boolean want = open && Modules.MENUBG.enabled && Modules.MENUBG.b("som") && vol() > 0f;
        if (want && playing == null) {
            VideoBackground.restart();
            playing = new Instance();
            mc.getSoundManager().play(playing);
        } else if (!want && playing != null) {
            mc.getSoundManager().stop(playing);
            playing = null;
        } else if (playing != null) {
            playing.refresh();
        }
    }

    private static class Instance extends AbstractSoundInstance {
        Instance() {
            super(ID, SoundCategory.MASTER, Random.create());
            this.repeat = true;
            this.repeatDelay = 0;
            this.relative = true;
            this.attenuationType = SoundInstance.AttenuationType.NONE;
            this.volume = vol();
        }

        void refresh() { this.volume = vol(); }
    }
}
