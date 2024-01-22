package net.priceradar.domains.ports.inbound;

import lombok.NonNull;
import net.priceradar.domains.core.domain.Domain;

import java.math.BigDecimal;
import java.util.Optional;

public interface DomainPriceService {

    Optional<BigDecimal> fetchPriceFromUrl(@NonNull String url, @NonNull String domainId);

    Optional<BigDecimal> fetchPriceFromUrl(@NonNull String url, @NonNull Domain domain);
}
