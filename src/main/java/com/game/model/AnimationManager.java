package com.game.model;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

public class AnimationManager {

    // Animations du personnage
    public Animation idle, jump, move, punch, kick, heightPunch, heightKick;

    // Dossier du personnage
    private final String baseFolder;

    public AnimationManager(String base) {
        this.baseFolder = "/" + base + "/";
        loadFromJson(baseFolder + "anim.json");
    }

    // Lecture et traduction du JSON
    private void loadFromJson(String path) {
        try {
            InputStream is = getClass().getResourceAsStream(path);
            if (is == null) {
                System.err.println("Fichier JSON introuvable : " + path);
                return;
            }

            String json = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            Gson gson = new Gson();

            Map<String, AnimConfig> map =
                    gson.fromJson(json, new TypeToken<Map<String, AnimConfig>>(){}.getType());

            // Chargement des animations définies dans le JSON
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

    // Création d'une animation liée au dossier du perso
    private Animation make(AnimConfig cfg) {
        if (cfg == null) {
            System.err.println("Animation manquante dans le JSON");
            return null;
        }

        // Construit le bon chemin : "/Sakura/kick.png"
        return new Animation(
                baseFolder + cfg.sheet,
                cfg.cols,
                cfg.rows,
                cfg.duration
        );
    }
}
