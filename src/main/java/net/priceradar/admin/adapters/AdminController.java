package net.priceradar.admin.adapters;

import io.micronaut.context.annotation.Property;
import io.micronaut.http.MutableHttpResponse;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.PathVariable;
import io.micronaut.scheduling.TaskExecutors;
import io.micronaut.scheduling.annotation.ExecuteOn;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.inject.Singleton;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import net.priceradar.categories.ports.inbound.CategoryService;
import net.priceradar.domains.ports.inbound.DomainService;
import net.priceradar.itemdomains.core.domain.ItemDomain;
import net.priceradar.itemdomains.ports.inbound.ItemDomainsService;
import net.priceradar.itemprices.core.domain.ItemPrice;
import net.priceradar.itemprices.ports.inbound.ItemPricesService;
import net.priceradar.items.ports.inbound.ItemService;

import java.time.Instant;
import java.util.UUID;

import static io.micronaut.http.HttpResponse.*;
import static io.micronaut.http.MediaType.APPLICATION_JSON;
import static lombok.AccessLevel.PROTECTED;
import static org.apache.commons.lang3.BooleanUtils.TRUE;

@Singleton
@Getter(PROTECTED)
@Setter(PROTECTED)
@RequiredArgsConstructor
@Controller("/api/admin")
public class AdminController {

    private final ItemService itemService;
    private final DomainService domainService;
    private final CategoryService categoryService;
    private final ItemPricesService itemPricesService;
    private final ItemDomainsService itemDomainsService;

    @Property(name = "features.admin.evict-caches.enabled", defaultValue = TRUE)
    private boolean evictCachesEnabled;

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Get(value = "/categories/evict/{id}", produces = APPLICATION_JSON)
    @Operation(summary = "Evict cached category by ID", operationId = "evictCachedCategoryById", tags = {"admin"})
    public MutableHttpResponse<?> evictCachedCategoryById(@Parameter @PathVariable("id") int id) {

        if (!isEvictCachesEnabled()) {
            return notAllowed();
        }

        try {
            var category = getCategoryService().findById(id);
            category.ifPresent(categoryService::cacheEvict);
            return category.isPresent() ? ok(true) : notFound();
        } catch (Exception ex) {
            return serverError(ex.getMessage());
        }
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Get(value = "/domains/evict/{id}", produces = APPLICATION_JSON)
    @Operation(summary = "Evict cached domain by ID", operationId = "evictCachedDomainById", tags = {"admin"})
    public MutableHttpResponse<?> evictCachedDomainById(@Parameter @PathVariable("id") String id) {

        if (!isEvictCachesEnabled()) {
            return notAllowed();
        }

        try {
            var domain = getDomainService().findById(id);
            domain.ifPresent(domainService::cacheEvict);
            return domain.isPresent() ? ok(true) : notFound();
        } catch (Exception ex) {
            return serverError(ex.getMessage());
        }
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Get(value = "/item-prices/evict/{itemId}/{createdAt}", produces = APPLICATION_JSON)
    @Operation(summary = "Evict cached item price by ID", operationId = "evictCachedItemPriceById", tags = {"admin"})
    public MutableHttpResponse<?> evictCachedItemPriceById(@Parameter @PathVariable("itemId") UUID itemId,
                                                           @Parameter @PathVariable("createdAt") Instant createdAt) {

        if (!isEvictCachesEnabled()) {
            return notAllowed();
        }

        try {
            var itemPrice = getItemPricesService().findById(new ItemPrice.Id(itemId, createdAt));
            itemPrice.ifPresent(itemPricesService::cacheEvict);
            return itemPrice.isPresent() ? ok(true) : notFound();
        } catch (Exception ex) {
            return serverError(ex.getMessage());
        }
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Get(value = "/item-domains/evict/{itemId}/{domainId}", produces = APPLICATION_JSON)
    @Operation(summary = "Evict cached item domain by ID", operationId = "evictCachedItemDomainById", tags = {"admin"})
    public MutableHttpResponse<?> evictCachedItemDomainById(@Parameter @PathVariable("itemId") UUID itemId,
                                                            @Parameter @PathVariable("domainId") String domainId) {

        if (!isEvictCachesEnabled()) {
            return notAllowed();
        }

        try {
            var itemDomain = getItemDomainsService().findById(new ItemDomain.Id(itemId, domainId));
            itemDomain.ifPresent(itemDomainsService::cacheEvict);
            return itemDomain.isPresent() ? ok(true) : notFound();
        } catch (Exception ex) {
            return serverError(ex.getMessage());
        }
    }

    @ExecuteOn(TaskExecutors.VIRTUAL)
    @Get(value = "/items/evict/{itemId}", produces = APPLICATION_JSON)
    @Operation(summary = "Evict cached item by ID", operationId = "evictCachedItemById", tags = {"admin"})
    public MutableHttpResponse<?> evictCachedItemById(@Parameter @PathVariable("itemId") UUID itemId) {

        if (!isEvictCachesEnabled()) {
            return notAllowed();
        }

        try {
            var item = getItemService().findById(itemId);
            item.ifPresent(itemService::cacheEvict);
            return item.isPresent() ? ok(true) : notFound();
        } catch (Exception ex) {
            return serverError(ex.getMessage());
        }
    }
}
