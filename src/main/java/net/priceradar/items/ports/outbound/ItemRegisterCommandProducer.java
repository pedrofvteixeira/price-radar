package net.priceradar.items.ports.outbound;

import io.micronaut.configuration.kafka.annotation.KafkaClient;
import io.micronaut.configuration.kafka.annotation.Topic;
import io.micronaut.context.annotation.Requires;
import lombok.NonNull;
import net.priceradar.Category;
import net.priceradar.ItemRegisterCommandValue;
import net.priceradar.Metadata;

import javax.annotation.Nullable;
import java.net.URI;
import java.util.Map;

import static org.apache.commons.lang3.BooleanUtils.TRUE;

@KafkaClient("item-register-command-producer-v1")
@Requires(property = "features.items.kafka.register.enabled", value = TRUE)
public interface ItemRegisterCommandProducer {

  @Topic("item-register-command")
  ItemRegisterCommandValue produce(@NonNull ItemRegisterCommandValue val);

  default ItemRegisterCommandValue produce(@NonNull URI uri, @NonNull String group, @NonNull String subgroup, @Nullable Map<String, String> metadata) {
    var meta = new Metadata();
    if (metadata != null) {
      metadata.forEach(meta::setAdditionalProperty);
    }
    var item = ItemRegisterCommandValue.builder()
            .withUri(uri)
            .withCategory(Category.builder().withGroup(group).withSubgroup(subgroup).build())
            .withMetadata(meta)
            .build();
    return produce(item);
  }
}
