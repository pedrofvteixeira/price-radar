package net.priceradar.categories.ports.inbound;

import net.priceradar.categories.core.domain.Category;
import net.priceradar.common.CacheableEntity;

import java.util.List;
import java.util.Optional;

public interface CategoryService extends CacheableEntity<Category> {

    List<Category> findAll();

    List<String> findDistinctGroupNames();

    Optional<Category> findById(Integer id);

    List<Category> findByGroup(String group);

    Optional<Category> findByGroupAndSubgroup(String group, String subgroup);

    Integer save(Category category);

    Integer update(Category category);

    Boolean deleteById(Integer id);
}
