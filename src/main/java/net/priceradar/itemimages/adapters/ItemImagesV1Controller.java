package net.priceradar.itemimages.adapters;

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
import net.priceradar.itemimages.core.domain.ItemImage;
import net.priceradar.itemimages.ports.inbound.ItemImagesService;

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
@Controller("/api/v1/item-images")
public class ItemImagesV1Controller extends BaseV1Controller {

    private final ItemImagesService service;

    @Property(name = "features.item-images.rest.write.enabled", defaultValue = TRUE)
    private boolean writeEnabled;

    @Property(name = "features.item-images.rest.delete.enabled", defaultValue = TRUE)
    private boolean deleteEnabled;

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Get(value = "/", produces = APPLICATION_JSON)
    @Operation(summary = "Get all item images", operationId = "getAll", tags = {"item-images"})
    public MutableHttpResponse<?> getAll() {
        return processReadResultList(() -> getService().findAll());
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Get(value = "/{itemId}", produces = APPLICATION_JSON)
    @Operation(summary = "Get item images by item ID", operationId = "getById", tags = {"item-images"})
    public MutableHttpResponse<?> getByItemId(@Parameter @PathVariable("itemId") UUID itemId) {
        return processReadResultList(() -> getService().findByItemId(itemId));
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Post(value = "/", produces = TEXT_PLAIN, consumes = APPLICATION_JSON)
    @Operation(summary = "Create item image", operationId = "create", tags = {"item-images"})
    public MutableHttpResponse<?> create(@NonNull @Valid @Body final ItemImage itemImage) {
        return processWriteSingleResult(() -> getService().save(itemImage));
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Patch(value = "/{itemId}/{url}", produces = APPLICATION_JSON, consumes = APPLICATION_JSON)
    @Operation(summary = "Update item image by ID", operationId = "update", tags = {"item-images"})
    public MutableHttpResponse<?> update(@Parameter @PathVariable("itemId") final UUID itemId,
                                         @Parameter @PathVariable("url") final String url,
                                         @Parameter @Body @NonNull final String body) {
        return processWriteSingleResult(() -> getService().update(from(itemId, url, body)));
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Patch(value = "/{itemId}/{url}", produces = APPLICATION_JSON, consumes = APPLICATION_JSON)
    @Operation(summary = "Delete item image by ID", operationId = "delete", tags = {"item-images"})
    public MutableHttpResponse<?> delete(@Parameter @PathVariable("itemId") final UUID itemId,
                                         @Parameter @PathVariable("url") final String url) {
        return processDeleteSingleResult(() -> getService().deleteById(new ItemImage.Id(itemId, url)));
    }

    private ItemImage from(UUID itemId, String url, @NonNull final String json) {
        try {
            ItemImage itemImage = JSON_MAPPER.readValue(json, ItemImage.class);
            itemImage.setId(new ItemImage.Id(itemId, url));
            return itemImage;
        } catch (JsonProcessingException ex) {
            throw new PriceRadarException(String.format("error parsing item image '%s' '%s': %s", itemId, url, json), ex);
        }
    }
}
