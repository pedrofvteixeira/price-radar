package net.priceradar.items.core.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.data.annotation.*;
import io.micronaut.data.model.DataType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import net.priceradar.ExcludeFromJacocoGeneratedCoverage;
import net.priceradar.categories.core.domain.Category;
import net.priceradar.itemdomains.core.domain.ItemDomain;
import net.priceradar.itemimages.core.domain.ItemImage;
import net.priceradar.itemprices.core.domain.ItemPrice;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static io.micronaut.data.annotation.Relation.Cascade.ALL;
import static io.micronaut.data.annotation.Relation.Kind.MANY_TO_ONE;
import static io.micronaut.data.annotation.Relation.Kind.ONE_TO_MANY;

@Data
@ToString
@Introspected
@AllArgsConstructor
@MappedEntity(value = "items")
@ExcludeFromJacocoGeneratedCoverage
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class Item {

    @Id
    @Schema(example = "31ac25b7-0a37-4b77-b8b6-6dbfe5dd484a")
    UUID id;

    @Size(min = 1, max = 500)
    @Schema(example = "macbook pro 13 2023")
    String name;

    @MappedProperty("category_id")
    @Relation(value = MANY_TO_ONE)
    Category category;

    @Relation(value = ONE_TO_MANY, mappedBy = "id.itemId", cascade = ALL)
    @Nullable
    List<ItemPrice> prices;

    @Relation(value = ONE_TO_MANY, mappedBy = "id.itemId", cascade = ALL)
    @Nullable
    List<ItemImage> images;

    @Relation(value = ONE_TO_MANY, mappedBy = "id.itemId", cascade = ALL)
    @Nullable
    List<ItemDomain> domains;

    @TypeDef(type = DataType.JSON)
    @Schema(example = "{\"wayback\": \"https://web.archive.org/web/20131001152630/http://www.cnn.com/\"}")
    @Nullable
    Map<String, String> metadata;

    @Schema(example = "2024-01-21T16:32:28Z", description = "https://datatracker.ietf.org/doc/html/rfc3339#section-5.6")
    Instant createdAt;

    @Schema(example = "2024-01-21T16:32:28Z", description = "https://datatracker.ietf.org/doc/html/rfc3339#section-5.6")
    Instant lastUpdatedAt;

    Boolean active;
}
