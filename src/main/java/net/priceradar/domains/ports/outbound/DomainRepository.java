package net.priceradar.domains.ports.outbound;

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
import net.priceradar.common.CacheableEntity;
import net.priceradar.domains.core.domain.Domain;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Optional;

@ExcludeFromJacocoGeneratedCoverage
@JdbcRepository(dataSource = "pg", dialect = Dialect.POSTGRES)
@CacheConfig(value = "local", keyGenerator = DomainRepository.KeyGenerator.class)
public interface DomainRepository extends CacheableEntity<Domain>, CrudRepository<Domain, String> {

    List<Domain> findAll();

    List<String> findDistinctId();

    @Cacheable
    Optional<Domain> findById(@NonNull String id);

    Domain save(@NonNull Domain domain);

    Domain update(@NonNull Domain domain);

    void deleteById(@NonNull String id);

    default void cacheEvict(@NonNull Domain domain) {
        cacheEvict(domain.getId());
    }

    @CacheInvalidate
    default void cacheEvict(@NonNull String key) {
    }

    @Introspected
    class KeyGenerator implements CacheKeyGenerator {
        @Override
        public Object generateKey(final AnnotationMetadata metadata, final Object... params) {
            return "domains#" + StringUtils.join(params, "#"); // NPE-safe
        }
    }
}
