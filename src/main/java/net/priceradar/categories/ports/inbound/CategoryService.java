package net.priceradar.categories.ports.inbound;

import jakarta.validation.Valid;
import lombok.NonNull;
import net.priceradar.categories.core.domain.Category;
import net.priceradar.common.CacheableEntity;

import java.util.List;
import java.util.Optional;

public interface CategoryService extends CacheableEntity<Category> {

  List<Category> findAll();

  List<String> findDistinctGroupNames();

  Optional<Category> findById(@NonNull Integer id);

  List<Category> findByGroup(@NonNull String group);

  Optional<Category> findByGroupAndSubgroup(@NonNull String group, @NonNull String subgroup);

  Integer save(@NonNull @Valid Category category);

  Integer update(@NonNull @Valid Category category);

  Boolean deleteById(@NonNull Integer id);
}
