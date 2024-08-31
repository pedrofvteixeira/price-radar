package net.priceradar.categories.adapters;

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
import net.priceradar.categories.core.domain.Category;
import net.priceradar.categories.ports.inbound.CategoryService;
import net.priceradar.common.BaseV1Controller;

import static io.micronaut.http.MediaType.APPLICATION_JSON;
import static io.micronaut.http.MediaType.TEXT_PLAIN;
import static lombok.AccessLevel.PROTECTED;
import static net.priceradar.common.Utils.JSON_MAPPER;
import static org.apache.commons.lang3.BooleanUtils.TRUE;

@Singleton
@Getter(PROTECTED)
@Setter(PROTECTED)
@RequiredArgsConstructor
@Controller("/api/v1/categories")
public class CategoryV1Controller extends BaseV1Controller {

    private final CategoryService service;

    @Property(name = "features.categories.rest.write.enabled", defaultValue = TRUE)
    private boolean writeEnabled;

    @Property(name = "features.categories.rest.delete.enabled", defaultValue = TRUE)
    private boolean deleteEnabled;

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Get(value = "/", produces = APPLICATION_JSON)
    @Operation(summary = "Get all categories", operationId = "getAll", tags = {"categories"})
    public MutableHttpResponse<?> getAll() {
        return processReadResultList(() -> getService().findAll());
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Get(value = "/{id}", produces = APPLICATION_JSON)
    @Operation(summary = "Get category by ID", operationId = "getById", tags = {"categories"})
    public MutableHttpResponse<?> getById(@Parameter @PathVariable("id") int id) {
        return processReadSingleOptionalResult(() -> getService().findById(id));
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Get(value = "/groups/distinct", produces = APPLICATION_JSON)
    @Operation(summary = "Get category group names", operationId = "getAllGroupNames", tags = {"categories"})
    public MutableHttpResponse<?> getAllGroupNames() {
        return processReadResultList(() -> getService().findDistinctGroupNames());
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Get(value = "/groups/{group}", produces = APPLICATION_JSON)
    @Operation(summary = "Get categories by group", operationId = "getByGroup", tags = {"categories"})
    public MutableHttpResponse<?> getByGroup(@NonNull @Parameter @PathVariable("group") String group) {
        return processReadResultList(() -> getService().findByGroup(group));
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Get(value = "/groups/{group}/{subgroup}", produces = APPLICATION_JSON)
    @Operation(summary = "Get categories by group and subgroup", operationId = "getByGroupAndSubgroup", tags = {"categories"})
    public MutableHttpResponse<?> getByGroupAndSubgroup(@NonNull @Parameter @PathVariable("group") String group,
                                                        @NonNull @Parameter @PathVariable("subgroup") String subgroup) {
        return processReadSingleOptionalResult(() -> getService().findByGroupAndSubgroup(group, subgroup));
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Post(value = "/", produces = TEXT_PLAIN, consumes = APPLICATION_JSON)
    @Operation(summary = "Create category", operationId = "create", tags = {"categories"})
    public MutableHttpResponse<?> create(@NonNull @Valid @Body final Category category) {
        return processWriteSingleResult(() -> getService().save(category));
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Patch(value = "/{id}", produces = TEXT_PLAIN, consumes = APPLICATION_JSON)
    @Operation(summary = "Update category by ID", operationId = "update", tags = {"categories"})
    public MutableHttpResponse<?> update(@Parameter @PathVariable("id") final int categoryId, @Parameter @Body @NonNull final String body) {
        return processWriteSingleResult(() -> getService().update(from(categoryId, body)));
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Delete(value = "/{id}", produces = APPLICATION_JSON, consumes = APPLICATION_JSON)
    @Operation(summary = "Delete category by ID", operationId = "delete", tags = {"categories"})
    public MutableHttpResponse<?> delete(@Parameter @PathVariable("id") final int id) {
        return processDeleteSingleResult(() -> getService().deleteById(id));
    }

    private Category from(int id, @NonNull final String json) {
        try {
            Category category = JSON_MAPPER.readValue(json, Category.class);
            category.setId(id);
            return category;
        } catch (JsonProcessingException ex) {
            throw new PriceRadarException(String.format("error parsing web domain '%s': %s", id, json), ex);
        }
    }
}
