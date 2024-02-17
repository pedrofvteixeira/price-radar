package net.priceradar.domains.adapters;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.micronaut.context.annotation.Property;
import io.micronaut.http.MutableHttpResponse;
import io.micronaut.http.annotation.*;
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
import net.priceradar.domains.core.domain.Domain;
import net.priceradar.domains.ports.inbound.DomainService;

import static io.micronaut.http.MediaType.APPLICATION_JSON;
import static io.micronaut.http.MediaType.TEXT_PLAIN;
import static lombok.AccessLevel.PROTECTED;
import static net.priceradar.common.Utils.JSON_MAPPER;
import static org.apache.commons.lang3.BooleanUtils.TRUE;

@Singleton
@Getter(PROTECTED)
@Setter(PROTECTED)
@RequiredArgsConstructor
@Controller("/api/v1/domains")
public class DomainV1Controller extends BaseV1Controller {

    private final DomainService service;

    @Property(name = "features.domains.rest.read.enabled", defaultValue = TRUE)
    private boolean readEnabled;

    @Property(name = "features.domains.rest.write.enabled", defaultValue = TRUE)
    private boolean writeEnabled;

    @Property(name = "features.domains.rest.delete.enabled", defaultValue = TRUE)
    private boolean deleteEnabled;

    @Get(value = "/", produces = APPLICATION_JSON)
    @Operation(summary = "Get all domains", operationId = "getAll", tags = {"domains"})
    public MutableHttpResponse<?> getAll() {
        return processReadResultList(() -> getService().findAll());
    }

    @Get(value = "/distinct", produces = APPLICATION_JSON)
    @Operation(summary = "Get all distinct domain names", operationId = "getAllDistinctDomainNames", tags = {"domains"})
    public MutableHttpResponse<?> getAllDistinctDomainNames() {
        return processReadResultList(() -> getService().findDistinctDomainNames());
    }

    @Get(value = "/{id}", produces = APPLICATION_JSON)
    @Operation(summary = "Get domain by ID", operationId = "getById", tags = {"domains"})
    public MutableHttpResponse<?> getById(@Parameter @PathVariable("id") String id) {
        return processReadSingleOptionalResult(() -> getService().findById(id));
    }

    @Post(value = "/", produces = TEXT_PLAIN, consumes = APPLICATION_JSON)
    @Operation(summary = "Create domain", operationId = "create", tags = {"domains"})
    public MutableHttpResponse<?> create(@NonNull @Valid @Body final Domain domain) {
        return processWriteSingleResult(() -> getService().save(domain));
    }

    @Patch(value = "/{id}", produces = TEXT_PLAIN, consumes = APPLICATION_JSON)
    @Operation(summary = "Update domain by ID", operationId = "update", tags = {"domains"})
    public MutableHttpResponse<?> update(@Parameter @PathVariable("id") final String domainId, @Parameter @Body @NonNull final String body) {
        return processWriteSingleResult(() -> getService().update(from(domainId, body)));
    }

    @Delete(value = "/{id}", produces = APPLICATION_JSON, consumes = APPLICATION_JSON)
    @Operation(summary = "Update domain by ID", operationId = "delete", tags = {"domains"})
    public MutableHttpResponse<?> delete(@Parameter @PathVariable("id") final String id) {
        return processDeleteSingleResult(() -> getService().deleteById(id));
    }

    private Domain from(String id, @NonNull final String json) {
        try {
            Domain domain = JSON_MAPPER.readValue(json, Domain.class);
            domain.setId(id);
            return domain;
        } catch (JsonProcessingException ex) {
            throw new PriceRadarException(String.format("error parsing domain '%s': %s", id, json), ex);
        }
    }
}
