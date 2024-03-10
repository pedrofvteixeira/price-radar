package net.priceradar.items.ports.outbound;

import io.micronaut.cache.annotation.CacheInvalidate;
import io.micronaut.data.annotation.Join;
import io.micronaut.data.annotation.Query;
import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.CrudRepository;
import jakarta.transaction.Transactional;
import lombok.NonNull;
import net.priceradar.ExcludeFromJacocoGeneratedCoverage;
import net.priceradar.common.CacheableEntity;
import net.priceradar.common.Utils;
import net.priceradar.items.core.domain.Item;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ExcludeFromJacocoGeneratedCoverage
@JdbcRepository(dataSource = "pg", dialect = Dialect.POSTGRES)
public interface ItemRepository extends CacheableEntity<Item>, CrudRepository<Item, UUID> {

    default List<Item> findAll(boolean includePriceHistory) {
        final var allItems = findAll();
        return includePriceHistory
                ? allItems.stream().map(Utils::sortPricesAscending).toList()
                : allItems.stream().map(Utils::removeAllButLatestPrice).toList();
    }

    @Join(value = "category")
    @Join(value = "prices", type = Join.Type.LEFT_FETCH)
    @Join(value = "domains", type = Join.Type.LEFT_FETCH)
    List<Item> findAll();

    @Join(value = "category")
    @Join(value = "prices", type = Join.Type.LEFT_FETCH)
    @Join(value = "domains", type = Join.Type.LEFT_FETCH)
    Optional<Item> findById(@NonNull UUID id);

    default List<Item> findByCategoryId(@NonNull Integer categoryId, boolean includePriceHistory) {
        var allItems = findByCategoryId(categoryId);
        return includePriceHistory
                ? allItems.stream().map(Utils::sortPricesAscending).toList()
                : allItems.stream().map(Utils::removeAllButLatestPrice).toList();
    }

    @Join(value = "category")
    @Join(value = "prices", type = Join.Type.LEFT_FETCH)
    @Join(value = "domains", type = Join.Type.LEFT_FETCH)
    List<Item> findByCategoryId(@NonNull Integer categoryId);

    default List<Item> findByGroup(@NonNull String group, boolean includePriceHistory) {
        final var allItems = findByGroup(group);
        return includePriceHistory
                ? allItems.stream().map(Utils::sortPricesAscending).toList()
                : allItems.stream().map(Utils::removeAllButLatestPrice).toList();
    }

    @Query("""
            select 
                i_.id, 
                i_.name, 
                i_.category_id, 
                i_.metadata, 
                i_.created_at, 
                i_.last_updated_at, 
                i_.active, 
                c_.id                   as c_id, 
                c_.group                as c_group, 
                c_.subgroup             as c_subgroup,
                p_.item_id              as p_item_id,
                p_.created_at           as p_created_at,
                p_.price_in_eur         as p_price_in_eur,
                p_.metadata             as p_metadata,
                d_.item_id              as d_item_id,
                d_.domain_id            as d_domain_id,
                d_.uri                  as d_uri,
                d_.created_at           as d_created_at,
                d_.metadata             as d_metadata
            from items i_
            inner join categories c_ on i_.category_id = c_.id
            left join item_prices p_ on i_.id = p_.item_id
            left join item_domains d_ on i_.id = d_.item_id
            where c_.group = :group
            """)
    @Join(value = "category", alias = "c_")
    @Join(value = "prices", alias = "p_")
    @Join(value = "domains", alias = "d_")
    List<Item> findByGroup(@NonNull String group);

    default List<Item> findByGroupAndSubgroup(@NonNull String group, @NonNull String subgroup, boolean includePriceHistory) {
        final var allItems = findByGroupAndSubgroup(group, subgroup);
        return includePriceHistory
                ? allItems.stream().map(Utils::sortPricesAscending).toList()
                : allItems.stream().map(Utils::removeAllButLatestPrice).toList();
    }

    @Query("""
            select 
                i_.id, 
                i_.name, 
                i_.category_id, 
                i_.metadata, 
                i_.created_at, 
                i_.last_updated_at, 
                i_.active, 
                c_.id                   as c_id, 
                c_.group                as c_group, 
                c_.subgroup             as c_subgroup,
                p_.item_id              as p_item_id,
                p_.created_at           as p_created_at,
                p_.price_in_eur         as p_price_in_eur,
                p_.metadata             as p_metadata,
                d_.item_id              as d_item_id,
                d_.domain_id            as d_domain_id,
                d_.uri                  as d_uri,
                d_.created_at           as d_created_at,
                d_.metadata             as d_metadata
            from items i_
            inner join categories c_ on i_.category_id = c_.id
            left join item_prices p_ on i_.id = p_.item_id
            left join item_domains d_ on i_.id = d_.item_id
            where c_.group = :group and c_.subgroup = :subgroup
            """)
    @Join(value = "category", alias = "c_")
    @Join(value = "prices", alias = "p_")
    @Join(value = "domains", alias = "d_")
    List<Item> findByGroupAndSubgroup(@NonNull String group, @NonNull String subgroup);

    @Transactional
    Item save(@NonNull Item item);

    @Transactional
    Item update(@NonNull Item item);

    @Transactional
    void deleteById(@NonNull UUID id);

    @CacheInvalidate
    default void cacheEvict(@NonNull String key) {
    }

    default void cacheEvict(@NonNull Item item) {
        cacheEvict(item.getId().toString());
        cacheEvict(item.getCategory().getId().toString());
    }
}
