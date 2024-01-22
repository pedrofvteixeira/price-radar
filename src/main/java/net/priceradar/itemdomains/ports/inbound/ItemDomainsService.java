package net.priceradar.itemdomains.ports.inbound;

import jakarta.validation.Valid;
import lombok.NonNull;
import net.priceradar.common.CacheableEntity;
import net.priceradar.itemdomains.core.domain.ItemDomain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ItemDomainsService extends CacheableEntity<ItemDomain> {

  List<ItemDomain> findAll();

  Optional<ItemDomain> findById(@NonNull ItemDomain.Id id);

  List<ItemDomain> findByItemId(@NonNull UUID itemId);

  ItemDomain.Id save(@NonNull @Valid ItemDomain price);

  ItemDomain.Id update(@NonNull @Valid ItemDomain category);

  Boolean deleteById(@NonNull ItemDomain.Id id);
}
