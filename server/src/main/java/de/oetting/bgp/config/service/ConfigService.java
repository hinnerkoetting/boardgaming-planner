package de.oetting.bgp.config.service;

import de.oetting.bgp.config.entity.Config;
import de.oetting.bgp.config.entity.ConfigKey;
import de.oetting.bgp.config.repository.ConfigRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class ConfigService {

    @Autowired
    private ConfigRepository configRepository;

    public List<String> getBggVideoLanguagesToImport() {
        Optional<List<String>> languages = configRepository.findById(ConfigKey.BGG_IMPORT_VIDEO_LANGUAGES.getKey())
                .map(Config::getValue)
                .map(ConfigService::parseArray);
        return languages.orElse(Collections.emptyList());
    }

    public List<String> getBggVideoCategoriesToImport() {
        Optional<List<String>> languages = configRepository.findById(ConfigKey.BGG_IMPORT_VIDEO_CATEGORIES.getKey())
                .map(Config::getValue)
                .map(ConfigService::parseArray);
        return languages.orElse(Collections.emptyList());
    }

    private static List<String> parseArray(String value) {
        try {
            return new ObjectMapper().readerForListOf(String.class).readValue(value);
        } catch (Exception e) {
            throw new RuntimeException("Error occurred while parsing JSON", e);
        }
    }

}
