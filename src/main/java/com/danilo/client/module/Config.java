package com.danilo.client.module;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("danilo-client.json");
    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static final java.lang.reflect.Type MAP_TYPE = new TypeToken<Map<String, Double>>() {}.getType();

    /** Todas as opcoes atuais: "modulo.opcao" -> numero. */
    public static Map<String, Double> snapshot() {
        Map<String, Double> map = new LinkedHashMap<>();
        for (Module m : Modules.ALL) {
            map.put(m.id + ".enabled", m.enabled ? 1.0 : 0.0);
            for (Setting s : m.settings) map.put(m.id + "." + s.key, s.value);
        }
        return map;
    }

    /** Aplica so chaves conhecidas; cada valor passa pelo limite da opcao. */
    public static void apply(Map<String, Double> map) {
        if (map == null) return;
        for (Module m : Modules.ALL) {
            Double e = map.get(m.id + ".enabled");
            if (e != null) m.enabled = e > 0.5;
            for (Setting s : m.settings) {
                Double v = map.get(m.id + "." + s.key);
                if (v != null && !v.isNaN() && !v.isInfinite()) s.set(v);
            }
        }
    }

    public static void load() {
        try {
            if (!Files.exists(FILE)) return;
            apply(GSON.fromJson(Files.readString(FILE), MAP_TYPE));
        } catch (Exception ex) {
            System.err.println("[DaniloClient] erro ao ler config: " + ex);
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(snapshot()));
        } catch (Exception ex) {
            System.err.println("[DaniloClient] erro ao salvar config: " + ex);
        }
    }
}
