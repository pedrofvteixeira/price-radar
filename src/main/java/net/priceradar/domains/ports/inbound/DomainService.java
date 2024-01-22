package net.priceradar.domains.ports.inbound;

import jakarta.validation.Valid;
import lombok.NonNull;
import net.priceradar.common.CacheableEntity;
import net.priceradar.domains.core.domain.Domain;

import java.util.List;
import java.util.Optional;

public interface DomainService extends CacheableEntity<Domain> {

  List<Domain> findAll();

  List<String> findDistinctDomainNames();

  Optional<Domain> findById(@NonNull String id);

  String save(@NonNull @Valid Domain domain);

  String update(@NonNull @Valid Domain domain);

  Boolean deleteById(@NonNull String id);
}
