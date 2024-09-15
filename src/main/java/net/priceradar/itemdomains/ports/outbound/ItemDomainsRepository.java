package net.priceradar.itemdomains.ports.outbound;

import io.micronaut.cache.annotation.CacheInvalidate;
import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.CrudRepository;
import lombok.NonNull;
import net.priceradar.ExcludeFromJacocoGeneratedCoverage;
import net.priceradar.common.CacheableEntity;
import net.priceradar.itemdomains.core.domain.ItemDomain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ExcludeFromJacocoGeneratedCoverage
@JdbcRepository(dataSource = "pg", dialect = Dialect.POSTGRES)
public interface ItemDomainsRepository extends CacheableEntity<ItemDomain>, CrudRepository<ItemDomain, ItemDomain.Id> {

    List<ItemDomain> findAll();

    Optional<ItemDomain> findById(ItemDomain.Id id);

    List<ItemDomain> findByItemId(UUID itemId);

    Optional<ItemDomain> findByUri(String uri);

    void deleteById(ItemDomain.Id id);

    @CacheInvalidate
    default void cacheEvict(@NonNull String key) {
    }

    default void cacheEvict(@NonNull ItemDomain price) {
        cacheEvict(price.getId().getItemId().toString());
    }
}
