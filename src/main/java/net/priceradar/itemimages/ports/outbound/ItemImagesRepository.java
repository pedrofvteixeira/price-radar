package net.priceradar.itemimages.ports.outbound;

import io.micronaut.cache.annotation.CacheInvalidate;
import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.repository.CrudRepository;
import lombok.NonNull;
import net.priceradar.ExcludeFromJacocoGeneratedCoverage;
import net.priceradar.common.CacheableEntity;
import net.priceradar.itemdomains.core.domain.ItemDomain;
import net.priceradar.itemimages.core.domain.ItemImage;

import java.util.List;
import java.util.UUID;

import static io.micronaut.data.model.query.builder.sql.Dialect.POSTGRES;

@ExcludeFromJacocoGeneratedCoverage
@JdbcRepository(dataSource = "pg", dialect = POSTGRES)
public interface ItemImagesRepository extends CacheableEntity<ItemImage>, CrudRepository<ItemImage, ItemImage.Id> {

    List<ItemImage> findAll();

    List<ItemImage> findByItemId(UUID itemId);

    @CacheInvalidate
    default void cacheEvict(@NonNull String key) {
    }

    default void cacheEvict(@NonNull ItemDomain price) {
        cacheEvict(price.getId().getItemId().toString());
    }
}
