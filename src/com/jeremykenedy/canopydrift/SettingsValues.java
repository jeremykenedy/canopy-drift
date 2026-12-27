package com.jeremykenedy.canopydrift;

public final class SettingsValues {
    private SettingsValues() {}

    static final String[][] EXTRA = {
        {"atmosphere", "Distance haze", "natural", "low|natural|high"},
        {"exposure", "Scene brightness", "natural", "low|natural|high"},
        {"camera_motion", "Camera travel", "natural", "off|natural|high"},
        {"ripples", "Water ripples", "natural", "low|natural|high"},
        {"frame_rate", "Frame rate", "24", "15|24|30|60"},
        {"leaf_size", "Falling leaf size", "natural", "small|natural|large"},
        {"branch_motion", "Canopy sway", "natural", "low|natural|high"},
        {"sunbeams", "Sunlight shafts", "natural", "off|natural|high"}
    };

    public static boolean isSupported(String key, String value) {
        if (key == null || value == null) return false;
        if ("species".equals(key)) return oneOf(value, "maple", "oak", "birch", "random");
        if ("season".equals(key))
            return oneOf(value, "spring", "summer", "autumn", "winter", "random");
        if ("density".equals(key))
            return oneOf(value, "few", "handful", "many", "ton", "schools", "random");
        if ("wind_strength".equals(key))
            return oneOf(value, "calm", "breeze", "windy", "gusts", "random");
        if ("wind_direction".equals(key))
            return oneOf(value, "left", "variable", "right", "random");
        if ("environment".equals(key))
            return oneOf(value, "forest", "riverside", "clearing", "random");
        if ("light".equals(key)) return oneOf(value, "day", "dusk", "night", "random");
        if ("show_clock".equals(key)) return oneOf(value, "true", "false");
        if ("rotate_scenes".equals(key) || "randomize_all".equals(key))
            return oneOf(value, "true", "false");
        for (String[] row : EXTRA) {
            if (row[0].equals(key)) return oneOf(value, row[3].split("\\|"));
        }
        return false;
    }

    private static boolean oneOf(String value, String... allowed) {
        for (String option : allowed) if (option.equals(value)) return true;
        return false;
    }
}
