package net.priceradar.itemprices.core.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.annotation.*;
import io.micronaut.data.model.DataType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;
import net.priceradar.ExcludeFromJacocoGeneratedCoverage;

import javax.validation.constraints.PositiveOrZero;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@NonNull
@Introspected
@AllArgsConstructor
@MappedEntity(value = "item_prices")
@ExcludeFromJacocoGeneratedCoverage
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class ItemPrice {

    @EmbeddedId
    Id id;

    @Schema(example = "187500.00", description = "price in EUR")
    @PositiveOrZero
    BigDecimal priceInEur;

    @Nullable
    @TypeDef(type = DataType.JSON)
    @Schema(example = "{\"wayback\": \"https://web.archive.org/web/20131001152630/http://www.cnn.com/\"}")
    Map<String, String> metadata;

    @Data
    @Embeddable
    @AllArgsConstructor
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static class Id implements Serializable {

        @MappedProperty("item_id")
        UUID itemId;

        @Schema(example = "2024-01-21T16:32:28.372Z", description = "https://datatracker.ietf.org/doc/html/rfc3339#section-5.6")
        @MappedProperty("created_at")
        Instant createdAt;
    }
}
