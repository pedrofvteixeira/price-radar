package net.priceradar.domains.core.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.annotation.Id;
import io.micronaut.data.annotation.MappedEntity;
import io.micronaut.data.annotation.TypeDef;
import io.micronaut.data.model.DataType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NonNull;
import net.priceradar.ExcludeFromJacocoGeneratedCoverage;

import java.util.Map;

@Data
@Introspected
@MappedEntity(value = "domains")
@ExcludeFromJacocoGeneratedCoverage
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class Domain {

    @Id
    @NonNull
    @Size(min = 1, max = 100)
    String id;

    @NonNull
    @Size(min = 1, max = 500)
    @Schema(example = "\"//span[@class='info-data-price']/span\"", description = "xpath to the price element")
    String priceXpath;

    @Nullable
    @Size(min = 1, max = 500)
    @Schema(example = "\"//span[@class='info-data-price']/span\"", description = "xpath to the decimals part of the price element")
    String decimalsPriceXpath;

    @Schema(example = "\"//span[@class='info-data-price-decimals']/span\"", description = "xpath to the decimals part of the price element")
    boolean decimalsAreSeparate;

    @NonNull
    @Schema(example = ".", description = "Symbol used for number grouping. Example: 10000 might be grouped as 10.000 in the domain.")
    Character priceGroupSymbol;

    @NonNull
    @Schema(example = ",", description = "Symbol used for decimal separation. Example: 9,99 might be used in the domain.")
    Character priceDecimalSymbol;

    @Nullable
    @Size(min = 1, max = 500)
    @Schema(example = "\"//span[@class='main-info__title-main']\"", description = "xpath to the name element")
    String nameXpath;

    @Nullable
    @Size(min = 1, max = 5000)
    @Schema(example = "\"//*[@id='main']/div/main/div[1]/div/picture/img\"", description = "xpath to the thumbnail element")
    String thumbnailXpath;

    @Nullable
    @Size(max = 1000)
    @TypeDef(type = DataType.JSON)
    @Schema(example = "{ \"location\" : \"//span[@class='main-info__title-minor']\"}", description = "additional xpaths")
    Map<String, String> additionalXpaths;
}
