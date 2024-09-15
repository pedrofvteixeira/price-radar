package net.priceradar.domains.ports.inbound;

import net.priceradar.common.CacheableEntity;
import net.priceradar.domains.core.domain.Domain;

import java.util.List;
import java.util.Optional;

public interface DomainService extends CacheableEntity<Domain> {

    List<Domain> findAll();

    List<String> findDistinctDomainNames();

    Optional<Domain> findById(String id);

    String save(Domain domain);

    String update(Domain domain);

    Boolean deleteById(String id);
}
