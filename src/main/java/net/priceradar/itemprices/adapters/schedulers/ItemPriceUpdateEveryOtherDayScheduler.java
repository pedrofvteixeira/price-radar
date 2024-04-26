package net.priceradar.itemprices.adapters.schedulers;

import io.micronaut.context.annotation.Property;
import io.micronaut.context.annotation.Requires;
import io.micronaut.scheduling.annotation.Scheduled;
import jakarta.inject.Singleton;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import net.priceradar.categories.ports.inbound.CategoryService;
import net.priceradar.itemprices.ports.inbound.ItemPricesService;
import net.priceradar.items.ports.inbound.ItemService;

import java.util.List;

import static org.apache.commons.lang3.BooleanUtils.TRUE;

@Slf4j
@Singleton
@Requires(property = "features.item-prices.categories-update-scheduler.enabled", value = TRUE)
public class ItemPriceUpdateEveryOtherDayScheduler extends ItemPriceUpdateBaseScheduler {

    public ItemPriceUpdateEveryOtherDayScheduler(CategoryService categoryService,
                                                 ItemService itemService,
                                                 ItemPricesService itemPricesService) {
        super(categoryService, itemService, itemPricesService);
    }

    @Scheduled(cron = /* every other day */ "0 */48 * * *")
    void trigger(@Property(name = BASE_KEY + ".every-other-day") @NonNull List<String> categories) {
        log.info("Triggered ItemPriceUpdateEveryOtherDayScheduler.trigger({})", categories);
        categories.forEach(cat -> fetchNewPriceForItemsOfCategory(fetchCategory(cat)));
    }
}
