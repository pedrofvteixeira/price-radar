package net.priceradar.itemdomains.core.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.annotation.*;
import io.micronaut.data.model.DataType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;
import net.priceradar.ExcludeFromJacocoGeneratedCoverage;

import java.io.Serializable;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@NonNull
@Introspected
@AllArgsConstructor
@MappedEntity(value = "item_domains")
@ExcludeFromJacocoGeneratedCoverage
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class ItemDomain {

    @EmbeddedId
    Id id;

    @NonNull @Size(min = 1, max = 5000)
    @Schema(example = "https://www.idealista.pt/imovel/32970006/", description = "direct uri to the item")
    String uri;

    @Nullable @Size(min = 1, max = 5000)
    @Schema(example = "https://img4.idealista.pt/blur/244499689.jpg", description = "direct uri to the thumbnail")
    String thumbnailUri;

    @NonNull
    Instant createdAt;

    @Nullable
    @TypeDef(type = DataType.JSON)
    @Schema(example = "{\"wayback\": \"https://web.archive.org/web/20131001152630/http://www.cnn.com/\"}")
    Map<String, String> metadata;

    @Data
    @Embeddable
    @AllArgsConstructor
    public static class Id implements Serializable {
        @MappedProperty("item_id")
        UUID itemId;
        @MappedProperty("domain_id")
        @Size(min = 1, max = 100) String domainId;
    }
}
