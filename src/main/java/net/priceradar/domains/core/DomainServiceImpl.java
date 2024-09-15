package net.priceradar.domains.core;

import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.priceradar.domains.core.domain.Domain;
import net.priceradar.domains.ports.inbound.DomainService;
import net.priceradar.domains.ports.outbound.DomainRepository;

import java.util.List;
import java.util.Optional;

import static java.lang.String.format;
import static net.priceradar.PriceRadarException.*;

@Slf4j
@Singleton
@RequiredArgsConstructor
public class DomainServiceImpl implements DomainService {

    private final DomainRepository repository;

    @Override
    public List<Domain> findAll() {
        return repository.findAll();
    }

    @Override
    public List<String> findDistinctDomainNames() {
        return repository.findDistinctId();
    }

    @Override
    public Optional<Domain> findById(@NonNull String id) {
        return repository.findById(id);
    }

    @Override
    @Transactional
    public String save(@NonNull @Valid Domain domain) {
        try {
            var d = repository.save(domain);
            log.info("created domain id {}", d);
            cacheEvict(d);
            return d.getId();
        } catch (Exception ex) {
            log.error("error creating domain {}", domain, ex);
            throw onCreate(format("%s", domain), ex);
        }
    }

    @Override
    @Transactional
    public String update(@NonNull @Valid Domain domain) {
        try {
            var d = repository.update(domain);
            log.info("updated domain id {}", d);
            cacheEvict(d);
            return d.getId();
        } catch (Exception ex) {
            log.error("error updating domain {}", domain, ex);
            throw onUpdate(format("%s", domain), ex);
        }
    }

    @Override
    @Transactional
    public Boolean deleteById(@NonNull String id) {
        try {
            var d = repository.findById(id);
            if (d.isEmpty()) {
                return false;
            }
            repository.deleteById(id);
            log.info("deleted domain id {}", d);
            cacheEvict(d.get());
            return true;
        } catch (Exception ex) {
            log.error("error deleting domain {}", id, ex);
            throw onDelete(format("%s", id), ex);
        }
    }

    @Override
    public void cacheEvict(@NonNull Domain domain) {
        repository.cacheEvict(domain);
    }
}
