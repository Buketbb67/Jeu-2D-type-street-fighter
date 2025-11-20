package com.game.model;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

public class AnimationManager {

    public Animation idle, jump, move, punch, kick, heightPunch, heightKick;

    private final String baseFolder;

    public AnimationManager(String base) {
        this.baseFolder = "/" + base + "/"; // racine du classpath
        loadFromJson(baseFolder + "anim.json");
    }

    private void loadFromJson(String path) {
        try (InputStream is = getClass().getResourceAsStream(path)) {
            if (is == null) {
                System.err.println("Fichier JSON introuvable : " + path);
                return;
            }

            String json = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            Gson gson = new Gson();

            Map<String, AnimConfig> map = gson.fromJson(json, new TypeToken<Map<String, AnimConfig>>(){}.getType());

            idle        = make(map.get("idle"));
            jump        = make(map.get("jump"));
            move        = make(map.get("move"));
            punch       = make(map.get("punch"));
            kick        = make(map.get("kick"));
            heightPunch = make(map.get("heightpunch"));
            heightKick  = make(map.get("heightkick"));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Animation make(AnimConfig cfg) {
        if (cfg == null) {
            System.err.println("Animation manquante dans le JSON");
            return null;
        }

        // Crée l'animation depuis le classpath
        InputStream sheetStream = getClass().getResourceAsStream(baseFolder + cfg.sheet);
        if (sheetStream == null) {
            System.err.println("Image introuvable : " + baseFolder + cfg.sheet);
            return null;
        }

        return new Animation(sheetStream, cfg.cols, cfg.rows, cfg.duration);
    }
}
