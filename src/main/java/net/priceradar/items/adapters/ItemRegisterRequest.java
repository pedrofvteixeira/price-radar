package net.priceradar.items.adapters;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import io.micronaut.core.annotation.Introspected;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NonNull;
import net.priceradar.ExcludeFromJacocoGeneratedCoverage;

import java.net.URI;
import java.util.Map;

@NonNull
@Introspected
@ExcludeFromJacocoGeneratedCoverage
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record ItemRegisterRequest(

        @Schema(example = "https://www.idealista.pt/imovel/32970006/") URI uri,
        @Schema(example = "Realty") String group,
        @Schema(example = "Residential") String subgroup,
        @Schema(example = "{\"location\": \"Lisbon\"}") Map<String, String> additionalProperties
) {
}
