package net.priceradar.itemprices.adapters;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.micronaut.context.annotation.Property;
import io.micronaut.http.MutableHttpResponse;
import io.micronaut.http.annotation.*;
import io.micronaut.scheduling.TaskExecutors;
import io.micronaut.scheduling.annotation.ExecuteOn;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.inject.Singleton;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import net.priceradar.PriceRadarException;
import net.priceradar.common.BaseV1Controller;
import net.priceradar.itemprices.core.domain.ItemPrice;
import net.priceradar.itemprices.ports.inbound.ItemPricesService;

import java.time.Instant;
import java.util.UUID;

import static io.micronaut.http.MediaType.APPLICATION_JSON;
import static lombok.AccessLevel.PROTECTED;
import static net.priceradar.common.Utils.JSON_MAPPER;
import static org.apache.commons.lang3.BooleanUtils.TRUE;

@Singleton
@Getter(PROTECTED)
@Setter(PROTECTED)
@RequiredArgsConstructor
@Controller("/api/v1/item-prices")
public class ItemPricesV1Controller extends BaseV1Controller {

    private final ItemPricesService service;

    @Property(name = "features.item-prices.rest.write.enabled", defaultValue = TRUE)
    private boolean writeEnabled;

    @Property(name = "features.item-prices.rest.delete.enabled", defaultValue = TRUE)
    private boolean deleteEnabled;

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Get(value = "/", produces = APPLICATION_JSON)
    @Operation(summary = "Get all item prices", operationId = "getAll", tags = {"item-prices"})
    public MutableHttpResponse<?> getAll() {
        return processReadResultList(() -> getService().findAll());
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Get(value = "/{itemId}", produces = APPLICATION_JSON)
    @Operation(summary = "Get item price by item ID", operationId = "getById", tags = {"item-prices"})
    public MutableHttpResponse<?> getByItemId(@Parameter @PathVariable("itemId") UUID itemId) {
        return processReadResultList(() -> getService().findByItemId(itemId));
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Post(value = "/", produces = APPLICATION_JSON, consumes = APPLICATION_JSON)
    @Operation(summary = "Create item price", operationId = "create", tags = {"item-prices"})
    public MutableHttpResponse<?> create(@NonNull @Valid @Body final ItemPrice itemPrice) {
        return processWriteSingleResult(() -> getService().save(itemPrice));
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Patch(value = "/{itemId}/{createdAt}", produces = APPLICATION_JSON, consumes = APPLICATION_JSON)
    @Operation(summary = "Update item price by ID", operationId = "update", tags = {"item-prices"})
    public MutableHttpResponse<?> update(@Parameter @PathVariable("itemId") final UUID itemId,
                                         @Parameter @PathVariable("createdAt") final Instant createdAt,
                                         @Parameter @Body @NonNull final String body) {
        return processWriteSingleResult(() -> getService().update(from(itemId, createdAt, body)));
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Patch(value = "/{itemId}/{createdAt}", produces = APPLICATION_JSON, consumes = APPLICATION_JSON)
    @Operation(summary = "Update item by ID", operationId = "delete", tags = {"item-prices"})
    public MutableHttpResponse<?> delete(@Parameter @PathVariable("itemId") final UUID itemId,
                                         @Parameter @PathVariable("createdAt") final Instant createdAt) {
        return processDeleteSingleResult(() -> getService().deleteById(new ItemPrice.Id(itemId, createdAt)));
    }

    private ItemPrice from(UUID itemId, Instant createdAt, @NonNull final String json) {
        try {
            ItemPrice itemPrice = JSON_MAPPER.readValue(json, ItemPrice.class);
            itemPrice.setId(new ItemPrice.Id(itemId, createdAt));
            return itemPrice;
        } catch (JsonProcessingException ex) {
            throw new PriceRadarException(String.format("error parsing item price '%s' '%s': %s", itemId, createdAt, json), ex);
        }
    }
}
