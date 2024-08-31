package net.priceradar.itemdomains.adapters;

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
import net.priceradar.itemdomains.core.ItemDomainsServiceImpl;
import net.priceradar.itemdomains.core.domain.ItemDomain;

import java.util.UUID;

import static io.micronaut.http.MediaType.APPLICATION_JSON;
import static io.micronaut.http.MediaType.TEXT_PLAIN;
import static lombok.AccessLevel.PROTECTED;
import static net.priceradar.common.Utils.JSON_MAPPER;
import static org.apache.commons.lang3.BooleanUtils.TRUE;

@Singleton
@Getter(PROTECTED)
@Setter(PROTECTED)
@RequiredArgsConstructor
@Controller("/api/v1/item-domains")
public class ItemDomainsV1Controller extends BaseV1Controller {

    private final ItemDomainsServiceImpl service;

    @Property(name = "features.item-domains.rest.write.enabled", defaultValue = TRUE)
    private boolean writeEnabled;

    @Property(name = "features.item-domains.rest.delete.enabled", defaultValue = TRUE)
    private boolean deleteEnabled;

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Get(value = "/", produces = APPLICATION_JSON)
    @Operation(summary = "Get all item domains", operationId = "getAll", tags = {"item-domains"})
    public MutableHttpResponse<?> getAll() {
        return processReadResultList(() -> getService().findAll());
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Get(value = "/{itemId}", produces = APPLICATION_JSON)
    @Operation(summary = "Get item domain by item ID", operationId = "getById", tags = {"item-domains"})
    public MutableHttpResponse<?> getByItemId(@Parameter @PathVariable("itemId") UUID itemId) {
        return processReadResultList(() -> getService().findByItemId(itemId));
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Post(value = "/", produces = TEXT_PLAIN, consumes = APPLICATION_JSON)
    @Operation(summary = "Create item domain", operationId = "create", tags = {"item-domains"})
    public MutableHttpResponse<?> create(@NonNull @Valid @Body final ItemDomain itemPrice) {
        return processWriteSingleResult(() -> getService().save(itemPrice));
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Patch(value = "/{itemId}/{domainId}", produces = APPLICATION_JSON, consumes = APPLICATION_JSON)
    @Operation(summary = "Update item domain by ID", operationId = "update", tags = {"item-domains"})
    public MutableHttpResponse<?> update(@Parameter @PathVariable("itemId") final UUID itemId,
                                         @Parameter @PathVariable("domainId") final String domainId,
                                         @Parameter @Body @NonNull final String body) {
        return processWriteSingleResult(() -> getService().update(from(itemId, domainId, body)));
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Patch(value = "/{itemId}/{domainId}", produces = APPLICATION_JSON, consumes = APPLICATION_JSON)
    @Operation(summary = "Delete item domain by ID", operationId = "delete", tags = {"item-domains"})
    public MutableHttpResponse<?> delete(@Parameter @PathVariable("itemId") final UUID itemId,
                                         @Parameter @PathVariable("domainId") final String domainId) {
        return processDeleteSingleResult(() -> getService().deleteById(new ItemDomain.Id(itemId, domainId)));
    }

    private ItemDomain from(UUID itemId, String domainId, @NonNull final String json) {
        try {
            ItemDomain itemDomain = JSON_MAPPER.readValue(json, ItemDomain.class);
            itemDomain.setId(new ItemDomain.Id(itemId, domainId));
            return itemDomain;
        } catch (JsonProcessingException ex) {
            throw new PriceRadarException(String.format("error parsing item domain '%s' '%s': %s", itemId, domainId, json), ex);
        }
    }
}
