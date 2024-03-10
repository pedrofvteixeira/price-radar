package net.priceradar.items.ports.inbound;

import lombok.NonNull;
import net.priceradar.common.CacheableEntity;
import net.priceradar.items.core.domain.Item;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface ItemService extends CacheableEntity<Item> {

    List<Item> findAll(boolean includePriceHistory);

    Optional<Item> findById(@NonNull UUID id);

    List<Item> findByCategoryId(@NonNull Integer id, boolean includePriceHistory);

    List<Item> findByGroup(@NonNull String group, boolean includePriceHistory);

    List<Item> findByGroupAndSubgroup(@NonNull String group, @NonNull String subgroup, boolean includePriceHistory);

    UUID register(@NonNull URI url, @NonNull String group, @NonNull String subgroup, @NonNull Map<String, String> metadata);

    Item save(@NonNull Item item);

    UUID update(@NonNull Item item);

    Boolean deleteById(@NonNull UUID id);
}
