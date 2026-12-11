package com.danilo.client.module;

import net.minecraft.item.Item;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.List;

public class Modules {
    public static final List<Module> ALL = new ArrayList<>();

    public static final Module VIEWMODEL = reg(new Module("viewmodel", "Viewmodel", "PvP", Items.IRON_SWORD, true)
            .add(Setting.num("x", "Posicao X", 0, -1.5, 1.5, 0.05))
            .add(Setting.num("y", "Posicao Y", 0, -1.5, 1.5, 0.05))
            .add(Setting.num("z", "Posicao Z", 0, -1.5, 1.5, 0.05))
            .add(Setting.num("escala", "Tamanho", 1, 0.2, 2, 0.05))
            .add(Setting.num("rx", "Rotacao X", 0, -180, 180, 1))
            .add(Setting.num("ry", "Rotacao Y", 0, -180, 180, 1))
            .add(Setting.num("rz", "Rotacao Z", 0, -180, 180, 1))
            .add(Setting.bool("esquerda", "Aplicar na mao esquerda", true)));

    public static final Module HEALTH = reg(new Module("vida", "Vida do Jogador", "HUD", Items.GOLDEN_APPLE, true)
            .add(Setting.num("largura", "Largura", 50, 20, 120, 1))
            .add(Setting.num("altura", "Altura", 10, 5, 20, 1))
            .add(Setting.num("escala", "Tamanho", 1, 0.5, 3, 0.1))
            .add(Setting.num("offset", "Altura acima da cabeca", 0.35, 0, 1.5, 0.05))
            .add(Setting.num("fundo", "Fundo (transparencia)", 50, 0, 255, 5))
            .add(Setting.num("distancia", "Distancia maxima", 64, 8, 128, 4))
            .add(Setting.bool("numero", "Mostrar numero", true))
            .add(Setting.bool("contorno", "Contorno branco no numero", true))
            .add(Setting.bool("rastro_dano", "Rastro de dano", true))
            .add(Setting.bool("cor_dinamica", "Cor muda com a vida", false))
            .add(Setting.bool("paredes", "Ver pelas paredes", true)));

    public static final Module HITBOX = reg(new Module("hitbox", "Hitbox", "PvP", Items.ENDER_EYE, false)
            .add(Setting.num("grossura", "Grossura da linha", 3, 1, 10, 1))
            .add(Setting.num("r", "Cor: vermelho", 255, 0, 255, 5))
            .add(Setting.num("g", "Cor: verde", 255, 0, 255, 5))
            .add(Setting.num("b", "Cor: azul", 255, 0, 255, 5))
            .add(Setting.num("a", "Opacidade", 255, 30, 255, 5))
            .add(Setting.bool("todos", "Mostrar em mobs tambem", false))
            .add(Setting.bool("paredes", "Ver pelas paredes", true)));

    public static final Module HALO = reg(new Module("aureola", "Aureola", "Cosmetics", Items.GOLD_INGOT, false)
            .add(Setting.num("raio", "Tamanho", 0.28, 0.15, 0.6, 0.01))
            .add(Setting.num("altura", "Altura", 0.3, 0.05, 1, 0.05))
            .add(Setting.num("r", "Cor: vermelho", 255, 0, 255, 5))
            .add(Setting.num("g", "Cor: verde", 200, 0, 255, 5))
            .add(Setting.num("b", "Cor: azul", 40, 0, 255, 5)));

    public static final Module TRAIL = reg(new Module("rastro", "Rastro", "Cosmetics", Items.FEATHER, false)
            .add(Setting.num("tipo", "Tipo", 0, 0, 3, 1).labels("Fogo", "Brilho", "Coracao", "Fogo azul"))
            .add(Setting.num("qtd", "Quantidade", 1, 1, 5, 1)));

    public static final Module SPARKLES = reg(new Module("brilhos", "Brilhos", "Cosmetics", Items.GLOWSTONE_DUST, false)
            .add(Setting.num("tipo", "Tipo", 0, 0, 3, 1).labels("Brilho", "Verde", "Encantado", "Glow"))
            .add(Setting.num("qtd", "Quantidade", 2, 1, 8, 1)));

    // ---------- HUD ----------
    public static final Module FPS = reg(hud("fps", "FPS", Items.REDSTONE_TORCH, 1, 1, true));
    public static final Module CPS = reg(hud("cps", "CPS", Items.STONE_BUTTON, 1, 5.5, true));
    public static final Module PING = reg(hud("ping", "Ping", Items.REPEATER, 1, 10, true));
    public static final Module COORDS = reg(hud("coords", "Coordenadas", Items.COMPASS, 1, 14.5, false));
    public static final Module CLOCK = reg(hud("relogio", "Relogio", Items.CLOCK, 1, 19, false));
    public static final Module ARMOR = reg(hud("armadura", "Armadura", Items.DIAMOND_CHESTPLATE, 1, 30, true));
    public static final Module EFFECTS = reg(hud("efeitos", "Efeitos de pocao", Items.POTION, 82, 2, false));
    public static final Module KEYS = reg(hud("keys", "Keystrokes", Items.LEVER, 1, 58, false));
    public static final Module ITEMS = reg(hud("itens", "Contador de itens", Items.TOTEM_OF_UNDYING, 92, 30, false)
            .add(Setting.bool("totem", "Totem", true))
            .add(Setting.bool("gapple", "Maca dourada", true))
            .add(Setting.bool("perola", "Perola", true))
            .add(Setting.bool("pocao", "Pocao arremessavel", true))
            .add(Setting.bool("cristal", "Cristal", false)));

    // ---------- PvP ----------
    public static final Module CROSSHAIR = reg(new Module("mira", "Mira", "PvP", Items.BOW, false)
            .add(Setting.num("tamanho", "Tamanho", 6, 1, 20, 1))
            .add(Setting.num("espaco", "Espaco no meio", 3, 0, 10, 1))
            .add(Setting.num("grossura", "Grossura", 1, 1, 4, 1))
            .add(Setting.num("r", "Cor: vermelho", 255, 0, 255, 5))
            .add(Setting.num("g", "Cor: verde", 255, 0, 255, 5))
            .add(Setting.num("b", "Cor: azul", 255, 0, 255, 5))
            .add(Setting.bool("ponto", "Ponto no centro", true))
            .add(Setting.bool("contorno", "Contorno preto", true)));

    public static final Module SPRINT = reg(new Module("sprint", "Sprint automatico", "PvP", Items.LEATHER_BOOTS, false));

    public static final Module ZOOM = reg(new Module("zoom", "Zoom (tecla C)", "PvP", Items.SPYGLASS, true)
            .add(Setting.num("fator", "Forca do zoom", 4, 1.5, 10, 0.5)));

    public static final Module LOWFIRE = reg(new Module("fogobaixo", "Fogo baixo", "PvP", Items.FLINT_AND_STEEL, true)
            .add(Setting.num("baixar", "Quanto baixar", 0.3, 0.05, 0.6, 0.05)));

    // ---------- Cosmetics ----------
    public static final Module TIME = reg(new Module("hora", "Hora do dia", "Cosmetics", Items.SUNFLOWER, false)
            .add(Setting.num("periodo", "Periodo", 0, 0, 5, 1)
                    .labels("Dia", "Meio-dia", "Por do sol", "Noite", "Meia-noite", "Amanhecer")));

    public static final Module MENUBG = reg(new Module("fundo", "Fundo do Menu", "Cosmetics", Items.PAINTING, true)
            .add(Setting.num("estilo", "Estilo do video", 0, 0, 1, 1).labels("Lado esquerdo", "Tela cheia"))
            .add(Setting.bool("som", "Som", true))
            .add(Setting.num("volume", "Volume", 30, 0, 100, 5))
            .add(Setting.num("escuro", "Escurecimento", 35, 0, 80, 5))
            .add(Setting.num("vidro", "Transparencia do painel", 75, 30, 100, 5)));

    public static final long[] TIME_VALUES = {1000, 6000, 12500, 14000, 18000, 23000};

    private static Module hud(String id, String name, Item icon, double x, double y, boolean enabled) {
        return new Module(id, name, "HUD", icon, enabled)
                .add(Setting.num("x", "Posicao horizontal (%)", x, 0, 100, 0.5))
                .add(Setting.num("y", "Posicao vertical (%)", y, 0, 100, 0.5))
                .add(Setting.num("escala", "Tamanho", 1, 0.5, 2.5, 0.1))
                .add(Setting.bool("fundo", "Fundo escuro", true));
    }

    private static Module reg(Module m) { ALL.add(m); return m; }
}
