package net.priceradar.items.adapters;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.micronaut.context.annotation.Property;
import io.micronaut.http.MutableHttpResponse;
import io.micronaut.http.annotation.*;
import io.micronaut.scheduling.TaskExecutors;
import io.micronaut.scheduling.annotation.ExecuteOn;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.annotation.Nullable;
import jakarta.inject.Singleton;
import jakarta.validation.Valid;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import net.priceradar.PriceRadarException;
import net.priceradar.common.BaseV1Controller;
import net.priceradar.items.core.domain.Item;
import net.priceradar.items.ports.inbound.ItemService;

import java.util.UUID;

import static io.micronaut.http.HttpResponse.*;
import static io.micronaut.http.MediaType.APPLICATION_JSON;
import static io.micronaut.http.MediaType.TEXT_PLAIN;
import static lombok.AccessLevel.PROTECTED;
import static net.priceradar.common.Utils.JSON_MAPPER;
import static org.apache.commons.lang3.BooleanUtils.TRUE;
import static org.apache.commons.lang3.ObjectUtils.isNotEmpty;

@Slf4j
@Singleton
@Getter(PROTECTED)
@Setter(PROTECTED)
@RequiredArgsConstructor
@Controller("/api/v1/items")
public class ItemsV1Controller extends BaseV1Controller {

    private final ItemService service;
    // private final ItemRegisterCommandProducer producer; TODO reinstate kafka

    @Property(name = "features.items.rest.write.enabled", defaultValue = TRUE)
    boolean writeEnabled;
    @Property(name = "features.items.rest.delete.enabled", defaultValue = TRUE)
    boolean deleteEnabled;

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Get(value = "/", produces = APPLICATION_JSON)
    @Operation(summary = "Get all items", operationId = "getAll", tags = {"items"})
    public MutableHttpResponse<?> getAll(@Nullable @Parameter @QueryValue("group") String group,
                                         @Nullable @Parameter @QueryValue("subgroup") String subgroup,
                                         @Nullable @Parameter @PositiveOrZero @QueryValue("categoryId") Integer categoryId,
                                         @Nullable @Parameter @QueryValue(defaultValue = "false") Boolean priceHistory) {
        final var includePriceHistory = Boolean.TRUE.equals(priceHistory);
        if (categoryId!=null) {
            return processReadResultList(() -> getService().findByCategoryId(categoryId, includePriceHistory));
        } else if (isNotEmpty(group) && isNotEmpty(subgroup)) {
            return processReadResultList(() -> getService().findByGroupAndSubgroup(group, subgroup, includePriceHistory));
        } else if (isNotEmpty(group)) {
            return processReadResultList(() -> getService().findByGroup(group, includePriceHistory));
        } else {
            return processReadResultList(() -> getService().findAll(includePriceHistory));
        }
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Get(value = "/{id}", produces = APPLICATION_JSON)
    @Operation(summary = "Get item by ID", operationId = "getById", tags = {"items"})
    public MutableHttpResponse<?> getById(@Parameter @PathVariable("id") UUID id) {
        return processReadSingleOptionalResult(() -> getService().findById(id));
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Post(value = "/register", produces = TEXT_PLAIN, consumes = APPLICATION_JSON)
    @Operation(summary = "Register item", operationId = "register", tags = {"items"})
    public MutableHttpResponse<Object> register(@NonNull @Valid @Body final ItemRegisterRequest item) {
        try {
            // var result = getProducer().produce(item.uri(), item.group(), item.subgroup(), item.additionalProperties()); // TODO reinstate kakfa
            var result = getService().register(item.uri(), item.group(), item.subgroup(), item.additionalProperties()); // TODO remove in favor of kafka
            return result!=null ? accepted(item.uri()) : notModified();
        } catch (Exception ex) {
            return serverError(ex.getMessage());
        }
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Post(value = "/", produces = TEXT_PLAIN, consumes = APPLICATION_JSON)
    @Operation(summary = "Create item", operationId = "create", tags = {"items"})
    public MutableHttpResponse<?> create(@NonNull @Valid @Body final Item item) {
        return processWriteSingleResult(() -> getService().save(item));
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Patch(value = "/{id}", produces = TEXT_PLAIN, consumes = APPLICATION_JSON)
    @Operation(summary = "Update item by ID", operationId = "update", tags = {"items"})
    public MutableHttpResponse<?> update(@Parameter @PathVariable("id") final UUID itemId, @Parameter @Body @NonNull final String body) {
        return processWriteSingleResult(() -> getService().update(from(itemId, body)));
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Delete(value = "/{id}", produces = APPLICATION_JSON, consumes = APPLICATION_JSON)
    @Operation(summary = "Update item by ID", operationId = "delete", tags = {"items"})
    public MutableHttpResponse<?> delete(@Parameter @PathVariable("id") final UUID itemId) {
        return processDeleteSingleResult(() -> getService().deleteById(itemId));
    }

    private Item from(UUID id, @NonNull final String json) {
        try {
            Item item = JSON_MAPPER.readValue(json, Item.class);
            item.setId(id);
            return item;
        } catch (JsonProcessingException ex) {
            throw new PriceRadarException(String.format("error parsing item '%s': %s", id, json), ex);
        }
    }
}
