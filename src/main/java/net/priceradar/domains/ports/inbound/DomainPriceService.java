package net.priceradar.domains.ports.inbound;

import net.priceradar.domains.core.domain.Domain;

import java.math.BigDecimal;
import java.util.Optional;

public interface DomainPriceService {

    Optional<BigDecimal> fetchPriceFromUrl(String url, String domainId);

    Optional<BigDecimal> fetchPriceFromUrl(String url, Domain domain);
}
