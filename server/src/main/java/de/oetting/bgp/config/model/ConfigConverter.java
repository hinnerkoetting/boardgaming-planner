package de.oetting.bgp.config.model;

import de.oetting.bgp.config.entity.Config;

public class ConfigConverter {

    public static ConfigModel convert(Config config) {
        var model = new ConfigModel();
        model.setKey(config.getKey());
        model.setValue(config.getValue());
        return model;
    }
}
