package de.oetting.bgp.config.entity;

public enum ConfigKey {

    BGG_IMPORT_VIDEO_LANGUAGES("bgg.importVideoLanguages", ConfigType.ARRAY),
    BGG_IMPORT_VIDEO_CATEGORIES("bgg.importVideoCategories", ConfigType.ARRAY);

    private final String key;
    private final ConfigType type;

    ConfigKey(String key, ConfigType type) {
        this.key = key;
        this.type = type;
    }

    public String getKey() {
        return key;
    }

    public ConfigType getType() {
        return type;
    }

    public static boolean isValidKey(String key) {
        for (ConfigKey configKey : ConfigKey.values()) {
            if (configKey.getKey().equals(key)) {
                return true;
            }
        }
        return false;
    }
}
