package net.priceradar.categories.ports.outbound;

import io.micronaut.cache.annotation.CacheConfig;
import io.micronaut.cache.annotation.CacheInvalidate;
import io.micronaut.cache.annotation.Cacheable;
import io.micronaut.cache.interceptor.CacheKeyGenerator;
import io.micronaut.core.annotation.AnnotationMetadata;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.CrudRepository;
import lombok.NonNull;
import net.priceradar.ExcludeFromJacocoGeneratedCoverage;
import net.priceradar.categories.core.domain.Category;
import net.priceradar.common.CacheableEntity;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Optional;

@ExcludeFromJacocoGeneratedCoverage
@JdbcRepository(value = "pg-connection", dialect = Dialect.POSTGRES)
@CacheConfig(value = "local", keyGenerator = CategoryRepository.KeyGenerator.class)
public interface CategoryRepository extends CacheableEntity<Category>, CrudRepository<Category, Integer> {

    List<Category> findAll();

    List<String> findDistinctGroup();

    @Cacheable
    Optional<Category> findById(@NonNull Integer id);

    @Cacheable
    List<Category> findByGroup(@NonNull String group);

    @Cacheable
    Optional<Category> findByGroupAndSubgroup(@NonNull String group, @NonNull String subgroup);

    Category save(@NonNull Category category);

    Category update(@NonNull Category category);

    void deleteById(@NonNull Integer id);

    default void cacheEvict(@NonNull Category category) {
        cacheEvict(category.getGroup() + "#" + category.getSubgroup());
        cacheEvict(String.valueOf(category.getId()));
        cacheEvict(category.getSubgroup());
        cacheEvict(category.getGroup());
    }

    @CacheInvalidate
    default void cacheEvict(@NonNull String key) {
    }

    @Introspected
    class KeyGenerator implements CacheKeyGenerator {
        @Override
        public Object generateKey(final AnnotationMetadata metadata, final Object... params) {
            return "categories#" + StringUtils.join(params, "#"); // NPE-safe
        }
    }
}
