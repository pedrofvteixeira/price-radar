package net.priceradar.common;

public interface CacheableEntity<T> {

  void cacheEvict(T entity);
}
