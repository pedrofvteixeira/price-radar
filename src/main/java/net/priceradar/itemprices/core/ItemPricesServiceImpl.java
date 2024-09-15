package net.priceradar.itemprices.core;

import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.priceradar.domains.ports.inbound.DomainPriceService;
import net.priceradar.itemprices.core.domain.ItemPrice;
import net.priceradar.itemprices.ports.inbound.ItemPricesService;
import net.priceradar.itemprices.ports.outbound.ItemPricesRepository;
import net.priceradar.items.core.domain.Item;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static java.lang.String.format;
import static java.time.Instant.now;
import static net.priceradar.PriceRadarException.*;

@Slf4j
@Singleton
@RequiredArgsConstructor
public class ItemPricesServiceImpl implements ItemPricesService {

    private final ItemPricesRepository repository;
    private final DomainPriceService domainPriceService;

    @Override
    public Optional<ItemPrice> fetchNewPriceForItemInDomain(@NonNull @Valid Item item, @NonNull String domainId) {
        var itemDomain = item.getDomains().stream().filter(i -> domainId.equals(i.getId().getDomainId())).findFirst()
                .orElseThrow(() -> onRead(format("Item %s does not have domainId %s", item, domainId), null));

        var price = domainPriceService.fetchPriceFromUrl(itemDomain.getUri(), domainId)
                .orElseThrow(() -> onRead(format("Unable to locate a price [url=%s][domainId=%s]", itemDomain.getUri(), domainId), null));
        return Optional.of(new ItemPrice(new ItemPrice.Id(item.getId(), now()), price, Map.of()));
    }

    @Override
    public List<ItemPrice> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<ItemPrice> findById(@NonNull @Valid ItemPrice.Id id) {
        return repository.findById(id);
    }

    @Override
    public List<ItemPrice> findByItemId(@NonNull UUID itemId) {
        return repository.findByItemId(itemId);
    }

    @Override
    public Optional<ItemPrice> findLatestByItemId(@NonNull UUID itemId) {
        return repository.findLatestByItemId(itemId);
    }

    @Override
    @Transactional
    public ItemPrice.Id save(@NonNull @Valid ItemPrice itemPrice) {
        try {
            var price = repository.save(itemPrice);
            cacheEvict(price);
            log.info("created item price {}", price);
            return price.getId();
        } catch (Exception ex) {
            log.error("error creating item price {}", itemPrice, ex);
            throw onCreate(format("%s", itemPrice), ex);
        }
    }

    @Override
    @Transactional
    public ItemPrice.Id update(@NonNull @Valid ItemPrice itemPrice) {
        try {
            var price = repository.update(itemPrice);
            cacheEvict(price);
            log.info("updated item price {}", price);
            return price.getId();
        } catch (Exception ex) {
            log.error("error updating item price {}", itemPrice, ex);
            throw onUpdate(format("%s", itemPrice), ex);
        }
    }

    @Override
    @Transactional
    public Boolean deleteById(@NonNull @Valid ItemPrice.Id id) {
        try {
            var price = repository.findById(id);
            if (price.isEmpty()) {
                return false;
            }
            repository.deleteById(id);
            cacheEvict(price.get());
            log.info("deleted item price {}", price);
            return true;
        } catch (Exception ex) {
            log.error("error deleting item price {}", id, ex);
            throw onDelete(format("%s", id), ex);
        }
    }

    @Override
    public void cacheEvict(@NonNull @Valid ItemPrice price) {
        repository.cacheEvict(price);
    }
}
