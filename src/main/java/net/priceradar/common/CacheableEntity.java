package net.priceradar.common;

import lombok.NonNull;

public interface CacheableEntity<T> {

  void cacheEvict(@NonNull T entity);
}
