package net.priceradar.items.core;

import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.priceradar.categories.core.domain.Category;
import net.priceradar.categories.ports.outbound.CategoryRepository;
import net.priceradar.common.Utils;
import net.priceradar.domains.core.domain.Domain;
import net.priceradar.domains.ports.inbound.DomainPriceService;
import net.priceradar.domains.ports.outbound.DomainRepository;
import net.priceradar.domains.ports.outbound.WebParser;
import net.priceradar.itemdomains.core.domain.ItemDomain;
import net.priceradar.itemdomains.ports.outbound.ItemDomainsRepository;
import net.priceradar.itemimages.core.domain.ItemImage;
import net.priceradar.itemprices.core.domain.ItemPrice;
import net.priceradar.itemprices.ports.outbound.ItemPricesRepository;
import net.priceradar.items.core.domain.Item;
import net.priceradar.items.ports.inbound.ItemService;
import net.priceradar.items.ports.outbound.ItemRepository;

import java.net.URI;
import java.util.*;

import static java.lang.String.format;
import static java.time.Instant.now;
import static java.util.Optional.empty;
import static lombok.AccessLevel.PROTECTED;
import static net.priceradar.PriceRadarException.*;
import static org.apache.commons.lang3.ObjectUtils.isNotEmpty;

@Slf4j
@Singleton
@Getter(PROTECTED)
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {

    private final WebParser webParser;
    private final ItemRepository itemRepository;
    private final DomainRepository domainRepository;
    private final CategoryRepository categoryRepository;
    private final DomainPriceService domainPriceService;
    // private final ItemRegisteredEventProducer itemRegisteredProducer; TODO reinstate kafka
    private final ItemDomainsRepository itemDomainRepository;
    private final ItemPricesRepository itemPricesRepository;

    @Override
    public UUID register(@NonNull URI uri, @NonNull String group, @NonNull String subgroup, @NonNull Map<String, String> metadata) {
        try {
            var url = Utils.getStringUrl(uri);
            var itemDomain = itemDomainRepository.findByUri(url);

            // item already exists ?
            if (itemDomain.isPresent()) {
                var itemId = itemDomain.get().getId().getItemId();
                // return itemRegisteredProducer.produce(uri, itemId, Map.of("item_id", itemId.toString()), onCreate("item already exists")); TODO reinstate kafka
                return itemId; // TODO remove in favor of kafka
            }

            // new item
            var category = getCategory(group, subgroup);
            var domain = getDomain(uri);
            var newItem = itemRepository.save(buildItem(url, category, domain));
            return newItem.getId();
            // return itemRegisteredProducer.produce(newItem); TODO reinstate kafka

        } catch (Exception ex) {
            throw onCreate(format("error registering [uri=%s][group=%s][subgroup=%s][metadata=%s]", uri, group, subgroup, metadata), ex);
        }
    }

    @Override
    public List<Item> findAll(boolean includePriceHistory) {
        return itemRepository.findAll(includePriceHistory);
    }

    @Override
    public Optional<Item> findById(@NonNull UUID id) {
        return getItemRepository().findById(id);
    }

    @Override
    public List<Item> findByCategoryId(@NonNull Integer id, boolean includePriceHistory) {
        return getItemRepository().findByCategoryId(id, includePriceHistory);
    }

    @Override
    public List<Item> findByGroup(@NonNull String group, boolean includePriceHistory) {
        if (Utils.containsSqlReservedKeywords(group)) {
            throw onRead(String.format("'%s' contains SQL reserved keyword", group), null);
        }
        return getItemRepository().findByGroup(group, includePriceHistory);
    }

    @Override
    public List<Item> findByGroupAndSubgroup(@NonNull String group, @NonNull String subgroup, boolean includePriceHistory) {
        if (Utils.containsSqlReservedKeywords(group) || Utils.containsSqlReservedKeywords(subgroup)) {
            throw onRead(String.format("one-of '%s', '%s' contains SQL reserved keyword", group, subgroup), null);
        }
        return getItemRepository().findByGroupAndSubgroup(group, subgroup, includePriceHistory);
    }

    @Override
    @Transactional
    public Item save(@NonNull @Valid Item item) {
        try {
            var it = getItemRepository().save(item);
            log.info("created item {}", it);
            cacheEvict(it); // findAll, findById, ... might need refreshing
            return it;
        } catch (Exception ex) {
            log.error("error creating item {}", item, ex);
            throw onCreate(format("%s", item), ex);
        }
    }

    @Override
    @Transactional
    public UUID update(@NonNull @Valid Item item) {
        try {
            var it = getItemRepository().update(item);
            log.info("updated item {}", it);
            cacheEvict(it); // findAll, findById, ... might need refreshing
            return it.getId();
        } catch (Exception ex) {
            log.error("error updating item {}", item, ex);
            throw onUpdate(format("%s", item), ex);
        }
    }

    @Override
    @Transactional
    public Boolean deleteById(@NonNull UUID id) {
        try {
            var it = getItemRepository().findById(id);
            if (it.isEmpty()) {
                return false;
            }
            getItemRepository().deleteById(id);
            log.info("deleted item {}", it);
            cacheEvict(it.get()); // findAll, findById, ... might need refreshing
            return true;
        } catch (Exception ex) {
            log.error("error deleting item {}", id, ex);
            throw onDelete(format("%s", id), ex);
        }
    }

    @Override
    public void cacheEvict(@NonNull Item item) {
        getItemRepository().cacheEvict(item);
    }

    private Item buildItem(@NonNull String url, @NonNull Category category, @NonNull Domain domain) {
        var price = domainPriceService.fetchPriceFromUrl(url, domain)
                .orElseThrow(() -> onRead(format("Unable to locate a price [url=%s][domain=%s]", url, domain), null));
        Optional<String> name = isNotEmpty(domain.getNameXpath()) ? webParser.getText(url, domain.getNameXpath()) : empty();

        var itemId = UUID.randomUUID();

        /* TODO integrate with wayback */
        final Map<String, String> metadata = new HashMap<>();
        if (domain.getAdditionalXpaths()!=null) {
            domain.getAdditionalXpaths().forEach((k, v) -> {
                var innerText = webParser.getText(url, v);
                if (innerText!=null && innerText.isPresent()) {
                    metadata.put(k, innerText.get());
                }
            });
        }

        var thumbnailUrl = "";
        var itemImages = new ArrayList<ItemImage>();
        if (isNotEmpty(domain.getThumbnailXpath())) {
            var innerText = webParser.getImageUrl(url, domain.getThumbnailXpath());
            if (innerText!=null && innerText.isPresent()) {
                thumbnailUrl = innerText.get().trim();
                itemImages.add(new ItemImage(new ItemImage.Id(itemId, thumbnailUrl)));
            }
        }

        var itemPrices = List.of(new ItemPrice(new ItemPrice.Id(itemId, now()), price, Map.of()));
        var itemDomains = List.of(new ItemDomain(new ItemDomain.Id(itemId, domain.getId()), url, thumbnailUrl, now(), Map.of()));
        return new Item(itemId, name.orElse(""), category, itemPrices, itemImages, itemDomains, metadata, now(), now(), true /* active */);
    }

    private Category getCategory(@NonNull String group, @NonNull String subgroup) {
        return getCategoryRepository().findByGroupAndSubgroup(group, subgroup)
                .orElseThrow(() -> onRead(format("Unable to fetch category [group=%s][subgroup=%s]", group, subgroup)));
    }

    private Domain getDomain(@NonNull URI uri) {
        try {
            String host = Utils.parseHostFromUrl(uri.toURL());
            return getDomainRepository().findById(host).orElseThrow(() -> onRead(format("No domain found for %s", host)));
        } catch (Exception ex) {
            log.error("", ex);
            throw onRead("", ex);
        }
    }
}
