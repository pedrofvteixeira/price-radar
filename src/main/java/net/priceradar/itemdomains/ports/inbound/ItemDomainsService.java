package net.priceradar.itemdomains.ports.inbound;

import net.priceradar.common.CacheableEntity;
import net.priceradar.itemdomains.core.domain.ItemDomain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ItemDomainsService extends CacheableEntity<ItemDomain> {

    List<ItemDomain> findAll();

    Optional<ItemDomain> findById(ItemDomain.Id id);

    List<ItemDomain> findByItemId(UUID itemId);

    ItemDomain.Id save(ItemDomain price);

    ItemDomain.Id update(ItemDomain category);

    Boolean deleteById(ItemDomain.Id id);
}
