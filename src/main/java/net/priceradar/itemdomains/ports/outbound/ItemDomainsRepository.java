package net.priceradar.itemdomains.ports.outbound;

import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.CrudRepository;
import jakarta.transaction.Transactional;
import lombok.NonNull;
import net.priceradar.ExcludeFromJacocoGeneratedCoverage;
import net.priceradar.common.CacheableEntity;
import net.priceradar.itemdomains.core.domain.ItemDomain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ExcludeFromJacocoGeneratedCoverage
@JdbcRepository(value = "pg-connection", dialect = Dialect.POSTGRES)
public interface ItemDomainsRepository extends CacheableEntity<ItemDomain>, CrudRepository<ItemDomain, ItemDomain.Id> {

  List<ItemDomain> findAll();

  Optional<ItemDomain> findById(@NonNull ItemDomain.Id id);

  List<ItemDomain> findByItemId(@NonNull UUID itemId);

  Optional<ItemDomain> findByUri(@NonNull String uri);

  @Transactional ItemDomain save(@NonNull ItemDomain price);

  @Transactional ItemDomain update(@NonNull ItemDomain price);

  @Transactional void deleteById(@NonNull ItemDomain.Id id);

  default void cacheEvict(@NonNull String key) {}

  default void cacheEvict(@NonNull ItemDomain price) {
    cacheEvict(price.getId().getItemId().toString());
  }
}
