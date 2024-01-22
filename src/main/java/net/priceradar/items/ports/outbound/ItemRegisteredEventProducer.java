package net.priceradar.items.ports.outbound;

import io.micronaut.configuration.kafka.annotation.KafkaClient;
import io.micronaut.configuration.kafka.annotation.Topic;
import io.micronaut.context.annotation.Requires;
import jakarta.annotation.Nullable;
import lombok.NonNull;
import net.priceradar.*;
import net.priceradar.items.core.domain.Item;

import java.net.URI;
import java.util.Map;
import java.util.UUID;

import static java.time.Instant.now;
import static org.apache.commons.lang3.BooleanUtils.TRUE;

@KafkaClient("item-registered-event-producer-v1")
@Requires(property = "features.items.kafka.registered.enabled", value = TRUE)
public interface ItemRegisteredEventProducer {

    @Topic("item-registered-event")
    ItemRegisteredEventValue produce(@NonNull ItemRegisteredEventValue val);

    default UUID produce(@NonNull Item item) {
        var operation = Operation.builder().withSuccess(true /* success */).build();
        var meta = new Metadata__1();
        if (item.getMetadata()!=null) {
            item.getMetadata().forEach(meta::setAdditionalProperty);
        }
        @SuppressWarnings("unchecked")
        var newItem = net.priceradar.Item.builder()
                .withId(item.getId().toString())
                .withCategoryId(item.getCategory().getId())
                .withDomains(item.getDomains().stream().map(d -> new Domain(d.getId().getDomainId())).toList())
                .withPrices(item.getPrices().stream().map(p -> new Price(p.getId().getCreatedAt(), p.getPriceInEur().toEngineeringString())).toList())
                .build();

        var itemRegistered = ItemRegisteredEventValue.builder()
                .withUri(URI.create(item.getDomains().getFirst().getUri()))
                .withRegisteredAt(now())
                .withMetadata(meta)
                .withOperation(operation)
                .withItem(newItem)
                .build();

        produce(itemRegistered);
        return item.getId();
    }

    default UUID produce(@NonNull URI uri, @Nullable UUID itemId, @NonNull Map<String, String> metadata, @NonNull Throwable t) {
        var meta = new Metadata__1();
        metadata.forEach(meta::setAdditionalProperty);
        var operation = Operation.builder().withSuccess(false /* success */).withErrorMessage(t.getMessage()).build();
        var itemRegistered = ItemRegisteredEventValue.builder()
                .withUri(uri)
                .withOperation(operation)
                .withRegisteredAt(now())
                .withMetadata(meta)
                .build();

        produce(itemRegistered);
        return itemId;
    }
}
