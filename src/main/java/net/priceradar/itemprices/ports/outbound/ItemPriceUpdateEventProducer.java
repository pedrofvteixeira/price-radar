package net.priceradar.itemprices.ports.outbound;

import io.micronaut.configuration.kafka.annotation.KafkaClient;
import io.micronaut.configuration.kafka.annotation.Topic;
import io.micronaut.context.annotation.Requires;
import lombok.NonNull;
import net.priceradar.ItemPriceUpdateEventValue;
import net.priceradar.itemprices.core.domain.ItemPrice;

import static org.apache.commons.lang3.BooleanUtils.TRUE;

@KafkaClient("item-price-update-event-producer-v1")
@Requires(property = "features.item-prices.kafka.update.enabled", value = TRUE)
public interface ItemPriceUpdateEventProducer {

    @Topic("item-price-update-event")
    void produce(@NonNull ItemPriceUpdateEventValue val);

    default ItemPrice.Id produce(@NonNull ItemPrice itemPrice) {
        var val = ItemPriceUpdateEventValue.builder()
                .withItemId(itemPrice.getId().getItemId())
                .withUpdatedAt(itemPrice.getId().getCreatedAt())
                .withPriceInEur(itemPrice.getPriceInEur().toEngineeringString())
                .build();
        produce(val);
        return itemPrice.getId();
    }
}
