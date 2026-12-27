package de.oetting.bgp.config.repository;

import de.oetting.bgp.config.entity.Config;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConfigRepository extends CrudRepository<Config, String> {
}
