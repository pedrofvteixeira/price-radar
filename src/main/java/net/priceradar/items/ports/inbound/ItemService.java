package net.priceradar.items.ports.inbound;

import net.priceradar.common.CacheableEntity;
import net.priceradar.items.core.domain.Item;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface ItemService extends CacheableEntity<Item> {

    List<Item> findAll(boolean includePriceHistory);

    Optional<Item> findById(UUID id);

    List<Item> findByCategoryId(Integer id, boolean includePriceHistory);

    List<Item> findByGroup(String group, boolean includePriceHistory);

    List<Item> findByGroupAndSubgroup(String group, String subgroup, boolean includePriceHistory);

    UUID register(URI url, String group, String subgroup, Map<String, String> metadata);

    Item save(Item item);

    UUID update(Item item);

    Boolean deleteById(UUID id);
}
