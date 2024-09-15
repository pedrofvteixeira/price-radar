package net.priceradar.itemprices.ports.outbound;

import io.micronaut.cache.annotation.CacheInvalidate;
import io.micronaut.data.annotation.Query;
import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.CrudRepository;
import lombok.NonNull;
import net.priceradar.ExcludeFromJacocoGeneratedCoverage;
import net.priceradar.common.CacheableEntity;
import net.priceradar.itemprices.core.domain.ItemPrice;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ExcludeFromJacocoGeneratedCoverage
@JdbcRepository(dataSource = "pg", dialect = Dialect.POSTGRES)
public interface ItemPricesRepository extends CacheableEntity<ItemPrice>, CrudRepository<ItemPrice, ItemPrice.Id> {

    List<ItemPrice> findAll();

    Optional<ItemPrice> findById(ItemPrice.Id id);

    @Query("""
            SELECT *
            FROM item_prices
            WHERE item_id = :itemId
            ORDER BY created_at DESC
            LIMIT 1
            """)
    Optional<ItemPrice> findLatestByItemId(UUID itemId);

    List<ItemPrice> findByItemId(UUID itemId);

    void deleteById(ItemPrice.Id id);

    default void cacheEvictLatestPrices(String key) {
    }

    @CacheInvalidate
    default void cacheEvict(@NonNull String key) {
    }

    default void cacheEvict(@NonNull ItemPrice price) {
        cacheEvict(price.getId().getItemId().toString());
        cacheEvictLatestPrices(price.getId().getItemId().toString());
    }
}
