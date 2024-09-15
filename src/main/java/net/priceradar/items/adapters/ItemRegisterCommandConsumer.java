package net.priceradar.items.adapters;

import io.micronaut.configuration.kafka.annotation.ErrorStrategy;
import io.micronaut.configuration.kafka.annotation.KafkaListener;
import io.micronaut.configuration.kafka.annotation.Topic;
import io.micronaut.context.annotation.Requires;
import io.micronaut.messaging.annotation.MessageBody;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.priceradar.ItemRegisterCommandValue;
import net.priceradar.PriceRadarException;
import net.priceradar.items.ports.inbound.ItemService;

import java.util.List;
import java.util.Map;

import static io.micronaut.configuration.kafka.annotation.ErrorStrategyValue.RETRY_EXPONENTIALLY_ON_ERROR;
import static io.micronaut.configuration.kafka.annotation.OffsetStrategy.SYNC_PER_RECORD;
import static java.lang.String.format;
import static org.apache.commons.lang3.BooleanUtils.TRUE;

@Slf4j
@AllArgsConstructor
@KafkaListener(
        groupId = "item-created-consumer-group-v1",
        offsetStrategy = SYNC_PER_RECORD,
        errorStrategy = @ErrorStrategy(value = RETRY_EXPONENTIALLY_ON_ERROR, retryCount = 5, retryDelay = "500ms", handleAllExceptions = true)
)
@Requires(property = "features.items.kafka.register.enabled", value = TRUE)
public class ItemRegisterCommandConsumer {

    private ItemService service;

    @Topic("item-register-command")
    void consume(@MessageBody final ItemRegisterCommandValue val) {
        log.info("ItemRegisterCommandConsumer.consume({})", val);
        Map<String, String> metadata = val.getMetadata()!=null ? val.getMetadata().getAdditionalProperties() : Map.of();
        List<String> images = val.getImages()!=null ? val.getImages() : List.of();
        try {
            var id = service.register(val.getUri(), val.getCategory().getGroup(), val.getCategory().getSubgroup(), metadata);
            log.info("created item with id {}", id);
        } catch (Exception ex) {
            log.error("error during ItemRegisterCommandConsumer.consume({})", val, ex);
            throw PriceRadarException.onCreate(format("error during ItemRegisterCommandConsumer.consume(%s)", val), ex);
        }
    }
}