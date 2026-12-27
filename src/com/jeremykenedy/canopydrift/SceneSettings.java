package com.jeremykenedy.canopydrift;

import android.content.SharedPreferences;

import java.util.Random;

final class SceneSettings {
    final boolean waterfall;
    int environment, season, species, leaves, fallStyle;
    int frameRate;
    float night,
            wind,
            direction,
            flow = 1,
            fog = 1,
            mist = 1,
            foam = 1,
            rays = 1,
            exposure = 1,
            leafSize = 1,
            sway = 1,
            camera = 1,
            waterWidth = 1,
            turbulence = 1;

    SceneSettings(SharedPreferences p) {
        waterfall = false;
        CanopyOptions o =
                CanopyOptions.resolve(
                        p.getString("density", "handful"),
                        p.getString("wind_strength", "breeze"),
                        p.getString("wind_direction", "variable"),
                        p.getString("species", "maple"),
                        p.getString("season", "autumn"),
                        p.getString("environment", "forest"),
                        p.getString("light", "day"),
                        p.getBoolean("rotate_scenes", true),
                        p.getBoolean("randomize_all", false),
                        new Random());
        environment = o.environment;
        season = o.season;
        species = o.species;
        leaves = o.leafCount;
        wind = o.wind;
        direction = o.direction;
        night = o.light == 2 ? 1 : o.light == 1 ? .25f : 0;
        leafSize = level(p.getString("leaf_size", "natural"), .65f, 1, 1.6f);
        sway = level(p.getString("branch_motion", "natural"), .25f, 1, 1.8f);
        rays = level(p.getString("sunbeams", "natural"), 0, 1, 2);

        fog = level(p.getString("atmosphere", "natural"), .25f, .8f, 1.8f);
        exposure = level(p.getString("exposure", "natural"), .72f, 1, 1.25f);
        camera =
                p.getBoolean("rotate_scenes", true)
                        ? level(p.getString("camera_motion", "natural"), 0, .65f, 1.4f)
                        : 0;
        turbulence = level(p.getString("ripples", "natural"), .25f, 1, 2);
        String rate = p.getString("frame_rate", "24");
        frameRate = "30".equals(rate) ? 30 : "60".equals(rate) ? 60 : "15".equals(rate) ? 15 : 24;
    }

    static float level(String value, float low, float normal, float high) {
        if ("low".equals(value) || "off".equals(value) || "small".equals(value)) return low;
        if ("high".equals(value) || "large".equals(value)) return high;
        return normal;
    }
}
