package net.priceradar.itemimages.core.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.data.annotation.Embeddable;
import io.micronaut.data.annotation.EmbeddedId;
import io.micronaut.data.annotation.MappedEntity;
import io.micronaut.data.annotation.MappedProperty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;
import net.priceradar.ExcludeFromJacocoGeneratedCoverage;

import java.io.Serializable;
import java.util.UUID;

@Data
@NonNull
@Introspected
@AllArgsConstructor
@MappedEntity(value = "item_images")
@ExcludeFromJacocoGeneratedCoverage
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class ItemImage {

    @EmbeddedId
    Id id;

    @Data
    @Embeddable
    @AllArgsConstructor
    public static class Id implements Serializable {
        @MappedProperty("item_id")
        UUID itemId;
        @MappedProperty("url")
        @Size(min = 1, max = 5000) String url;
    }
}
