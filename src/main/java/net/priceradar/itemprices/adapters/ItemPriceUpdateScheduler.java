package net.priceradar.itemprices.adapters;

import io.micronaut.context.annotation.Property;
import io.micronaut.context.annotation.Requires;
import io.micronaut.scheduling.annotation.Scheduled;
import jakarta.inject.Singleton;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.priceradar.PriceRadarException;
import net.priceradar.categories.core.domain.Category;
import net.priceradar.categories.ports.inbound.CategoryService;
import net.priceradar.itemprices.core.domain.ItemPrice;
import net.priceradar.itemprices.ports.inbound.ItemPricesService;
import net.priceradar.items.ports.inbound.ItemService;

import java.util.List;
import java.util.Map;

import static java.lang.String.format;
import static java.time.Instant.now;
import static org.apache.commons.lang3.BooleanUtils.TRUE;

@Slf4j
@Singleton
@RequiredArgsConstructor
@Requires(property = "features.item-prices.categories-update-scheduler.enabled", value = TRUE)
public class ItemPriceUpdateScheduler {

    private static final String BASE_KEY = "features.item-prices.categories-update-scheduler";
    private static final String CATEGORY_SEP = "::";

    private final CategoryService categoryService;
    private final ItemService itemService;
    private final ItemPricesService itemPricesService;
    // private final ItemPriceUpdateEventProducer itemPriceUpdateEventProducer;

    @Scheduled(cron = /* every half hour */ "*/5 * * * *")
    void triggerEveryFiveMinutes(@Property(name = BASE_KEY + ".every-five-minutes") @NonNull List<String> categories) {
        log.info("Triggered ItemPriceUpdateScheduler.triggerEveryFiveMinutes({})", categories);
        fetchNewPriceForItemsOfCategories(categories);
    }

    @Scheduled(cron = /* every half hour */ "*/30 * * * *")
    void triggerEveryHalfHour(@Property(name = BASE_KEY + ".every-half-hour") @NonNull List<String> categories) {
        log.info("Triggered ItemPriceUpdateScheduler.triggerEveryHalfHour({})", categories);
        fetchNewPriceForItemsOfCategories(categories);
    }

    @Scheduled(cron = /* every hour */ "1 */1 * * *")
    void triggerEveryHour(@Property(name = BASE_KEY + ".every-hour") @NonNull List<String> categories) {
        log.info("Triggered ItemPriceUpdateScheduler.triggerEveryHour({})", categories);
        fetchNewPriceForItemsOfCategories(categories);
    }

    @Scheduled(cron = /* every half-day */ "2 */12 * * *")
    void triggerEveryHalfDay(@Property(name = BASE_KEY + ".every-half-day") @NonNull List<String> categories) {
        log.info("Triggered ItemPriceUpdateScheduler.triggerEveryHalfDay({})", categories);
        fetchNewPriceForItemsOfCategories(categories);
    }

    @Scheduled(cron = /* every day */ "3 * */1 * *")
    void triggerEveryDay(@Property(name = BASE_KEY + ".every-day") @NonNull List<String> categories) {
        log.info("Triggered ItemPriceUpdateScheduler.triggerEveryDay({})", categories);
        fetchNewPriceForItemsOfCategories(categories);
    }

    @Scheduled(cron = /* every other day */ "4 * */2 * *")
    void triggerEveryOtherDay(@Property(name = BASE_KEY + ".every-other-day") @NonNull List<String> categories) {
        log.info("Triggered ItemPriceUpdateScheduler.triggerEveryOtherDay({})", categories);
        fetchNewPriceForItemsOfCategories(categories);
    }

    @Scheduled(cron = /* every other day */ "5 * */7 * *")
    void triggerEveryWeek(@Property(name = BASE_KEY + ".every-week") @NonNull List<String> categories) {
        log.info("Triggered ItemPriceUpdateScheduler.triggerEveryWeek({})", categories);
        fetchNewPriceForItemsOfCategories(categories);
    }

    private void fetchNewPriceForItemsOfCategories(@NonNull List<String> categories) {
        categories.forEach(category -> fetchNewPriceForItemsOfCategory(fetchCategory(category)));
    }

    private Category fetchCategory(@NonNull final String category) {
        var group = category.split(CATEGORY_SEP)[0];
        var subgroup = category.split(CATEGORY_SEP)[1];
        return categoryService.findByGroupAndSubgroup(group, subgroup)
                .orElseThrow(() -> new PriceRadarException(format("no category found by %s, %s", group, subgroup), null));
    }

    private void fetchNewPriceForItemsOfCategory(@NonNull Category category) {
        var items = itemService.findByCategoryId(category.getId());
        items.forEach(item ->
                item.getDomains().forEach(domain -> { // TODO produce price-change-event
                    var itemPrice = itemPricesService.fetchNewPriceForItemInDomain(item, domain.getId().getDomainId());
                    // itemPrice.ifPresent(price -> itemPriceUpdateEventProducer.produce(itemPrice.get())); TODO reinstate kafka

                    itemPrice.ifPresent(price -> { // TODO remove in favour of kafka
                        final var newPriceId = new ItemPrice.Id(item.getId(), now());
                        var id = itemPricesService.save(new ItemPrice(newPriceId, price.getPriceInEur(), Map.of()));
                        log.info("updated item price {}", id);
                    });
                })
        );
    }
}
