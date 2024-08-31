package net.priceradar.itemprices.adapters.schedulers;

import io.micronaut.context.annotation.Property;
import io.micronaut.context.annotation.Requires;
import io.micronaut.scheduling.annotation.Scheduled;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import net.priceradar.categories.ports.inbound.CategoryService;
import net.priceradar.itemprices.ports.inbound.ItemPricesService;
import net.priceradar.items.ports.inbound.ItemService;

import java.util.List;

import static java.lang.Thread.startVirtualThread;
import static org.apache.commons.lang3.BooleanUtils.TRUE;

@Slf4j
@Singleton
@Requires(property = "features.item-prices.categories-update-scheduler.enabled", value = TRUE)
public class ItemPriceUpdateEveryHourScheduler extends ItemPriceUpdateBaseScheduler {

    @Property(name = BASE_KEY + ".every-hour")
    List<String> categories;

    public ItemPriceUpdateEveryHourScheduler(CategoryService categorySvc, ItemService itemSvc, ItemPricesService itemPricesSvc) {
        super(categorySvc, itemSvc, itemPricesSvc);
    }

    @Scheduled(fixedRate = "1h")
    void trigger() {
        log.info("Triggered ItemPriceUpdateEveryHourScheduler.trigger({})", categories);
        categories.forEach(cat -> startVirtualThread(() -> fetchNewPriceForItemsOfCategory(fetchCategory(cat))));
    }
}
