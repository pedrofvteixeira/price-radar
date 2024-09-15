package net.priceradar.categories.core;

import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.priceradar.categories.core.domain.Category;
import net.priceradar.categories.ports.inbound.CategoryService;
import net.priceradar.categories.ports.outbound.CategoryRepository;

import java.util.List;
import java.util.Optional;

import static java.lang.String.format;
import static net.priceradar.PriceRadarException.*;

@Slf4j
@Singleton
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository repository;

    @Override
    public List<Category> findAll() {
        return repository.findAll();
    }

    @Override
    public List<String> findDistinctGroupNames() {
        return repository.findDistinctGroup();
    }

    @Override
    public Optional<Category> findById(@NonNull Integer id) {
        return repository.findById(id);
    }

    @Override
    public List<Category> findByGroup(@NonNull String group) {
        return repository.findByGroup(group);
    }

    @Override
    public Optional<Category> findByGroupAndSubgroup(@NonNull String group, @NonNull String subgroup) {
        return repository.findByGroupAndSubgroup(group, subgroup);
    }

    @Override
    @Transactional
    public Integer save(@NonNull @Valid Category category) {
        try {
            var cat = repository.save(category);
            log.info("created category id {}", cat);
            cacheEvict(cat); // findAll, findByGroup, ... might need refreshing
            return cat.getId();
        } catch (Exception ex) {
            log.error("error creating category {}", category, ex);
            throw onCreate(format("%s", category), ex);
        }
    }

    @Override
    @Transactional
    public Integer update(@NonNull @Valid Category category) {
        try {
            var cat = repository.update(category);
            log.info("updated category id {}", cat);
            cacheEvict(cat); // findAll, findByGroup, ... might need refreshing
            return cat.getId();
        } catch (Exception ex) {
            log.error("error updating category {}", category, ex);
            throw onUpdate(format("%s", category), ex);
        }
    }

    @Override
    @Transactional
    public Boolean deleteById(@NonNull Integer id) {
        try {
            var cat = repository.findById(id);
            if (cat.isEmpty()) {
                return false;
            }
            repository.deleteById(id);
            log.info("deleted category id {}", cat);
            cacheEvict(cat.get()); // findAll, findByGroup, ... might need refreshing
            return true;
        } catch (Exception ex) {
            log.error("error deleting category {}", id, ex);
            throw onDelete(format("%s", id), ex);
        }
    }

    @Override
    public void cacheEvict(@NonNull Category category) {
        repository.cacheEvict(category);
    }
}
