package net.priceradar.itemprices.adapters;

import io.micronaut.configuration.kafka.annotation.ErrorStrategy;
import io.micronaut.configuration.kafka.annotation.KafkaListener;
import io.micronaut.configuration.kafka.annotation.Topic;
import io.micronaut.context.annotation.Requires;
import io.micronaut.messaging.annotation.MessageBody;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.priceradar.ItemPriceUpdateEventValue;
import net.priceradar.itemprices.core.domain.ItemPrice;
import net.priceradar.itemprices.ports.inbound.ItemPricesService;

import java.math.BigDecimal;
import java.util.Map;

import static io.micronaut.configuration.kafka.annotation.ErrorStrategyValue.RETRY_EXPONENTIALLY_ON_ERROR;
import static io.micronaut.configuration.kafka.annotation.OffsetStrategy.SYNC_PER_RECORD;
import static java.lang.String.format;
import static net.priceradar.PriceRadarException.onCreate;
import static org.apache.commons.lang3.BooleanUtils.TRUE;

@Slf4j
@AllArgsConstructor
@KafkaListener(
        groupId = "item-price-update-consumer-group-v1",
        offsetStrategy = SYNC_PER_RECORD,
        errorStrategy = @ErrorStrategy(value = RETRY_EXPONENTIALLY_ON_ERROR, retryCount = 10, retryDelay = "500ms", handleAllExceptions = true)
)
@Requires(property = "features.item-prices.kafka.update.enabled", value = TRUE)
public class ItemPriceUpdateConsumer {

    private ItemPricesService service;

    @Topic("item-price-update-event")
    void consume(@MessageBody final ItemPriceUpdateEventValue val) {
        log.info("ItemPriceUpdateConsumer.consume({})", val);
        try {
            var id = service.update(new ItemPrice(new ItemPrice.Id(val.getItemId(), val.getUpdatedAt()), new BigDecimal(val.getPriceInEur()), Map.of()));
            log.info("updated item price {}", id);
        } catch (Exception ex) {
            log.error("error during ItemPriceUpdateConsumer.consume({})", val, ex);
            throw onCreate(format("error during ItemPriceUpdateConsumer.consume(%s)", val), ex);
        }
    }
}