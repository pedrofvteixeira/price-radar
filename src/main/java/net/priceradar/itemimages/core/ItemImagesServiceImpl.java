package net.priceradar.itemimages.core;

import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.priceradar.itemimages.core.domain.ItemImage;
import net.priceradar.itemimages.ports.inbound.ItemImagesService;
import net.priceradar.itemimages.ports.outbound.ItemImagesRepository;

import java.util.List;
import java.util.UUID;

import static java.lang.String.format;
import static net.priceradar.PriceRadarException.*;

@Slf4j
@Singleton
@RequiredArgsConstructor
public class ItemImagesServiceImpl implements ItemImagesService {

    private final ItemImagesRepository repository;

    @Override
    public List<ItemImage> findAll() {
        return repository.findAll();
    }

    @Override
    public List<ItemImage> findByItemId(@NonNull UUID itemId) {
        return repository.findByItemId(itemId);
    }

    @Override
    @Transactional
    public ItemImage.Id save(@NonNull @Valid ItemImage itemImage) {
        try {
            var image = repository.save(itemImage);
            log.info("created item image id {}", image);
            cacheEvict(image);
            return image.getId();
        } catch (Exception ex) {
            log.error("error creating item image {}", itemImage, ex);
            throw onCreate(format("%s", itemImage), ex);
        }
    }

    @Override
    @Transactional
    public ItemImage.Id update(@NonNull @Valid ItemImage itemImage) {
        try {
            var image = repository.update(itemImage);
            log.info("updated item image id {}", image);
            cacheEvict(image);
            return image.getId();
        } catch (Exception ex) {
            log.error("error updating item image {}", itemImage, ex);
            throw onUpdate(format("%s", itemImage), ex);
        }
    }

    @Override
    @Transactional
    public Boolean deleteById(@NonNull @Valid ItemImage.Id id) {
        try {
            var image = repository.findById(id);
            if (image.isEmpty()) {
                return false;
            }
            repository.deleteById(id);
            log.info("deleted item image {}", image);
            cacheEvict(image.get());
            return true;
        } catch (Exception ex) {
            log.error("error deleting item image {}", id, ex);
            throw onDelete(format("%s", id), ex);
        }
    }

    @Override
    public void cacheEvict(@NonNull @Valid ItemImage itemImage) {
        repository.cacheEvict(itemImage);
    }
}
