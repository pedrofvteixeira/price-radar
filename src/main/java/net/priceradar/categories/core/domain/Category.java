package net.priceradar.categories.core.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.annotation.Id;
import io.micronaut.data.annotation.MappedEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NonNull;
import net.priceradar.ExcludeFromJacocoGeneratedCoverage;

@Data
@Introspected
@MappedEntity(value = "categories")
@ExcludeFromJacocoGeneratedCoverage
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class Category {

    @Id
    @Nullable
    @Positive
    @Schema(example = "1", description = "category id")
    Integer id;

    @NonNull
    @Size(min = 1, max = 100)
    @Schema(example = "Realty", description = "category group")
    String group;

    @Nullable
    @Size(min = 1, max = 100)
    @Schema(example = "Residential", description = "category sub-group")
    String subgroup;
}
