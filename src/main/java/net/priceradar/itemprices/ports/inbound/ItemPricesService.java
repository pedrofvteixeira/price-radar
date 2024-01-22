package net.priceradar.itemprices.ports.inbound;

import jakarta.validation.Valid;
import lombok.NonNull;
import net.priceradar.common.CacheableEntity;
import net.priceradar.itemprices.core.domain.ItemPrice;
import net.priceradar.items.core.domain.Item;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ItemPricesService extends CacheableEntity<ItemPrice> {

  List<ItemPrice> findAll();

  Optional<ItemPrice> findById(@NonNull ItemPrice.Id id);

  List<ItemPrice> findByItemId(@NonNull UUID itemId);

  Optional<ItemPrice> findLatestByItemId(@NonNull UUID itemId);

  Optional<ItemPrice> fetchNewPriceForItemInDomain(@NonNull Item item, @NonNull String domainId);

  ItemPrice.Id save(@NonNull @Valid ItemPrice price);

  ItemPrice.Id update(@NonNull @Valid ItemPrice category);

  Boolean deleteById(@NonNull ItemPrice.Id id);
}
