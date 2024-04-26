package net.priceradar.itemprices.adapters.schedulers;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import net.priceradar.categories.core.domain.Category;
import net.priceradar.categories.ports.inbound.CategoryService;
import net.priceradar.itemprices.core.domain.ItemPrice;
import net.priceradar.itemprices.ports.inbound.ItemPricesService;
import net.priceradar.items.ports.inbound.ItemService;

import java.util.Map;

import static java.lang.String.format;
import static java.time.Instant.now;
import static net.priceradar.PriceRadarException.onRead;

@RequiredArgsConstructor
public abstract class ItemPriceUpdateBaseScheduler {

    public static final String BASE_KEY = "features.item-prices.categories-update-scheduler";
    public static final String CATEGORY_SEP = "::";

    private final CategoryService categoryService;
    private final ItemService itemService;
    private final ItemPricesService itemPricesService;
    // private ItemPriceUpdateEventProducer itemPriceUpdateEventProducer;

    protected Category fetchCategory(@NonNull final String category) {
        var group = category.split(CATEGORY_SEP)[0];
        var subgroup = category.split(CATEGORY_SEP)[1];
        return categoryService.findByGroupAndSubgroup(group, subgroup)
                .orElseThrow(() -> onRead(format("no category found by %s, %s", group, subgroup), null));
    }

    protected void fetchNewPriceForItemsOfCategory(@NonNull Category category) {
        var items = itemService.findByCategoryId(category.getId(), /* includePriceHistory */ false);
        items.forEach(item ->
                item.getDomains().forEach(domain -> { // TODO produce price-change-event
                    var itemPrice = itemPricesService.fetchNewPriceForItemInDomain(item, domain.getId().getDomainId());
                    // itemPrice.ifPresent(price -> itemPriceUpdateEventProducer.produce(itemPrice.get())); TODO reinstate kafka

                    // TODO remove in favour of kafka
                    itemPrice.ifPresent(p ->
                            itemPricesService.save(new ItemPrice(new ItemPrice.Id(item.getId(), now()), p.getPriceInEur(), Map.of())));
                })
        );
    }
}
