package net.priceradar.itemimages.ports.inbound;

import net.priceradar.common.CacheableEntity;
import net.priceradar.itemimages.core.domain.ItemImage;

import java.util.List;
import java.util.UUID;

public interface ItemImagesService extends CacheableEntity<ItemImage> {

    List<ItemImage> findAll();

    List<ItemImage> findByItemId(UUID itemId);

    ItemImage.Id save(ItemImage image);

    ItemImage.Id update(ItemImage image);

    Boolean deleteById(ItemImage.Id id);
}
