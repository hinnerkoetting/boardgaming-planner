package de.oetting.bgp.config.controller;

import de.oetting.bgp.config.entity.Config;
import de.oetting.bgp.config.entity.ConfigKey;
import de.oetting.bgp.config.model.ConfigConverter;
import de.oetting.bgp.config.model.ConfigModel;
import de.oetting.bgp.config.repository.ConfigRepository;
import de.oetting.bgp.exceptions.UnprocessableEntityException;
import de.oetting.bgp.security.Role;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.StreamSupport;

@RestController
@RequestMapping(path = "api/config")
public class ConfigController {

    @Autowired
    private ConfigRepository configRepository;

    @GetMapping
    @PreAuthorize(Role.HAS_ROLE_ADMIN)
    public List<ConfigModel> listAll() {
        return StreamSupport.stream(configRepository.findAll().spliterator(), false)
                .map(ConfigConverter::convert)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(Role.HAS_ROLE_ADMIN)
    @Transactional
    public void create(ConfigModel config) {
        if (!ConfigKey.isValidKey(config.getKey())) {
            throw new UnprocessableEntityException("Invalid key: " + config.getKey());
        }
        var entity = new Config();
        entity.setKey(config.getKey());
        entity.setValue(config.getValue());
        configRepository.save(entity);
    }

    @PutMapping(path = "/{key}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize(Role.HAS_ROLE_ADMIN)
    @Transactional
    public void update(@PathVariable String key, @RequestBody ConfigModel config) {
        if (!key.equals(config.getKey())) {
            throw new UnprocessableEntityException("Key in path and body must be the same");
        }
        if (!ConfigKey.isValidKey(config.getKey())) {
            throw new UnprocessableEntityException("Invalid key: " + config.getKey());
        }
        var entity = new Config();
        entity.setKey(config.getKey());
        entity.setValue(config.getValue());
        configRepository.save(entity);
    }

    @DeleteMapping(path = "/{key}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize(Role.HAS_ROLE_ADMIN)
    @Transactional
    public void delete(@PathVariable String key) {
        configRepository.deleteById(key);
    }
}

