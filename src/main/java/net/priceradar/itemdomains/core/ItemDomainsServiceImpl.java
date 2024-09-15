package net.priceradar.itemdomains.core;

import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.priceradar.itemdomains.core.domain.ItemDomain;
import net.priceradar.itemdomains.ports.outbound.ItemDomainsRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static java.lang.String.format;
import static net.priceradar.PriceRadarException.*;

@Slf4j
@Singleton
@RequiredArgsConstructor
public class ItemDomainsServiceImpl implements net.priceradar.itemdomains.ports.inbound.ItemDomainsService {

    private final ItemDomainsRepository repository;

    @Override
    public List<ItemDomain> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<ItemDomain> findById(@NonNull @Valid ItemDomain.Id id) {
        return repository.findById(id);
    }

    @Override
    public List<ItemDomain> findByItemId(@NonNull UUID itemId) {
        return repository.findByItemId(itemId);
    }

    @Override
    @Transactional
    public ItemDomain.Id save(@NonNull @Valid ItemDomain itemDomain) {
        try {
            var domain = repository.save(itemDomain);
            log.info("created item domain id {}", domain);
            cacheEvict(domain);
            return domain.getId();
        } catch (Exception ex) {
            log.error("error creating item domain {}", itemDomain, ex);
            throw onCreate(format("%s", itemDomain), ex);
        }
    }

    @Override
    @Transactional
    public ItemDomain.Id update(@NonNull @Valid ItemDomain itemDomain) {
        try {
            var domain = repository.update(itemDomain);
            log.info("updated item domain id {}", domain);
            cacheEvict(domain);
            return domain.getId();
        } catch (Exception ex) {
            log.error("error updating item domain {}", itemDomain, ex);
            throw onUpdate(format("%s", itemDomain), ex);
        }
    }

    @Override
    @Transactional
    public Boolean deleteById(@NonNull @Valid ItemDomain.Id id) {
        try {
            var domain = repository.findById(id);
            if (domain.isEmpty()) {
                return false;
            }
            repository.deleteById(id);
            log.info("deleted item domain {}", domain);
            cacheEvict(domain.get());
            return true;
        } catch (Exception ex) {
            log.error("error deleting item domain {}", id, ex);
            throw onDelete(format("%s", id), ex);
        }
    }

    @Override
    public void cacheEvict(@NonNull ItemDomain itemDomain) {
        repository.cacheEvict(itemDomain);
    }
}
