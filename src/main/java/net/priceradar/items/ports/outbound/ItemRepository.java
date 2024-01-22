package net.priceradar.items.ports.outbound;

import io.micronaut.data.annotation.Join;
import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.CrudRepository;
import jakarta.transaction.Transactional;
import lombok.NonNull;
import net.priceradar.ExcludeFromJacocoGeneratedCoverage;
import net.priceradar.common.CacheableEntity;
import net.priceradar.items.core.domain.Item;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ExcludeFromJacocoGeneratedCoverage
@JdbcRepository(value = "pg-connection", dialect = Dialect.POSTGRES)
public interface ItemRepository extends CacheableEntity<Item>, CrudRepository<Item, UUID> {

  @Join(value = "category") // Category is @NonNull and part of Item's constructor
  @Join(value = "prices", type = Join.Type.LEFT_FETCH) // List<ItemPrice> is @NonNull and part of Item's constructor
  @Join(value = "domains", type = Join.Type.LEFT_FETCH) // List<ItemDomain> is @NonNull and part of Item's constructor
  List<Item> findAll();

  @Join(value = "category") // Category is @NonNull and part of Item's constructor
  @Join(value = "prices", type = Join.Type.LEFT_FETCH) // List<ItemPrice> is @NonNull and part of Item's constructor
  @Join(value = "domains", type = Join.Type.LEFT_FETCH) // List<ItemDomain> is @NonNull and part of Item's constructor
  Optional<Item> findById(@NonNull UUID id);

  @Join(value = "category") // Category is @NonNull and part of Item's constructor
  @Join(value = "prices", type = Join.Type.LEFT_FETCH) // List<ItemPrice> is @NonNull and part of Item's constructor
  @Join(value = "domains", type = Join.Type.LEFT_FETCH) // List<ItemDomain> is @NonNull and part of Item's constructor
  List<Item> findByCategoryId(@NonNull Integer categoryId);

  @Transactional Item save(@NonNull Item item);

  @Transactional Item update(@NonNull Item item);

  @Transactional void deleteById(@NonNull UUID id);

  default void cacheEvict(@NonNull String key) {}

  default void cacheEvict(@NonNull Item item) {
    cacheEvict(item.getId().toString());
    cacheEvict(item.getCategory().getId().toString());
  }
}
