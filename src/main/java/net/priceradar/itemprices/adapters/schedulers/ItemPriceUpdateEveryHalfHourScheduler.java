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
public class ItemPriceUpdateEveryHalfHourScheduler extends ItemPriceUpdateBaseScheduler {

    @Property(name = BASE_KEY + ".every-half-hour")
    List<String> categories;

    public ItemPriceUpdateEveryHalfHourScheduler(CategoryService categorySvc, ItemService itemSvc, ItemPricesService itemPricesSvc) {
        super(categorySvc, itemSvc, itemPricesSvc);
    }

    @Scheduled(fixedRate = "30m")
    void trigger() {
        log.info("Triggered ItemPriceUpdateEveryHalfHourScheduler.trigger({})", categories);
        categories.forEach(cat -> startVirtualThread(() -> fetchNewPriceForItemsOfCategory(fetchCategory(cat))));
    }
}
